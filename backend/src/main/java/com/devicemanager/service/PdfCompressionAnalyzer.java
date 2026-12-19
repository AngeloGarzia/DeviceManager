package com.devicemanager.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdfwriter.compress.CompressParameters;
import org.apache.pdfbox.cos.COSName;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Estime si un PDF de règle de jeux peut être réduit sans changer le nombre de pages.
 * <p>
 * La réécriture compresse la structure PDF et, si utile, les images trop grandes
 * ou non compressées. Le fichier d'origine n'est remplacé que si le résultat est
 * réellement plus petit et reste lisible.
 */
@Component
public class PdfCompressionAnalyzer {

    /** Côté maximal conservé pour une image de règle, suffisant pour la lecture à l'écran. */
    static final int MAX_IMAGE_EDGE = 1800;
    static final float JPEG_QUALITY = 0.82f;
    static final long MIN_SAVINGS_BYTES = 16_384L;
    static final double MIN_SAVINGS_RATIO = 0.05d;

    /**
     * Analyse un contenu binaire.
     *
     * @param original octets stockés
     * @return diagnostic, avec les octets compressés uniquement si un gain réel est possible
     */
    public Analysis analyze(byte[] original) {
        if (original == null || original.length == 0) {
            return Analysis.unreadable(0, "Document vide.");
        }
        if (!looksLikePdf(original)) {
            return Analysis.notPdf(original.length);
        }
        try (PDDocument document = Loader.loadPDF(original)) {
            if (document.isEncrypted()) {
                return Analysis.protectedPdf(original.length, "PDF chiffré : compression non appliquée.");
            }
            if (!document.getSignatureDictionaries().isEmpty()) {
                return Analysis.protectedPdf(original.length, "PDF signé : une réécriture invaliderait la signature.");
            }
            int pages = document.getNumberOfPages();
            byte[] structural = saveCompressed(document);
            byte[] optimized = optimizeImagesAndSave(original);
            byte[] candidate = smaller(structural, optimized);
            if (candidate == null || !isReadablePdf(candidate, pages) || candidate.length >= original.length) {
                long best = candidate == null ? original.length : Math.min(candidate.length, original.length);
                return Analysis.compact(original.length, best, pages);
            }
            long savings = original.length - candidate.length;
            if (!worthwhile(original.length, savings)) {
                return Analysis.compact(original.length, candidate.length, pages);
            }
            return Analysis.compressible(original.length, candidate, pages, savings);
        } catch (IOException | RuntimeException ex) {
            return Analysis.unreadable(original.length, "PDF illisible : " + safeMessage(ex));
        }
    }

    private byte[] optimizeImagesAndSave(byte[] original) {
        try (PDDocument document = Loader.loadPDF(original)) {
            Map<Object, Boolean> seen = new IdentityHashMap<>();
            for (PDPage page : document.getPages()) {
                recompressResources(document, page.getResources(), seen);
            }
            return saveCompressed(document);
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    private void recompressResources(PDDocument document, PDResources resources, Map<Object, Boolean> seen)
            throws IOException {
        if (resources == null || seen.put(resources.getCOSObject(), Boolean.TRUE) != null) {
            return;
        }
        for (COSName name : resources.getXObjectNames()) {
            PDXObject xobject = resources.getXObject(name);
            if (xobject instanceof PDImageXObject image) {
                PDImageXObject replacement = recompressImage(document, image);
                if (replacement != null) {
                    resources.put(name, replacement);
                }
            } else if (xobject instanceof PDFormXObject form) {
                recompressResources(document, form.getResources(), seen);
            }
        }
    }

    private PDImageXObject recompressImage(PDDocument document, PDImageXObject image) {
        try {
            if (image.getSoftMask() != null || image.getMask() != null || image.getColorKeyMask() != null) {
                return null;
            }
            int width = image.getWidth();
            int height = image.getHeight();
            boolean oversized = Math.max(width, height) > MAX_IMAGE_EDGE;
            boolean alreadyJpeg = isJpeg(image.getSuffix());
            if (!oversized && alreadyJpeg) {
                return null;
            }
            BufferedImage source = image.getImage();
            if (source == null) {
                return null;
            }
            BufferedImage prepared = prepare(source, oversized);
            PDImageXObject replacement = JPEGFactory.createFromImage(document, prepared, JPEG_QUALITY);
            int previous = streamLength(image);
            int next = streamLength(replacement);
            if (previous > 0 && next >= previous && !oversized) {
                return null;
            }
            return replacement;
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    private static BufferedImage prepare(BufferedImage source, boolean oversized) {
        int width = source.getWidth();
        int height = source.getHeight();
        int max = Math.max(width, height);
        int targetWidth = width;
        int targetHeight = height;
        if (oversized && max > MAX_IMAGE_EDGE) {
            double scale = (double) MAX_IMAGE_EDGE / max;
            targetWidth = Math.max(1, (int) Math.round(width * scale));
            targetHeight = Math.max(1, (int) Math.round(height * scale));
        }
        if (targetWidth == width && targetHeight == height && source.getType() == BufferedImage.TYPE_INT_RGB) {
            return source;
        }
        BufferedImage rgb = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = rgb.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, targetWidth, targetHeight);
        graphics.drawImage(source, 0, 0, targetWidth, targetHeight, null);
        graphics.dispose();
        return rgb;
    }

    private static int streamLength(PDImageXObject image) {
        var stream = image.getCOSObject();
        return stream == null ? -1 : stream.getInt(COSName.LENGTH, -1);
    }

    private static boolean isJpeg(String suffix) {
        if (suffix == null) {
            return false;
        }
        String value = suffix.toLowerCase(Locale.ROOT);
        return "jpg".equals(value) || "jpeg".equals(value);
    }

    private static byte[] saveCompressed(PDDocument document) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        document.save(out, CompressParameters.DEFAULT_COMPRESSION);
        return out.toByteArray();
    }

    private static boolean isReadablePdf(byte[] bytes, int expectedPages) {
        try (PDDocument document = Loader.loadPDF(bytes)) {
            return !document.isEncrypted() && document.getNumberOfPages() == expectedPages;
        } catch (IOException | RuntimeException ex) {
            return false;
        }
    }

    private static byte[] smaller(byte[] left, byte[] right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }
        return right.length < left.length ? right : left;
    }

    static boolean worthwhile(long originalBytes, long savings) {
        if (savings <= 0 || originalBytes <= 0) {
            return false;
        }
        return savings >= MIN_SAVINGS_BYTES || ((double) savings / (double) originalBytes) >= MIN_SAVINGS_RATIO;
    }

    private static boolean looksLikePdf(byte[] data) {
        int limit = Math.min(data.length, 1024);
        for (int i = 0; i <= limit - 4; i++) {
            if (data[i] == '%' && data[i + 1] == 'P' && data[i + 2] == 'D' && data[i + 3] == 'F') {
                return true;
            }
        }
        return false;
    }

    private static String safeMessage(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            return "lecture impossible";
        }
        return message.length() > 180 ? message.substring(0, 180) : message;
    }

    /**
     * Résultat d'analyse d'un document.
     *
     * @param status statut
     * @param originalBytes taille actuelle
     * @param compressedBytes taille estimée après compression, si calculée
     * @param compressed octets compressés, présents seulement si {@code compressible}
     * @param pageCount nombre de pages, si PDF lisible
     * @param detail explication affichable
     */
    public record Analysis(
            String status,
            long originalBytes,
            Long compressedBytes,
            byte[] compressed,
            Integer pageCount,
            String detail) {

        public Analysis {
            compressed = compressed == null ? null : compressed.clone();
        }

        @Override
        public byte[] compressed() {
            return compressed == null ? null : compressed.clone();
        }

        boolean compressible() {
            return "COMPRESSIBLE".equals(status) && compressed != null;
        }

        static Analysis notPdf(long originalBytes) {
            return new Analysis("NOT_PDF", originalBytes, null, null, null,
                    "Document image : la compression PDF ne s'applique pas.");
        }

        static Analysis unreadable(long originalBytes, String detail) {
            return new Analysis("UNREADABLE", originalBytes, null, null, null, detail);
        }

        static Analysis protectedPdf(long originalBytes, String detail) {
            return new Analysis("PROTECTED", originalBytes, null, null, null, detail);
        }

        static Analysis compact(long originalBytes, long bestBytes, int pages) {
            return new Analysis("ALREADY_COMPACT", originalBytes, bestBytes, null, pages,
                    "Le PDF est déjà assez compact pour le chargement.");
        }

        static Analysis compressible(long originalBytes, byte[] compressed, int pages, long savings) {
            int percent = (int) Math.round((savings * 100.0d) / originalBytes);
            return new Analysis("COMPRESSIBLE", originalBytes, (long) compressed.length, compressed, pages,
                    "Compression possible : environ " + percent + " % de moins.");
        }
    }
}
