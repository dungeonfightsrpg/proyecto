package controllers

import `class`.Caballero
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
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.stage.Stage

class JefesController {
    // inicio las variables
    @FXML private lateinit var lblNivelActual: Label
    @FXML private lateinit var lblEstado: Label
    @FXML private lateinit var btnJefe5: Button
    @FXML private lateinit var btnJefe10: Button
    @FXML private lateinit var btnJefe20: Button
    @FXML private lateinit var btnJefe40: Button

    private val gestorUsuarios = GestorUsuarios()
    private var jugador: jugadoresClass? = null

    @FXML
    fun initialize() {
        val activo = SesionJuego.jugadorActual
        jugador = if (activo != null) {
            val actualizado = gestorUsuarios.obtenerUsuario(activo.nombre)?.toJugador() ?: activo
            SesionJuego.jugadorActual = actualizado
            actualizado
        } else {
            Caballero("Caballero")
        }

        actualizarEstadoBotones()
    }

    private fun actualizarEstadoBotones() {
        val nivel = jugador?.nivel ?: 1
        lblNivelActual.text = "Tu nivel actual: $nivel"

        // niveles requeridos para cada jefe
        configurarBotonJefe(btnJefe5, "Rey del bosque", 5, nivel)
        configurarBotonJefe(btnJefe10, "Rey del castillo", 10, nivel)
        configurarBotonJefe(btnJefe20, "Rey del volcan", 25, nivel)
        configurarBotonJefe(btnJefe40, "La isla maldita", 50, nivel)
    }

    private fun configurarBotonJefe(boton: Button, nombre: String, nivelRequerido: Int, nivelJugador: Int) {
        boton.styleClass.removeAll("boss-button", "boss-locked")
        if (nivelJugador >= nivelRequerido) {
            boton.text = "$nombre (Nv. $nivelRequerido)"
            boton.styleClass.add("boss-button")
        } else {
            boton.text = "$nombre (Req. Nv. $nivelRequerido)"
            boton.styleClass.add("boss-locked")
        }
    }

    @FXML
    fun irJefe5(event: ActionEvent) {
        intentarEntrarJefe(event, nivelRequerido = 5, rutaFxml = "/jefe5.fxml")
    }

    @FXML
    fun irJefe10(event: ActionEvent) {
        intentarEntrarJefe(event, nivelRequerido = 10, rutaFxml = "/jefe10.fxml")
    }

    @FXML
    fun irJefe20(event: ActionEvent) {
        intentarEntrarJefe(event, nivelRequerido = 25, rutaFxml = "/jefe25.fxml")
    }

    @FXML
    fun irJefe50(event: ActionEvent) {
        intentarEntrarJefe(event, nivelRequerido = 50, rutaFxml = "/jefe50.fxml")
    }

    private fun intentarEntrarJefe(event: ActionEvent, nivelRequerido: Int, rutaFxml: String) {
        // reviso que cumplas con el nivel minimo del jefe sino te manda error
        val nivel = jugador?.nivel ?: 1
        if (nivel < nivelRequerido) {
            lblEstado.text = "Necesitas nivel $nivelRequerido para enfrentarte a este jefe (eres nivel: $nivel)"
            return
        }

        cambiarPantalla(event, rutaFxml)
    }

    @FXML
    // para volver al menu
    fun volverAlMenu(event: ActionEvent) {
        cambiarPantalla(event, "/principal.fxml")
    }

    private fun cambiarPantalla(event: ActionEvent, pathPantalla: String) {
        try {
            val url = javaClass.getResource(pathPantalla)
            if (url == null) {
                // Reviso que todo funcione correctamente sino te saco con mensaje de error si no esta el archivo
                lblEstado.text = "Aun falta crear el archivo $pathPantalla"
                println("Error No se ha encontrado $pathPantalla")
                return
            }

            val loader = FXMLLoader(url)
            val root = loader.load<Parent>()

            val stage = (event.source as Node).scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR al cargar $pathPantalla: ${e.message}")
            e.printStackTrace()
        }
    }
}