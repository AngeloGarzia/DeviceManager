package com.devicemanager.service;

import com.devicemanager.dto.RegleJeuxCompressionApplyResponse;
import com.devicemanager.dto.RegleJeuxCompressionScanResponse;
import com.devicemanager.entity.RegleJeux;
import com.devicemanager.repository.RegleJeuxRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegleJeuxCompressionServiceTest {

    @Mock private RegleJeuxRepository regleJeuxRepository;
    @Mock private StorageService storageService;
    @Mock private PdfCompressionAnalyzer analyzer;
    @InjectMocks private RegleJeuxCompressionService service;

    @Test
    void scan_reportsCompressiblePdfWithoutWriting() {
        RegleJeux regle = regle("k1", "roulette.pdf");
        when(regleJeuxRepository.findAllByOrderByLabelAsc()).thenReturn(List.of(regle));
        when(storageService.load("k1")).thenReturn(Optional.of(
                new StorageService.StoredObjectBytes(new byte[] {1, 2, 3}, "application/pdf", 3L)));
        when(analyzer.analyze(any())).thenReturn(PdfCompressionAnalyzer.Analysis.compressible(
                40_000, new byte[20_000], 2, 20_000));

        RegleJeuxCompressionScanResponse response = service.scan();

        assertThat(response.getScanned()).isEqualTo(1);
        assertThat(response.getCompressibleCount()).isEqualTo(1);
        assertThat(response.getEstimatedSavingsBytes()).isEqualTo(20_000);
        assertThat(response.getItems().get(0).isCompressible()).isTrue();
        verify(storageService, never()).store(any());
        verify(regleJeuxRepository, never()).save(any());
    }

    @Test
    void compressEligible_replacesOnlyConfirmedPdf() throws Exception {
        RegleJeux regle = regle("old-key", "roulette.pdf");
        when(regleJeuxRepository.findAllByOrderByLabelAsc()).thenReturn(List.of(regle));
        when(storageService.load("old-key")).thenReturn(Optional.of(
                new StorageService.StoredObjectBytes("%PDF-1.4".getBytes(), "application/pdf", 8L)));
        byte[] compressed = minimalPdf();
        when(analyzer.analyze(any())).thenReturn(
                new PdfCompressionAnalyzer.Analysis(
                        "COMPRESSIBLE", 40_000, (long) compressed.length, compressed, 1, "ok"));
        when(storageService.store(any())).thenReturn(
                new StorageService.StoredObject("new-key", "/uploads/new-key", "application/pdf", compressed.length));
        when(regleJeuxRepository.save(regle)).thenReturn(regle);

        RegleJeuxCompressionApplyResponse response = service.compressEligible();

        assertThat(response.getCompressedCount()).isEqualTo(1);
        assertThat(regle.getFileKey()).isEqualTo("new-key");
        assertThat(regle.getFileSize()).isEqualTo((long) compressed.length);
        verify(storageService).delete("old-key");
    }

    private static byte[] minimalPdf() throws Exception {
        try (PDDocument document = new PDDocument()) {
            document.addPage(new PDPage());
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }

    private static RegleJeux regle(String key, String name) {
        return RegleJeux.builder()
                .id(4L)
                .code("RJ")
                .label("Roulette")
                .fileKey(key)
                .fileUrl("/uploads/" + key)
                .originalName(name)
                .contentType("application/pdf")
                .fileSize(40_000L)
                .build();
    }
}
