import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;

/** Shared HTML layout and escaping. */
final class Page {

    private Page() { }

    static void send(HttpServletResponse response, int status,
                     String title, String body) throws IOException {
        response.setStatus(status);
        response.setContentType("text/html;charset=UTF-8");
        // Ticket links are private: keep them out of caches and referrers.
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.getWriter().println("""
            <!DOCTYPE html><html lang="en"><head><meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>%s | Campus Connect</title>
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Instrument+Serif:ital@0;1&family=Barlow:wght@300;400;500;600&display=swap">
            <link rel="stylesheet" href="style.css">
            </head><body class="message">
            <a href="index.html" class="logo">CampusConnect.</a>
            <main class="panel glass">%s</main></body></html>
            """.formatted(escape(title), body));
    }

    static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;").replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
