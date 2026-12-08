package controllers

import Class.GestorUsuarios
import Class.toJugador
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.PasswordField
import javafx.scene.control.TextField
import javafx.stage.Stage

class registroController {
    // Incializo las variables con fxml
    @FXML private lateinit var txtLoginUsuario: TextField
    @FXML private lateinit var txtLoginPassword: PasswordField
    @FXML private lateinit var btnLogin: Button

    @FXML private lateinit var txtRegistroUsuario: TextField
    @FXML private lateinit var txtRegistroPassword: PasswordField
    @FXML private lateinit var btnRegistro: Button

    @FXML private lateinit var lblEstado: Label

    private val gestorUsuarios = GestorUsuarios()

    @FXML
    fun initialize() {
        btnLogin.setOnAction { manejarLogin() }
        btnRegistro.setOnAction { manejarRegistro() }
    }

    // En caso de que todo haya salido bien mando mensaje de confirmacion y limpio los textfield
    private fun manejarRegistro() {
        //Declaro variable ok y mensaje mediante desestructuracion ok tipo boolean
        val (ok, mensaje) = gestorUsuarios.registrar(
            txtRegistroUsuario.text,
            txtRegistroPassword.text
        )
        lblEstado.text = mensaje

        if (ok) {
            txtRegistroUsuario.clear()
            txtRegistroPassword.clear()
        }
    }

    private fun manejarLogin() {
        // Declaro variable ok y usuario mediante desestructuracion ok tipo boolean
        val (ok, usuario) = gestorUsuarios.iniciarSesion(
            txtLoginUsuario.text,
            txtLoginPassword.text
        )

        if (ok && usuario != null) {
            val jugador = usuario.toJugador()
            lblEstado.text = "Bienvenido ${jugador.nombre}"

            //Necesitamos cambiarlo a la ubicacion del memu que aun no esta
            val loader = FXMLLoader(javaClass.getResource("/Oleadas.fxml"))
            val root = loader.load<Parent>()
            val oleadasController = loader.getController<OleadasController>()
            oleadasController.iniciarCombate(jugador)

            val stage = btnLogin.scene.window as Stage
            stage.scene = Scene(root)
            stage.show()
        } else {
            lblEstado.text = "Usuario o contrasena incorrectos"
        }
    }
}