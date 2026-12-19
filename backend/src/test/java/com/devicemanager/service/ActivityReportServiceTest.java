package com.devicemanager.service;

import com.devicemanager.entity.Atelier;
import com.devicemanager.entity.Casino;
import com.devicemanager.entity.InterventionTechnique;
import com.devicemanager.entity.Mas;
import com.devicemanager.entity.MasEvenement;
import com.devicemanager.entity.MasEvenementType;
import com.devicemanager.mail.RenderedEmail;
import com.devicemanager.repository.ArretMaintenanceRepository;
import com.devicemanager.repository.AtelierRepository;
import com.devicemanager.repository.CommandeRepository;
import com.devicemanager.repository.FitLigneRepository;
import com.devicemanager.repository.InterventionRepository;
import com.devicemanager.repository.InterventionTechniqueRepository;
import com.devicemanager.repository.MasEvenementRepository;
import com.devicemanager.repository.StockMouvementRepository;
import com.devicemanager.repository.TodoNettoyageMasLigneRepository;
import com.devicemanager.repository.TodoTacheRepository;
import com.devicemanager.repository.VisiteQuadriRepository;
import com.devicemanager.schedule.ScheduledDigestMailer;
import com.devicemanager.schedule.ScheduledJobSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivityReportServiceTest {

    @Mock private AppSettingsService appSettingsService;
    @Mock private AtelierRepository atelierRepository;
    @Mock private InterventionTechniqueRepository interventionTechniqueRepository;
    @Mock private InterventionRepository interventionRepository;
    @Mock private ArretMaintenanceRepository arretMaintenanceRepository;
    @Mock private VisiteQuadriRepository visiteQuadriRepository;
    @Mock private FitLigneRepository fitLigneRepository;
    @Mock private TodoNettoyageMasLigneRepository nettoyageRepository;
    @Mock private MasEvenementRepository masEvenementRepository;
    @Mock private CommandeRepository commandeRepository;
    @Mock private StockMouvementRepository stockMouvementRepository;
    @Mock private TodoTacheRepository todoTacheRepository;
    @Mock private ScheduledDigestMailer digestMailer;
    @Mock private ScheduledJobSupport scheduledJobSupport;
    @InjectMocks private ActivityReportService service;

    @Test
    void renderCasinoIncludesInterventionAndReserve() {
        Casino casino = Casino.builder().id(1L).nom("Balaruc").build();
        Atelier atelier = Atelier.builder().id(7L).nom("Atelier MAS").casino(casino).build();
        Mas mas = Mas.builder().id(3L).numero("12").atelier(atelier).build();
        LocalDateTime from = LocalDate.of(2026, 12, 7).atStartOfDay();
        LocalDateTime to = LocalDate.of(2026, 12, 14).atStartOfDay();

        when(interventionTechniqueRepository.findByAtelierBetween(eq(7L), eq(from), eq(to)))
                .thenReturn(List.of(InterventionTechnique.builder()
                        .mas(mas)
                        .dateIntervention(LocalDateTime.of(2026, 12, 8, 10, 0))
                        .motif("Bourrage")
                        .technicienNom("Tech")
                        .build()));
        when(interventionRepository.findByAtelierBetween(eq(7L), eq(from), eq(to))).thenReturn(List.of());
        when(arretMaintenanceRepository.findByAtelierBetween(eq(7L), eq(from), eq(to))).thenReturn(List.of());
        when(visiteQuadriRepository.findByAtelierBetween(eq(7L), any(), any())).thenReturn(List.of());
        when(fitLigneRepository.findByAtelierBetween(eq(7L), any(), any())).thenReturn(List.of());
        when(nettoyageRepository.findCheckedByAtelierBetween(eq(7L), eq(from), eq(to))).thenReturn(List.of());
        when(masEvenementRepository.findByAtelierBetween(eq(7L), eq(from), eq(to)))
                .thenReturn(List.of(MasEvenement.builder()
                        .mas(mas)
                        .type(MasEvenementType.MISE_EN_RESERVE)
                        .occurredAt(LocalDateTime.of(2026, 12, 9, 15, 30))
                        .masNumero("12")
                        .detail("Machine en réserve")
                        .build()));
        when(commandeRepository.findByAtelierBetween(eq(7L), eq(from), eq(to))).thenReturn(List.of());
        when(stockMouvementRepository.findByAtelierBetween(eq(7L), eq(from), eq(to))).thenReturn(List.of());
        when(todoTacheRepository.findByAtelierBetween(eq(7L), eq(from), eq(to))).thenReturn(List.of());

        ActivityReportWindow window = ActivityReportWindow.lastClosed(
                ActivityReportPeriod.WEEKLY, LocalDate.of(2026, 12, 19));
        RenderedEmail email = service.renderCasino(casino, List.of(atelier), window);

        assertThat(email.subject()).contains("hebdomadaire");
        assertThat(email.text()).contains("Interventions techniques (1)");
        assertThat(email.text()).contains("Bourrage");
        assertThat(email.text()).contains("Mises en réserve (1)");
        assertThat(email.text()).contains("MAS 12");
        assertThat(email.text()).contains("Balaruc");
    }
}
