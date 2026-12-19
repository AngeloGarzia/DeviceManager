package com.devicemanager.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class PdfCompressionAnalyzerTest {

    private final PdfCompressionAnalyzer analyzer = new PdfCompressionAnalyzer();

    @Test
    void analyze_detectsHeavyImagePdfAsCompressible() throws Exception {
        byte[] original = pdfWithLargeRawImage();

        PdfCompressionAnalyzer.Analysis analysis = analyzer.analyze(original);

        assertThat(analysis.status()).isEqualTo("COMPRESSIBLE");
        assertThat(analysis.compressible()).isTrue();
        assertThat(analysis.compressedBytes()).isLessThan(original.length);
        assertThat(analysis.pageCount()).isEqualTo(1);
        assertThat(analysis.compressed()).isNotEmpty();

        PdfCompressionAnalyzer.Analysis second = analyzer.analyze(analysis.compressed());
        assertThat(second.status()).isEqualTo("ALREADY_COMPACT");
        assertThat(second.compressible()).isFalse();
        assertThat(second.pageCount()).isEqualTo(1);
    }

    @Test
    void analyze_reportsImageDocumentsAsNotPdf() {
        byte[] png = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

        PdfCompressionAnalyzer.Analysis analysis = analyzer.analyze(png);

        assertThat(analysis.status()).isEqualTo("NOT_PDF");
        assertThat(analysis.compressible()).isFalse();
    }

    @Test
    void analyze_rejectsUnreadablePdf() {
        byte[] broken = "%PDF-1.4\nnot a real pdf".getBytes();

        PdfCompressionAnalyzer.Analysis analysis = analyzer.analyze(broken);

        assertThat(analysis.status()).isEqualTo("UNREADABLE");
        assertThat(analysis.compressible()).isFalse();
    }

    private static byte[] pdfWithLargeRawImage() throws Exception {
        BufferedImage image = new BufferedImage(2200, 1600, BufferedImage.TYPE_INT_RGB);
        Random random = new Random(1);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                image.setRGB(x, y, random.nextInt(0x1000000));
            }
        }

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDImageXObject xobject = LosslessFactory.createFromImage(document, image);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.drawImage(xobject, 20, 20, 550, 400);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }
}
