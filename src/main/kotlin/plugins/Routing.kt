package shortener.plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import shortener.routes.shortenRoutes

fun Application.configureRouting() {
    routing {
        shortenRoutes()
    }
}