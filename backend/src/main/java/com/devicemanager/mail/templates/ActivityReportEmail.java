package com.devicemanager.mail.templates;

import com.devicemanager.mail.RenderedEmail;

import java.util.ArrayList;
import java.util.List;

/**
 * Rapport d'activité d'un casino sur une période close.
 */
public final class ActivityReportEmail {

    private ActivityReportEmail() {
    }

    public record Section(String title, int total, List<String> lines) {
        public Section {
            lines = lines == null ? List.of() : List.copyOf(lines);
        }
    }

    public record Context(String casinoName, String periodLabel, String frequencyLabel, List<Section> sections) {
        public Context {
            sections = sections == null ? List.of() : List.copyOf(sections);
        }
    }

    public static RenderedEmail render(Context ctx) {
        int total = ctx.sections().stream().mapToInt(Section::total).sum();
        String subject = "Rapport d'activité " + ctx.frequencyLabel() + " — " + ctx.periodLabel();

        StringBuilder text = new StringBuilder();
        text.append("Bonjour,\n\n");
        text.append("Voici le rapport d'activité DeviceManager.\n\n");
        text.append("Casino : ").append(nullToDash(ctx.casinoName())).append('\n');
        text.append("Période : ").append(ctx.periodLabel()).append('\n');
        text.append("Fréquence : ").append(ctx.frequencyLabel()).append('\n');
        text.append("Événements : ").append(total).append("\n\n");
        for (Section section : ctx.sections()) {
            text.append(section.title()).append(" (").append(section.total()).append(")\n");
            if (section.lines().isEmpty()) {
                text.append("- aucun\n");
            } else {
                for (String line : section.lines()) {
                    text.append("- ").append(line).append('\n');
                }
                if (section.total() > section.lines().size()) {
                    text.append("- … ").append(section.total() - section.lines().size())
                            .append(" autre(s) événement(s) non détaillé(s)\n");
                }
            }
            text.append('\n');
        }
        text.append("Les destinataires sont les comptes autorisés à recevoir les mails dans les paramètres.\n\n");
        text.append("— DeviceManager\n");

        StringBuilder html = new StringBuilder();
        html.append("<p style=\"margin:0 0 12px;\">Bonjour,</p>");
        html.append("<p style=\"margin:0 0 12px;\">Voici le rapport d'activité DeviceManager.</p>");
        html.append("<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" style=\"margin:0 0 16px;font-size:14px;\">");
        html.append(row("Casino", ctx.casinoName()));
        html.append(row("Période", ctx.periodLabel()));
        html.append(row("Fréquence", ctx.frequencyLabel()));
        html.append(row("Événements", String.valueOf(total)));
        html.append("</table>");
        for (Section section : ctx.sections()) {
            html.append("<p style=\"margin:16px 0 6px;font-weight:600;\">")
                    .append(EmailHtml.escapeHtml(section.title()))
                    .append(" (").append(section.total()).append(")</p>");
            html.append(EmailHtml.bulletList(section.lines()));
            if (section.total() > section.lines().size()) {
                html.append("<p style=\"margin:0 0 12px;color:#6b7280;\">… ")
                        .append(section.total() - section.lines().size())
                        .append(" autre(s) événement(s) non détaillé(s).</p>");
            }
        }
        html.append("<p style=\"margin:16px 0 0;\">Les destinataires sont les comptes autorisés ")
                .append("à recevoir les mails dans les paramètres.</p>");

        String htmlDoc = EmailHtml.emailShell("Rapport d'activité", html.toString(), null, null);
        return new RenderedEmail(subject, text.toString(), htmlDoc);
    }

    private static String row(String label, String value) {
        return "<tr><td style=\"padding:2px 12px 2px 0;color:#6b7280;\">"
                + EmailHtml.escapeHtml(label)
                + "</td><td><strong>"
                + EmailHtml.escapeHtml(nullToDash(value))
                + "</strong></td></tr>";
    }

    private static String nullToDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    public static List<String> cap(List<String> lines, int max) {
        if (lines == null || lines.size() <= max) {
            return lines == null ? List.of() : lines;
        }
        return new ArrayList<>(lines.subList(0, max));
    }
}
