import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.delay

fun main() {
    embeddedServer(Netty, port = 8080) {
        routing {
            get("/download/{id}") {
                val id = call.parameters["id"] ?: "unknown"
                delay(2000) // 동시 실행 개수 관찰을 위한 의도적인 지연
                call.respondText("id=$id")
            }
        }
    }.start(wait = true)
}