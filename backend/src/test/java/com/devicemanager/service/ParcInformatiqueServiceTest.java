package com.devicemanager.service;

import com.devicemanager.dto.ParcSectionDto;
import com.devicemanager.dto.ParcSectionRequest;
import com.devicemanager.entity.Atelier;
import com.devicemanager.entity.Casino;
import com.devicemanager.entity.ParcInformatique;
import com.devicemanager.entity.ParcSection;
import com.devicemanager.entity.User;
import com.devicemanager.repository.MachineInformatiqueRepository;
import com.devicemanager.repository.ParcInformatiqueRepository;
import com.devicemanager.repository.ParcSectionRepository;
import com.devicemanager.repository.UserRepository;
import com.devicemanager.security.Roles;
import com.devicemanager.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParcInformatiqueServiceTest {

    @Mock private ParcInformatiqueRepository parcRepository;
    @Mock private ParcSectionRepository sectionRepository;
    @Mock private MachineInformatiqueRepository machineRepository;
    @Mock private UserRepository userRepository;
    @Mock private AtelierService atelierService;
    @InjectMocks private ParcInformatiqueService service;

    @Test
    void createSection_persistsForCurrentPark() {
        User admin = TestFixtures.user("admin", Roles.ADMIN);
        Atelier atelier = TestFixtures.atelier();
        Casino casino = atelier.getCasino();
        ParcInformatique parc = ParcInformatique.builder().id(3L).nom("Parc").casino(casino).utilise(true).build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(atelierService.requireCurrentAtelier()).thenReturn(atelier);
        when(parcRepository.findByCasinoId(casino.getId())).thenReturn(Optional.of(parc));
        when(sectionRepository.existsByParcIdAndNomIgnoreCase(3L, "Restaurant")).thenReturn(false);
        when(sectionRepository.saveAndFlush(any(ParcSection.class))).thenAnswer(inv -> {
            ParcSection section = inv.getArgument(0);
            section.setId(11L);
            return section;
        });
        when(machineRepository.countBySectionId(11L)).thenReturn(0L);

        ParcSectionRequest request = new ParcSectionRequest();
        request.setNom("Restaurant");
        ParcSectionDto dto = service.createSection("admin", request);

        assertThat(dto.getId()).isEqualTo(11L);
        assertThat(dto.getNom()).isEqualTo("Restaurant");
    }

    @Test
    void createSection_forbiddenForTechnician() {
        User tech = TestFixtures.user("tech", Roles.TECHNICIEN);
        when(userRepository.findByUsername("tech")).thenReturn(Optional.of(tech));
        ParcSectionRequest request = new ParcSectionRequest();
        request.setNom("Bureau");

        assertThatThrownBy(() -> service.createSection("tech", request))
                .hasMessageContaining("administrateurs");
    }
}
