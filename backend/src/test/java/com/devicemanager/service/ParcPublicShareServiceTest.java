package com.devicemanager.service;

import com.devicemanager.dto.MachineInformatiqueResponse;
import com.devicemanager.dto.ParcInformatiqueSummary;
import com.devicemanager.dto.ParcPublicShareSendResponse;
import com.devicemanager.dto.PublicParcResponse;
import com.devicemanager.entity.Casino;
import com.devicemanager.entity.ParcInformatique;
import com.devicemanager.entity.ParcPublicShare;
import com.devicemanager.entity.User;
import com.devicemanager.mail.EmailSendResult;
import com.devicemanager.mail.TransactionalMail;
import com.devicemanager.repository.ParcInformatiqueRepository;
import com.devicemanager.repository.ParcPublicShareRepository;
import com.devicemanager.repository.UserRepository;
import com.devicemanager.security.JwtService;
import com.devicemanager.security.Roles;
import com.devicemanager.support.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParcPublicShareServiceTest {

    @Mock private ParcPublicShareRepository shareRepository;
    @Mock private ParcInformatiqueRepository parcRepository;
    @Mock private UserRepository userRepository;
    @Mock private ParcInformatiqueService parcService;
    @Mock private MachineInformatiqueService machineService;
    @Mock private JwtService jwtService;
    @Mock private TransactionalMail transactionalMail;
    @InjectMocks private ParcPublicShareService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "frontendBaseUrl", "https://app.example");
        ReflectionTestUtils.setField(service, "corsAllowedOrigins", "");
    }

    @Test
    void send_createsHashedLinkAndMailsRecipient() {
        User admin = TestFixtures.user("admin", Roles.SUPER_ADMIN);
        Casino casino = TestFixtures.casino();
        ParcInformatique parc = ParcInformatique.builder()
                .id(7L).nom("Parc").casino(casino).utilise(true).build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(parcService.requireCurrentParc(admin)).thenReturn(parc);
        when(parcRepository.findByIdWithCasino(7L)).thenReturn(Optional.of(parc));
        when(shareRepository.findByParcIdAndEmailIgnoreCaseAndRevokedAtIsNull(7L, "invite@example.com"))
                .thenReturn(List.of());
        when(jwtService.generateRefreshTokenValue()).thenReturn("raw-token");
        when(jwtService.hashToken("raw-token")).thenReturn("hashed-token");
        when(shareRepository.saveAndFlush(any(ParcPublicShare.class))).thenAnswer(inv -> {
            ParcPublicShare share = inv.getArgument(0);
            share.setId(3L);
            return share;
        });
        when(transactionalMail.sendParcPublicShare(any(), any())).thenReturn(EmailSendResult.simulated());

        ParcPublicShareSendResponse response = service.send("admin", " Invite@Example.com ");

        ArgumentCaptor<ParcPublicShare> captor = ArgumentCaptor.forClass(ParcPublicShare.class);
        verify(shareRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getTokenHash()).isEqualTo("hashed-token");
        assertThat(captor.getValue().getEmail()).isEqualTo("invite@example.com");
        assertThat(response.getPublicPath()).isEqualTo("/public/parc/raw-token");
        assertThat(response.getPublicUrl()).isEqualTo("https://app.example/public/parc/raw-token");
        assertThat(response.isSimulated()).isTrue();
    }

    @Test
    void send_rejectsTechnician() {
        User tech = TestFixtures.user("tech", Roles.TECHNICIEN);
        when(userRepository.findByUsername("tech")).thenReturn(Optional.of(tech));

        assertThatThrownBy(() -> service.send("tech", "invite@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("administrateur");
    }

    @Test
    void publicParc_hidesRevokedLink() {
        ParcPublicShare share = ParcPublicShare.builder()
                .id(3L)
                .tokenHash("hashed-token")
                .revokedAt(Instant.now())
                .parc(ParcInformatique.builder().id(7L).utilise(true).build())
                .build();
        when(jwtService.hashToken("raw-token")).thenReturn("hashed-token");
        when(shareRepository.findByTokenHashWithParc("hashed-token")).thenReturn(Optional.of(share));

        assertThatThrownBy(() -> service.publicParc("raw-token"))
                .hasMessageContaining("invalide");
    }

    @Test
    void publicParc_returnsMachinesWithoutOpeningWriteAccess() {
        Casino casino = TestFixtures.casino();
        ParcInformatique parc = ParcInformatique.builder()
                .id(7L).nom("Parc").casino(casino).utilise(true).build();
        ParcPublicShare share = ParcPublicShare.builder()
                .id(3L)
                .tokenHash("hashed-token")
                .parc(parc)
                .build();
        when(jwtService.hashToken("raw-token")).thenReturn("hashed-token");
        when(shareRepository.findByTokenHashWithParc("hashed-token")).thenReturn(Optional.of(share));
        when(parcRepository.findByIdWithCasino(7L)).thenReturn(Optional.of(parc));
        when(parcService.toSummary(parc)).thenReturn(ParcInformatiqueSummary.builder()
                .id(7L).nom("Parc").casinoNom("Casino").build());
        when(machineService.listForParc(parc, null, null)).thenReturn(List.of(
                MachineInformatiqueResponse.builder().id(1L).nom("PC-ACCUEIL").build()));

        PublicParcResponse response = service.publicParc("raw-token");

        assertThat(response.getParc().getNom()).isEqualTo("Parc");
        assertThat(response.getMachines()).extracting(MachineInformatiqueResponse::getNom)
                .containsExactly("PC-ACCUEIL");
    }
}
