import io.ktor.client.*
import io.ktor.client.engine.java.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*

object FiftyFiveCharge {
    val client = HttpClient(Java) {
        install(Logging) {
            level = LogLevel.NONE
        }
        install(HttpCookies)
        install(HttpTimeout) {
            requestTimeoutMillis = 5*1000
        }
        BrowserUserAgent()
    }

    suspend fun startLoading(id: String, rfid: String) =
        sessionAction(id, """{"0":{"handler":"\\LMS\\EV\\AsyncServices\\RechargeSpotsAsyncService","method":"action","params":{"action":"StartTransaction","rechargeSpotId":"$id","clickedButtonId":0,"channel":"1","customer":null,"card":"$rfid"}}}""")

    suspend fun stopLoading(id: String) =
        sessionAction(id, """{"0":{"handler":"\\LMS\\EV\\AsyncServices\\RechargeSpotsAsyncService","method":"action","params":{"action":"StopTransaction","rechargeSpotId":"$id","clickedButtonId":0,"channel":"1"}}}""")

    suspend fun resetStation(id: String) = sessionAction(id, "")

    suspend fun sessionAction(id: String, request: String): String {
        client.get("https://50five-sde.evc-net.com/RechargeSpots/Detail/$id")
        return client.get("https://50five-sde.evc-net.com/api/ajax") {
            url {
                parameters.append("requests", request)
                parameters.append("metricKey", "RechargeSpotDashboard_1021")
            }
        }.bodyAsText()
    }

    suspend fun login(userEmail: String, userPwd: String) {
        client.get("https://50five-sde.evc-net.com/Login/Login")

        client.submitFormWithBinaryData(
            url = "https://50five-sde.evc-net.com/Login/Login",
            formData = formData {
                append("emailField", userEmail)
                append("passwordField", userPwd)
                append("Login", "Anmelden")
            }
        )
    }
}
