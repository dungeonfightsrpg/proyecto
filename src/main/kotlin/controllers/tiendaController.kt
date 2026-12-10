package controllers

import `class`.jugadoresClass
import javafx.event.ActionEvent
import javafx.fxml.FXMLLoader
import javafx.scene.Node
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.stage.Stage
import kotlin.jvm.javaClass


class tiendaController {

    var jugador: jugadoresClass? = null

    private fun cambiarPantalla(event: ActionEvent, pathPantalla: String) {
        try {
            val loader = FXMLLoader(javaClass.getResource(pathPantalla))
            val root = loader.load<Parent>()

            val stage = (event.source as Node).scene.window as Stage

            val scene = Scene(root, 1920.0, 1080.0)
            stage.scene = scene
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR: No se ha podido cargar la pantalla $pathPantalla: ${e.message}")
            e.printStackTrace()
        }
    }
}