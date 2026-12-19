package com.devicemanager.mail.templates;

import com.devicemanager.mail.RenderedEmail;

/**
 * E-mail d'invitation à consulter un parc informatique en lecture seule.
 */
public final class ParcPublicShareEmail {

    private ParcPublicShareEmail() {
    }

    public record Context(String casinoNom, String parcNom, String shareUrl) {
    }

    public static RenderedEmail render(Context ctx) {
        String casino = blankOr(ctx.casinoNom(), "votre casino");
        String parc = blankOr(ctx.parcNom(), "parc informatique");
        String url = blankOr(ctx.shareUrl(), "");

        String subject = "DeviceManager — consultation du parc informatique";
        String text = """
                Bonjour,

                Un accès en lecture seule au parc informatique de %s (%s) vous a été transmis.
                Ouvrez ce lien pour consulter l'ensemble des machines :

                %s

                Ce lien ne permet aucune modification. Les mots de passe des machines ne sont pas affichés.
                Si vous n'attendiez pas cet e-mail, ignorez-le.

                — DeviceManager
                """.formatted(casino, parc, url);

        String bodyHtml = """
                <p style="margin:0 0 12px;">Bonjour,</p>
                <p style="margin:0 0 12px;">Un accès en <strong>lecture seule</strong> au parc informatique de
                <strong>%s</strong> (%s) vous a été transmis.</p>
                <p style="margin:0 0 12px;">Ce lien ne permet aucune modification. Les mots de passe des machines
                ne sont pas affichés.</p>
                <p style="margin:16px 0 0;font-size:13px;color:#6b7280;">Si vous n'attendiez pas cet e-mail, ignorez-le.</p>
                """.formatted(EmailHtml.escapeHtml(casino), EmailHtml.escapeHtml(parc));

        String html = EmailHtml.emailShell(
                "Consultation du parc informatique",
                bodyHtml,
                "Consulter le parc",
                url);
        return new RenderedEmail(subject, text, html);
    }

    private static String blankOr(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
