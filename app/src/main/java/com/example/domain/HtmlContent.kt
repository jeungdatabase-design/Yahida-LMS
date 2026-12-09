package com.example.domain

/**
 * Utilitas untuk teks materi yang boleh berisi HTML.
 *
 * - [looksLikeHtml] mendeteksi apakah isi materi memakai tag HTML (snippet maupun dokumen penuh).
 * - [isFullHtmlDocument] mendeteksi dokumen HTML lengkap (`<!DOCTYPE>`, `<html>`, `<head>`, `<style>`).
 * - [sanitize] membuang tag/atribut berbahaya (script, iframe, event handler, javascript:, CSS expression/@import)
 *   sambil mempertahankan `<style>` dan struktur HTML5 edukasi (header, nav, section, article, table, rtl).
 * - [buildDocument] merender dokumen penuh apa adanya (dengan penyesuaian responsif aman) atau
 *   membungkus snippet HTML dengan warna sesuai tema aplikasi.
 */
object HtmlContent {

    private val KNOWN_TAG = Regex(
        "<\\s*(?:!doctype\\b|/?\\s*(?:html|head|body|header|main|nav|article|section|aside|footer|style|" +
            "figure|figcaption|details|summary|dl|dt|dd|p|br|b|i|u|s|strong|em|h[1-6]|ul|ol|li|div|span|a|" +
            "img|table|thead|tbody|tfoot|tr|td|th|blockquote|hr|font|sub|sup|pre|code|mark|small|center)\\b[^>]*>)",
        RegexOption.IGNORE_CASE
    )

    private val FULL_DOC_TAG = Regex(
        "<\\s*(?:!doctype\\b|/?\\s*(?:html|head|body)\\b[^>]*>)",
        RegexOption.IGNORE_CASE
    )

    private val HAS_STYLE_TAG = Regex(
        "<\\s*style\\b[^>]*>.*?<\\s*/\\s*style\\s*>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val BLOCK_LEVEL = Regex(
        "<\\s*(br|p|div|li|ul|ol|table|tr|h[1-6]|blockquote|pre|hr|header|main|nav|article|section|footer)\\b",
        RegexOption.IGNORE_CASE
    )

    private val DANGEROUS_BLOCKS = Regex(
        "<\\s*(script|iframe|object|embed|form|applet)\\b[^>]*>.*?<\\s*/\\s*\\1\\s*>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val DANGEROUS_SINGLE = Regex(
        "<\\s*/?\\s*(script|iframe|object|embed|form|applet|link|base|input|button|textarea|select)\\b[^>]*>",
        RegexOption.IGNORE_CASE
    )

    private val META_REFRESH = Regex(
        "<\\s*meta\\b[^>]*http-equiv\\s*=\\s*[\"']?refresh[^>]*>",
        RegexOption.IGNORE_CASE
    )

    private val STYLE_BLOCK = Regex(
        "(<\\s*style\\b[^>]*>)(.*?)(<\\s*/\\s*style\\s*>)",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val UNSAFE_CSS = Regex(
        "(expression\\s*\\(|javascript\\s*:|vbscript\\s*:|behavior\\s*:|@import\\b[^;]*;?)",
        RegexOption.IGNORE_CASE
    )

    private val EVENT_ATTR = Regex(
        "\\son[a-z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)",
        RegexOption.IGNORE_CASE
    )

    private val JS_URL = Regex(
        "(href|src|xlink:href|action|formaction)\\s*=\\s*([\"']?)\\s*(javascript|vbscript|data:text/html)[^\"'>\\s]*\\2",
        RegexOption.IGNORE_CASE
    )

    private val HEAD_CLOSE = Regex("</\\s*head\\s*>", RegexOption.IGNORE_CASE)
    private val BODY_OPEN = Regex("<\\s*body\\b[^>]*>", RegexOption.IGNORE_CASE)
    private val HEAD_OR_STYLE_BLOCK = Regex(
        "<\\s*(head|style)\\b[^>]*>.*?<\\s*/\\s*\\1\\s*>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    fun looksLikeHtml(text: String): Boolean = KNOWN_TAG.containsMatchIn(text)

    fun isFullHtmlDocument(text: String): Boolean =
        FULL_DOC_TAG.containsMatchIn(text) || HAS_STYLE_TAG.containsMatchIn(text)

    fun countReadableWords(text: String): Int {
        val withoutHeadStyle = HEAD_OR_STYLE_BLOCK.replace(text, " ")
        val stripped = withoutHeadStyle.replace(Regex("<[^>]*>"), " ").trim()
        return if (stripped.isEmpty()) 0 else stripped.split(Regex("\\s+")).size
    }

    fun sanitize(html: String): String {
        var out = html
        out = DANGEROUS_BLOCKS.replace(out, "")
        out = DANGEROUS_SINGLE.replace(out, "")
        out = META_REFRESH.replace(out, "")
        out = STYLE_BLOCK.replace(out) { match ->
            val open = match.groupValues[1]
            val css = UNSAFE_CSS.replace(match.groupValues[2], "")
            val close = match.groupValues[3]
            "$open$css$close"
        }
        out = EVENT_ATTR.replace(out, "")
        out = JS_URL.replace(out, "\$1=\"#\"")
        return out
    }

    /** Warna dalam format "#RRGGBB". */
    fun buildDocument(
        bodyHtml: String,
        textColor: String,
        mutedColor: String,
        linkColor: String,
        lineColor: String
    ): String {
        val normalized = bodyHtml.replace("\r\n", "\n")
        var safe = sanitize(normalized)

        // Jika dokumen HTML lengkap (memiliki <!DOCTYPE>, <html>, <head>, atau <body>),
        // pertahankan seluruh struktur & <style> penulis sambil menyisipkan pengaman responsif mobile.
        if (FULL_DOC_TAG.containsMatchIn(safe)) {
            val mobileGuardCss = """
<style id="yahida-mobile-guard">
html, body { max-width: 100%; overflow-x: hidden; }
body { overflow-wrap: break-word; word-wrap: break-word; }
img, video, svg { max-width: 100%; height: auto; }
@media (max-width: 680px) {
  table { display: block; width: 100%; overflow-x: auto; -webkit-overflow-scrolling: touch; }
}
</style>
""".trimIndent()
            return when {
                HEAD_CLOSE.containsMatchIn(safe) ->
                    HEAD_CLOSE.replaceFirst(safe, "$mobileGuardCss\n</head>")
                BODY_OPEN.containsMatchIn(safe) -> {
                    val match = BODY_OPEN.find(safe)
                    if (match != null) {
                        safe.substring(0, match.range.last + 1) +
                            "\n$mobileGuardCss" +
                            safe.substring(match.range.last + 1)
                    } else {
                        "$mobileGuardCss\n$safe"
                    }
                }
                else -> "$mobileGuardCss\n$safe"
            }
        }

        // Jika tidak ada tag blok sama sekali pada snippet teks, pertahankan baris baru yang diketik guru.
        if (!BLOCK_LEVEL.containsMatchIn(safe)) {
            safe = safe.replace("\n", "<br>")
        }
        return """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
* { box-sizing: border-box; }
html, body { margin: 0; padding: 0; background: transparent; max-width: 100%; overflow-x: hidden; }
body {
  color: $textColor;
  font-family: sans-serif;
  font-size: 16px;
  line-height: 1.65;
  overflow-wrap: anywhere;
  word-wrap: break-word;
}
p { margin: 0 0 12px 0; }
h1, h2, h3, h4, h5, h6 { line-height: 1.3; margin: 18px 0 8px 0; }
h1 { font-size: 1.5em; } h2 { font-size: 1.35em; } h3 { font-size: 1.2em; }
ul, ol { margin: 0 0 12px 0; padding-left: 22px; }
li { margin-bottom: 4px; }
a { color: $linkColor; }
img, video, svg { max-width: 100%; height: auto; border-radius: 8px; }
table { border-collapse: collapse; width: 100%; max-width: 100%; display: block; overflow-x: auto; -webkit-overflow-scrolling: touch; margin: 8px 0 14px 0; }
th, td { border: 1px solid $lineColor; padding: 8px 10px; text-align: left; }
th { font-weight: 700; }
blockquote { border-left: 3px solid $linkColor; margin: 8px 0; padding: 4px 12px; color: $mutedColor; }
pre, code { background: rgba(127,127,127,0.16); border-radius: 6px; padding: 2px 6px; white-space: pre-wrap; }
hr { border: 0; border-top: 1px solid $lineColor; margin: 14px 0; }
[lang="ar"], [dir="rtl"] { font-family: "Noto Naskh Arabic", "Amiri", serif; direction: rtl; unicode-bidi: isolate; }
</style>
</head>
<body>$safe</body>
</html>
""".trimIndent()
    }
}
