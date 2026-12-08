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
            <title>%s | Campus Connect</title><style>
            *{box-sizing:border-box}
            body{font-family:"Segoe UI",Arial,sans-serif;background:#f8f9ff;
            color:#17213b;margin:0;padding:24px 16px;line-height:1.6}
            .card{background:#fff;max-width:460px;margin:24px auto;padding:28px;
            border:1px solid #e5e8f2;border-radius:16px;text-align:center}
            h1{font-size:25px;line-height:1.3;margin:12px 0}
            .tag{display:inline-block;padding:5px 12px;border-radius:8px;
            font-weight:700;font-size:13px;background:#f0efff;color:#5549df}
            .ok{background:#dcfce7;color:#166534}
            .wait{background:#fef3c7;color:#92400e}
            .bad{background:#fee2e2;color:#b91c1c}
            input{width:100%%;padding:12px;border:1px solid #cfd3e6;
            border-radius:9px;margin:8px 0;font-size:16px}
            button,.btn{display:block;width:100%%;background:#6257f5;color:#fff;
            border:0;border-radius:9px;padding:13px;margin-top:12px;
            font-weight:700;font-size:15px;cursor:pointer;text-decoration:none}
            .plain{background:#fff;color:#b91c1c;border:1px solid #fecaca}
            .muted{color:#69738b;font-size:14px}svg{max-width:100%%}
            </style></head><body><main class="card">%s</main></body></html>
            """.formatted(escape(title), body));
    }

    static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;").replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
