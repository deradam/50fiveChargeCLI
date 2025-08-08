import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.subcommands
import kotlinx.coroutines.runBlocking
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.inspector.TagInspector
import java.io.FileInputStream


data class Configuration(var chargerId:String="", var card:String="", var username:String="", var password:String="")
lateinit var Config: Configuration

class CmdMain:CliktCommand(){
    override fun run() = runBlocking {
        val loaderOptions = LoaderOptions()
        val tagInspector = TagInspector { tag -> tag.className == "Configuration" }
        loaderOptions.tagInspector = tagInspector
        Config = Yaml(loaderOptions).load(FileInputStream("config.yaml"))
        FiftyFiveCharge.login(Config.username, Config.password)
    }
}
class StartLoading : CliktCommand(help = "Start loading",name ="start") {
    override fun run(): Unit = runBlocking{println(FiftyFiveCharge.startLoading(Config.chargerId, Config.card))}
}
class StopLoading : CliktCommand(help = "Stop loading",name ="stop") {
    override fun run(): Unit = runBlocking{println(FiftyFiveCharge.stopLoading(Config.chargerId))}
}
class Restart : CliktCommand(help = "Restart device",name ="restart") {
    override fun run(): Unit = runBlocking{println(FiftyFiveCharge.resetStation(Config.chargerId))}
}

fun main(args: Array<String>) = CmdMain().subcommands(StartLoading(), StopLoading(), Restart()).main(args)