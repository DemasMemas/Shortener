package shortener

import io.ktor.server.application.install
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import shortener.plugins.*
import io.ktor.server.plugins.callloging.*
import org.slf4j.event.Level

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(CallLogging) {
            level = Level.INFO
        }
        configureSerialization()
        configureRouting()
    }.start(wait = true)
}