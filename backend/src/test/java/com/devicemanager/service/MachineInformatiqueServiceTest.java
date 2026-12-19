package com.devicemanager.service;

import com.devicemanager.dto.MachineIdentifiantDto;
import com.devicemanager.dto.MachineInformatiqueRequest;
import com.devicemanager.dto.MachineInformatiqueResponse;
import com.devicemanager.entity.Casino;
import com.devicemanager.entity.MachineIdentifiant;
import com.devicemanager.entity.MachineInformatique;
import com.devicemanager.entity.ParcInformatique;
import com.devicemanager.entity.User;
import com.devicemanager.repository.MachineInformatiqueRepository;
import com.devicemanager.repository.ParcSectionRepository;
import com.devicemanager.repository.UserRepository;
import com.devicemanager.security.Roles;
import com.devicemanager.security.SecretCrypto;
import com.devicemanager.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MachineInformatiqueServiceTest {

    @Mock private MachineInformatiqueRepository machineRepository;
    @Mock private ParcSectionRepository sectionRepository;
    @Mock private UserRepository userRepository;
    @Mock private ParcInformatiqueService parcService;
    @Mock private SecretCrypto secretCrypto;
    @InjectMocks private MachineInformatiqueService service;

    @Test
    void create_encryptsPasswordAndReturnsPlaintextToSuperAdmin() {
        User admin = TestFixtures.user("admin", Roles.SUPER_ADMIN);
        Casino casino = TestFixtures.casino();
        ParcInformatique parc = ParcInformatique.builder().id(7L).nom("Parc").casino(casino).utilise(true).build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(parcService.requireCurrentParc(admin)).thenReturn(parc);
        when(machineRepository.existsByParcIdAndNomIgnoreCase(7L, "PC-ACCUEIL")).thenReturn(false);
        when(secretCrypto.encrypt("secret-clair")).thenReturn("blob");
        when(secretCrypto.decrypt("blob")).thenReturn("secret-clair");
        when(machineRepository.saveAndFlush(any(MachineInformatique.class))).thenAnswer(inv -> {
            MachineInformatique saved = inv.getArgument(0);
            saved.setId(99L);
            saved.getIdentifiants().forEach(i -> i.setId(1L));
            return saved;
        });

        MachineInformatiqueRequest request = new MachineInformatiqueRequest();
        request.setNom("PC-ACCUEIL");
        request.setOsNom("Windows 11");
        MachineIdentifiantDto ident = MachineIdentifiantDto.builder()
                .typeCompte("SESSION_WINDOWS")
                .identifiant("accueil")
                .motDePasse("secret-clair")
                .build();
        request.setIdentifiants(List.of(ident));

        MachineInformatiqueResponse response = service.create("admin", request);

        ArgumentCaptor<MachineInformatique> captor = ArgumentCaptor.forClass(MachineInformatique.class);
        org.mockito.Mockito.verify(machineRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getIdentifiants().getFirst().getMotDePasseChiffre()).isEqualTo("blob");
        assertThat(response.getIdentifiants().getFirst().getMotDePasse()).isEqualTo("secret-clair");
        assertThat(response.getOsNom()).isEqualTo("Windows 11");
        assertThat(response.getIdentifiants().getFirst().getMotDePasseDefini()).isTrue();
        assertThat(response.getParcId()).isEqualTo(7L);
    }

    @Test
    void create_rejectsPasswordFromNonSuperAdmin() {
        User admin = TestFixtures.user("chef", Roles.ADMIN);
        ParcInformatique parc = ParcInformatique.builder()
                .id(7L).nom("Parc").casino(TestFixtures.casino()).utilise(true).build();
        when(userRepository.findByUsername("chef")).thenReturn(Optional.of(admin));
        when(parcService.requireCurrentParc(admin)).thenReturn(parc);
        when(machineRepository.existsByParcIdAndNomIgnoreCase(7L, "PC-ACCUEIL")).thenReturn(false);

        MachineInformatiqueRequest request = new MachineInformatiqueRequest();
        request.setNom("PC-ACCUEIL");
        request.setIdentifiants(List.of(MachineIdentifiantDto.builder()
                .typeCompte("SESSION_WINDOWS")
                .identifiant("accueil")
                .motDePasse("secret-clair")
                .build()));

        assertThatThrownBy(() -> service.create("chef", request))
                .hasMessageContaining("super-administrateur");
    }

    @Test
    void get_hidesPasswordFromNonSuperAdmin() {
        User tech = TestFixtures.user("tech", Roles.TECHNICIEN);
        ParcInformatique parc = ParcInformatique.builder()
                .id(7L).nom("Parc").casino(TestFixtures.casino()).utilise(true).build();
        MachineInformatique machine = new MachineInformatique();
        machine.setId(99L);
        machine.setParc(parc);
        machine.setNom("PC-ACCUEIL");
        machine.setIdentifiants(new ArrayList<>());
        machine.getIdentifiants().add(MachineIdentifiant.builder()
                .id(1L)
                .machine(machine)
                .typeCompte("SESSION_WINDOWS")
                .identifiant("accueil")
                .motDePasseChiffre("blob")
                .build());
        when(userRepository.findByUsername("tech")).thenReturn(Optional.of(tech));
        when(parcService.requireCurrentParc(tech)).thenReturn(parc);
        when(machineRepository.findByIdWithDetails(99L)).thenReturn(Optional.of(machine));

        MachineInformatiqueResponse response = service.get("tech", 99L);

        assertThat(response.getIdentifiants().getFirst().getMotDePasse()).isNull();
        assertThat(response.getIdentifiants().getFirst().getMotDePasseDefini()).isTrue();
        assertThat(response.getIdentifiants().getFirst().getIdentifiant()).isEqualTo("accueil");
    }

    @Test
    void update_keepsEncryptedPasswordWhenNonSuperAdminOmitsIt() {
        User admin = TestFixtures.user("chef", Roles.ADMIN);
        ParcInformatique parc = ParcInformatique.builder()
                .id(7L).nom("Parc").casino(TestFixtures.casino()).utilise(true).build();
        MachineInformatique machine = new MachineInformatique();
        machine.setId(99L);
        machine.setParc(parc);
        machine.setNom("PC-ACCUEIL");
        machine.setIdentifiants(new ArrayList<>());
        machine.getIdentifiants().add(MachineIdentifiant.builder()
                .id(1L)
                .machine(machine)
                .typeCompte("SESSION_WINDOWS")
                .identifiant("accueil")
                .motDePasseChiffre("blob")
                .build());
        when(userRepository.findByUsername("chef")).thenReturn(Optional.of(admin));
        when(parcService.requireCurrentParc(admin)).thenReturn(parc);
        when(machineRepository.findByIdWithDetails(99L)).thenReturn(Optional.of(machine));
        when(machineRepository.existsByParcIdAndNomIgnoreCaseAndIdNot(7L, "PC-ACCUEIL", 99L)).thenReturn(false);
        when(machineRepository.saveAndFlush(any(MachineInformatique.class))).thenAnswer(inv -> inv.getArgument(0));

        MachineInformatiqueRequest request = new MachineInformatiqueRequest();
        request.setNom("PC-ACCUEIL");
        request.setIdentifiants(List.of(MachineIdentifiantDto.builder()
                .id(1L)
                .typeCompte("SESSION_WINDOWS")
                .identifiant("accueil")
                .build()));

        MachineInformatiqueResponse response = service.update("chef", 99L, request);

        assertThat(machine.getIdentifiants().getFirst().getMotDePasseChiffre()).isEqualTo("blob");
        assertThat(response.getIdentifiants().getFirst().getMotDePasse()).isNull();
        assertThat(response.getIdentifiants().getFirst().getMotDePasseDefini()).isTrue();
    }

    @Test
    void create_rejectsDuplicateName() {
        User admin = TestFixtures.user("admin", Roles.ADMIN);
        ParcInformatique parc = ParcInformatique.builder()
                .id(7L).nom("Parc").casino(TestFixtures.casino()).utilise(true).build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(parcService.requireCurrentParc(admin)).thenReturn(parc);
        when(machineRepository.existsByParcIdAndNomIgnoreCase(7L, "PC-ACCUEIL")).thenReturn(true);

        MachineInformatiqueRequest request = new MachineInformatiqueRequest();
        request.setNom("PC-ACCUEIL");
        request.setIdentifiants(new ArrayList<>());

        assertThatThrownBy(() -> service.create("admin", request))
                .hasMessageContaining("porte déjà ce nom");
    }
}
