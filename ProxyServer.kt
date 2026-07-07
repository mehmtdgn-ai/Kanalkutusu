package com.kanalkutusu.app

import android.content.res.AssetManager
import fi.iki.elonen.NanoHTTPD
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Serves the bundled web UI on http://127.0.0.1:<port>/ and proxies every
 * Xtream Codes API / stream request through native (non-browser) HTTP calls,
 * so CORS restrictions imposed by the remote IPTV server never apply.
 *
 * Live HLS manifests (.m3u8) are rewritten so that every segment/sub-playlist
 * reference is resolved to an absolute URL and routed back through this same
 * proxy, which lets hls.js in the WebView play streams from any server
 * regardless of that server's CORS policy.
 */
class ProxyServer(port: Int, private val assets: AssetManager) : NanoHTTPD("127.0.0.1", port) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    override fun serve(session: IHTTPSession): Response {
        return try {
            when (session.uri) {
                "/", "/index.html" -> serveAsset("index.html", "text/html; charset=utf-8")
                "/proxy" -> handleProxy(session)
                else -> newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "not found")
            }
        } catch (e: Exception) {
            newFixedLengthResponse(
                Response.Status.INTERNAL_ERROR,
                "text/plain",
                "proxy hatası: ${e.message}"
            )
        }
    }

    private fun serveAsset(name: String, mime: String): Response {
        val stream = assets.open(name)
        val bytes = stream.readBytes()
        stream.close()
        val resp = newFixedLengthResponse(Response.Status.OK, mime, ByteArrayInputStream(bytes), bytes.size.toLong())
        resp.addHeader("Cache-Control", "no-store")
        return resp
    }

    private fun handleProxy(session: IHTTPSession): Response {
        val target = session.parameters["url"]?.firstOrNull()
            ?: return newFixedLengthResponse(Response.Status.BAD_REQUEST, "text/plain", "eksik url parametresi")

        val reqBuilder = Request.Builder().url(target)
        session.headers["range"]?.let { reqBuilder.addHeader("Range", it) }

        client.newCall(reqBuilder.build()).execute().use { upstream ->
            val bodyBytes = upstream.body?.bytes() ?: ByteArray(0)
            val contentType = upstream.header("Content-Type") ?: "application/octet-stream"
            val looksLikeManifest = target.substringBefore('?').endsWith(".m3u8") ||
                contentType.contains("mpegurl", ignoreCase = true)

            val status = if (upstream.code == 206) Response.Status.PARTIAL_CONTENT else Response.Status.OK

            val response = if (looksLikeManifest) {
                val rewritten = rewriteManifest(String(bodyBytes, Charsets.UTF_8), target)
                newFixedLengthResponse(status, "application/vnd.apple.mpegurl", rewritten)
            } else {
                newFixedLengthResponse(status, contentType, ByteArrayInputStream(bodyBytes), bodyBytes.size.toLong())
            }

            response.addHeader("Access-Control-Allow-Origin", "*")
            upstream.header("Content-Range")?.let { response.addHeader("Content-Range", it) }
            upstream.header("Accept-Ranges")?.let { response.addHeader("Accept-Ranges", it) }
            return response
        }
    }

    /** Resolves every relative URI in an HLS playlist to an absolute URL, then
     *  routes it back through /proxy so hls.js never talks to the remote
     *  server directly. */
    private fun rewriteManifest(body: String, baseUrl: String): String {
        val base = baseUrl.toHttpUrlOrNull() ?: return body
        val attrUriPattern = Regex("URI=\"([^\"]+)\"")

        val out = StringBuilder()
        for (rawLine in body.lines()) {
            val line = rawLine.trimEnd('\r')
            when {
                line.isBlank() -> out.append(line).append('\n')
                line.startsWith("#") -> {
                    val rewritten = attrUriPattern.replace(line) { m ->
                        val abs = base.resolve(m.groupValues[1])?.toString() ?: m.groupValues[1]
                        "URI=\"" + toProxyUrl(abs) + "\""
                    }
                    out.append(rewritten).append('\n')
                }
                else -> {
                    val abs = base.resolve(line.trim())?.toString() ?: line.trim()
                    out.append(toProxyUrl(abs)).append('\n')
                }
            }
        }
        return out.toString()
    }

    private fun toProxyUrl(absoluteUrl: String): String =
        "/proxy?url=" + URLEncoder.encode(absoluteUrl, "UTF-8")
}
