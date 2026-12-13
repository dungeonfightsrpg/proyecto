import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.input.KeyCombination
import javafx.stage.Stage

class Main : Application() {

  override fun start(stage: Stage) {
    val root = FXMLLoader.load<Parent>(Main::class.java.getResource("registro.fxml"))
    val mainScene = Scene(root, 1920.0, 1080.0)

    stage.title = "DungeonFightsRPG"
    stage.scene = mainScene
    stage.isFullScreen = true
    stage.fullScreenExitHint = ""
    stage.fullScreenExitKeyCombination = KeyCombination.NO_MATCH

    stage.show()
  }
}

fun main() {
  Application.launch(Main::class.java)
}