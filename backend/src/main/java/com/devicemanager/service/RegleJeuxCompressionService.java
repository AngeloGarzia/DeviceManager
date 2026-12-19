package com.devicemanager.service;

import com.devicemanager.dto.RegleJeuxCompressionApplyResponse;
import com.devicemanager.dto.RegleJeuxCompressionItem;
import com.devicemanager.dto.RegleJeuxCompressionScanResponse;
import com.devicemanager.entity.RegleJeux;
import com.devicemanager.repository.RegleJeuxRepository;
import com.devicemanager.security.DeepFileContentValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Scan et compression des PDF du catalogue de règles de jeux.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegleJeuxCompressionService {

    private final RegleJeuxRepository regleJeuxRepository;
    private final StorageService storageService;
    private final PdfCompressionAnalyzer analyzer;

    /**
     * Parcourt chaque règle et indique si son PDF peut être réduit.
     *
     * @return diagnostic par document, sans modifier le stockage
     */
    @Transactional(readOnly = true)
    public RegleJeuxCompressionScanResponse scan() {
        List<RegleJeuxCompressionItem> items = new ArrayList<>();
        long currentTotal = 0;
        long estimatedTotal = 0;
        int compressible = 0;
        for (RegleJeux regle : regleJeuxRepository.findAllByOrderByLabelAsc()) {
            RegleJeuxCompressionItem item = diagnose(regle, false);
            items.add(item);
            long original = item.getOriginalBytes() == null ? 0 : item.getOriginalBytes();
            currentTotal += original;
            if (item.isCompressible() && item.getCompressedBytes() != null) {
                estimatedTotal += item.getCompressedBytes();
                compressible++;
            } else {
                estimatedTotal += original;
            }
        }
        return RegleJeuxCompressionScanResponse.builder()
                .scanned(items.size())
                .compressibleCount(compressible)
                .currentTotalBytes(currentTotal)
                .estimatedTotalBytes(estimatedTotal)
                .estimatedSavingsBytes(Math.max(0, currentTotal - estimatedTotal))
                .items(items)
                .build();
    }

    /**
     * Remplace les PDF pour lesquels une compression utile a été confirmée.
     *
     * @return documents compressés et octets gagnés
     */
    public RegleJeuxCompressionApplyResponse compressEligible() {
        List<RegleJeuxCompressionItem> items = new ArrayList<>();
        int compressedCount = 0;
        int skippedCount = 0;
        long saved = 0;
        for (RegleJeux regle : regleJeuxRepository.findAllByOrderByLabelAsc()) {
            RegleJeuxCompressionItem item = diagnose(regle, true);
            items.add(item);
            if ("APPLIED".equals(item.getStatus())) {
                compressedCount++;
                saved += item.getSavingsBytes() == null ? 0 : item.getSavingsBytes();
            } else {
                skippedCount++;
            }
        }
        log.info("Compression règles de jeux — compressés={} ignorés={} octetsGagnés={}",
                compressedCount, skippedCount, saved);
        return RegleJeuxCompressionApplyResponse.builder()
                .compressedCount(compressedCount)
                .skippedCount(skippedCount)
                .savedBytes(saved)
                .items(items)
                .build();
    }

    private RegleJeuxCompressionItem diagnose(RegleJeux regle, boolean apply) {
        Stored loaded = load(regle);
        if (loaded == null) {
            return base(regle, null)
                    .originalBytes(regle.getFileSize())
                    .compressible(false)
                    .status("MISSING")
                    .detail("Document introuvable dans le stockage.")
                    .build();
        }
        PdfCompressionAnalyzer.Analysis analysis = analyzer.analyze(loaded.bytes());
        RegleJeuxCompressionItem item = toItem(regle, analysis);
        if (!apply || !analysis.compressible()) {
            return item;
        }
        try {
            DeepFileContentValidator.validatePdf(analysis.compressed(), "application/pdf");
            replaceDocument(regle, analysis);
            item.setStatus("APPLIED");
            item.setDetail("PDF compressé et enregistré.");
            item.setCompressible(false);
            return item;
        } catch (RuntimeException ex) {
            log.warn("Compression règle de jeux refusée id={}: {}", regle.getId(), ex.getMessage());
            item.setStatus("SKIPPED");
            item.setCompressible(false);
            item.setDetail("Compression non enregistrée : le PDF compressé a été refusé.");
            return item;
        }
    }

    private void replaceDocument(RegleJeux regle, PdfCompressionAnalyzer.Analysis analysis) {
        String previousKey = regle.getFileKey();
        String filename = regle.getOriginalName() == null || regle.getOriginalName().isBlank()
                ? "regle-jeux.pdf"
                : regle.getOriginalName();
        StorageService.StoredObject stored = storageService.store(
                new BytesMultipartFile(filename, "application/pdf", analysis.compressed()));
        regle.setFileKey(stored.key());
        regle.setFileUrl(stored.url());
        regle.setContentType("application/pdf");
        regle.setFileSize(stored.size());
        regle.setUploadedAt(LocalDateTime.now());
        regleJeuxRepository.save(regle);
        if (previousKey != null && !previousKey.isBlank() && !previousKey.equals(stored.key())) {
            try {
                storageService.delete(previousKey);
            } catch (RuntimeException ex) {
                log.warn("Ancien PDF de règle non supprimé id={} key={}: {}",
                        regle.getId(), previousKey, ex.getMessage());
            }
        }
    }

    private Stored load(RegleJeux regle) {
        String key = firstNonBlank(regle.getFileKey(), StorageService.extractObjectKey(regle.getFileUrl()));
        if (key == null || key.isBlank()) {
            return null;
        }
        var loaded = storageService.load(key);
        if (loaded.isEmpty() && regle.getFileUrl() != null && !regle.getFileUrl().equals(key)) {
            loaded = storageService.load(regle.getFileUrl());
        }
        if (loaded.isEmpty() || loaded.get().data() == null) {
            return null;
        }
        return new Stored(loaded.get().data());
    }

    private static RegleJeuxCompressionItem toItem(RegleJeux regle, PdfCompressionAnalyzer.Analysis analysis) {
        Long compressed = analysis.compressedBytes();
        Long savings = compressed == null ? null : Math.max(0, analysis.originalBytes() - compressed);
        Integer percent = null;
        if (savings != null && analysis.originalBytes() > 0) {
            percent = (int) Math.round((savings * 100.0d) / analysis.originalBytes());
        }
        return base(regle, analysis.originalBytes())
                .compressedBytes(compressed)
                .savingsBytes(savings)
                .savingsPercent(percent)
                .compressible(analysis.compressible())
                .status(analysis.status())
                .detail(analysis.detail())
                .build();
    }

    private static RegleJeuxCompressionItem.RegleJeuxCompressionItemBuilder base(RegleJeux regle, Long originalBytes) {
        return RegleJeuxCompressionItem.builder()
                .id(regle.getId())
                .label(regle.getLabel())
                .originalName(regle.getOriginalName())
                .contentType(regle.getContentType())
                .originalBytes(originalBytes);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private record Stored(byte[] bytes) {
    }

    /** Multipart minimal pour réutiliser le stockage existant. */
    private record BytesMultipartFile(String filename, String contentType, byte[] bytes) implements MultipartFile {
        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return filename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return bytes == null || bytes.length == 0;
        }

        @Override
        public long getSize() {
            return bytes == null ? 0 : bytes.length;
        }

        @Override
        public byte[] getBytes() {
            return bytes == null ? new byte[0] : bytes.clone();
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(getBytes());
        }

        @Override
        public void transferTo(File dest) throws IOException {
            java.nio.file.Files.write(dest.toPath(), getBytes());
        }
    }
}
