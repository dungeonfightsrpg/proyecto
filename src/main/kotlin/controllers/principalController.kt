package controllers

import javafx.event.ActionEvent 
import javafx.fxml.FXML 
import javafx.fxml.FXMLLoader 
import javafx.scene.Node 
import javafx.scene.Parent 
import javafx.scene.Scene 
import javafx.stage.Stage
import `class`.jugadoresClass

class PrincipalController {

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
    
    fun actTienda(event: ActionEvent) {
        cambiarPantalla(event, "/tienda.fxml")
    }

    fun actJefes(event: ActionEvent) {
        cambiarPantalla(event, "FALTA POR HACER")
    }

    fun actOleadas(event: ActionEvent) {
        try {
            val loader = FXMLLoader(javaClass.getResource("/Oleadas.fxml"))
            val root = loader.load<Parent>()

            val oleadasController = loader.getController<OleadasController>()
            if (jugador != null) {
                oleadasController.iniciarCombate(jugador!!)
            }

            val stage = (event.source as Node).scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR: No se ha podido cargar Oleadas: ${e.message}")
            e.printStackTrace()
        }
    }

    fun actCerrarSesion(event: ActionEvent) {
        cambiarPantalla(event, "/registro.fxml")
    }
}