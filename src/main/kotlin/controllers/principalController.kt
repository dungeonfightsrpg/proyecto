package controllers

import `class`.jugadoresClass
import datos.GestorUsuarios
import datos.SesionJuego
import datos.toJugador
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Node
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.stage.Stage

class PrincipalController {

    var jugador: jugadoresClass? = null
    private val gestorUsuarios = GestorUsuarios()

    @FXML
    fun initialize() {
        sincronizarJugador()
    }

    private fun sincronizarJugador() {
        val activo = jugador ?: SesionJuego.jugadorActual
        if (activo != null) {
            val guardado = gestorUsuarios.obtenerUsuario(activo.nombre)
            val actualizado = guardado?.toJugador() ?: activo
            jugador = actualizado
            SesionJuego.jugadorActual = actualizado
        }
    }

    private fun cambiarPantalla(event: ActionEvent, pathPantalla: String) {
        try {
            val url = javaClass.getResource(pathPantalla)
            if (url == null) {
                println("ERROR: No se ha encontrado la pantalla $pathPantalla")
                return
            }
            val loader = FXMLLoader(url)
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
        sincronizarJugador()
        try {
            val url = javaClass.getResource("/tienda.fxml")
            if (url == null) {
                println("ERROR: No se ha encontrado /tienda.fxml")
                return
            }
            val loader = FXMLLoader(url)
            val root = loader.load<Parent>()

            val controller = loader.getController<tiendaController>()
            controller.setDatosJugador(jugador)

            val stage = (event.source as Node).scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR: No se ha podido cargar la tienda: ${e.message}")
            e.printStackTrace()
        }
    }

    fun actJefes(event: ActionEvent) {
        sincronizarJugador()
        try {
            val loader = FXMLLoader(javaClass.getResource("/Jefes.fxml"))
            val root = loader.load<Parent>()



            val stage = (event.source as Node).scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR: No se ha podido cargar el menu jefes: ${e.message}")
            e.printStackTrace()
        }
    }

    fun actOleadas(event: ActionEvent) {
        sincronizarJugador()
        try {
            val loader = FXMLLoader(javaClass.getResource("/Oleadas.fxml"))
            val root = loader.load<Parent>()

            val oleadasController = loader.getController<OleadasController>()
            jugador?.let { oleadasController.iniciarCombate(it) }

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
        //utilizo el convertidor de json a csv
        gestorUsuarios.convertirJsonACsv()
        jugador = null
        SesionJuego.jugadorActual = null
        cambiarPantalla(event, "/registro.fxml")
    }
}