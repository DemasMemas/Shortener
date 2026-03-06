package shortener.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import shortener.services.UrlService
import kotlinx.serialization.Serializable

@Serializable
data class ShortenRequest(val url: String)

@Serializable
data class ShortenResponse(val shortUrl: String)

fun Route.shortenRoutes() {
    val urlService = UrlService(redisHost = System.getenv("REDIS_HOST") ?: "localhost")

    route("/api") {
        post("/shorten") {
            val request = call.receive<ShortenRequest>()
            val code = urlService.shortenUrl(request.url)
            val shortUrl = "http://localhost:8080/$code"
            call.respond(HttpStatusCode.Created, ShortenResponse(shortUrl))
        }
    }

    get("/{code}") {
        val code = call.parameters["code"] ?: return@get call.respondText(
            "Missing code",
            status = HttpStatusCode.BadRequest
        )
        val originalUrl = urlService.getOriginalUrl(code)
        if (originalUrl != null) {
            call.respondRedirect(originalUrl, permanent = false)
        } else {
            call.respondText("Not found", status = HttpStatusCode.NotFound)
        }
    }
}