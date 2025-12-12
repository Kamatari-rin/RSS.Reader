package com.example.rss.ui.rendering;

import com.example.rss.core.domain.FeedEntry;
import com.example.rss.ui.model.FeedEntryVm;

public final class FeedHtmlRenderer {

    private FeedHtmlRenderer() {}

    public static String fromDomain(FeedEntry entry) {
        if (entry == null) {
            return "<html><body><i>No news selected.</i></body></html>";
        }
        return buildHtml(
                entry.title(),
                entry.publishedAt(),
                entry.link(),
                entry.content()
        );
    }

    public static String fromVm(FeedEntryVm vm) {
        if (vm == null) {
            return "<html><body><i>No news selected.</i></body></html>";
        }
        return buildHtml(
                vm.title(),
                vm.publishedAt(),
                vm.link(),
                vm.contentHtml()
        );
    }

    private static final String GLOBAL_CSS = """
        body { font-family: sans-serif; margin: 8px; }
        h2 { margin-top: 0; }
        p { margin: 4px 0; }
        a { color: #0066cc; text-decoration: none; }
        a:hover { text-decoration: underline; }
        img { max-width: 100%; height: auto; display: block; margin: 8px 0; }
        hr { margin: 8px 0; }
    """;

    private static String buildHtml(String title,
                                    Object publishedAt,
                                    String link,
                                    String contentHtml) {

        String safeContent = contentHtml == null ? "" : contentHtml;

        safeContent = safeContent.replaceAll("(?i)\\swidth=\"[^\"]*\"", "");
        safeContent = safeContent.replaceAll("(?i)\\sheight=\"[^\"]*\"", "");

        safeContent = safeContent.replaceAll(
                "(?i)<img([^>]*?)>",
                "<img$1 width=\"600\" style=\"display:block;margin:8px 0;\">"
        );

        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><style>")
                .append(GLOBAL_CSS)
                .append("</style></head><body>");

        if (title != null) {
            sb.append("<h2>").append(escapeHtml(title)).append("</h2>");
        }

        if (publishedAt != null) {
            sb.append("<p><b>Date:</b> ").append(publishedAt).append("</p>");
        }

        if (link != null && !link.isBlank()) {
            String escLink = escapeHtml(link);
            sb.append("<p><a href='").append(escLink).append("'>")
                    .append(escLink).append("</a></p>");
        }

        if (!safeContent.isEmpty()) {
            sb.append("<hr/>")
                    .append("<div class='content'>")
                    .append(safeContent)
                    .append("</div>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
