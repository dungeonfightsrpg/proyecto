package controllers

import datos.GestorUsuarios
import datos.toJugador
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.geometry.Pos
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.PasswordField
import javafx.scene.control.TextField
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.scene.layout.StackPane
import javafx.scene.layout.VBox
import javafx.stage.Modality
import javafx.stage.Stage

class registroController {
    @FXML private lateinit var rootPane: StackPane

    @FXML private lateinit var txtLoginUsuario: TextField
    @FXML private lateinit var txtLoginPassword: PasswordField
    @FXML private lateinit var btnLogin: Button

    @FXML private lateinit var txtRegistroUsuario: TextField
    @FXML private lateinit var txtRegistroPassword: PasswordField
    @FXML private lateinit var btnRegistro: Button

    @FXML private lateinit var lblEstado: Label

    private val gestorUsuarios = GestorUsuarios()
    private var bufferTeclas = ""
    private var popupMostrado = false

    @FXML
    fun initialize() {
        btnLogin.setOnAction { manejarLogin() }
        btnRegistro.setOnAction { manejarRegistro() }

        txtLoginUsuario.setOnAction { manejarLogin() }
        txtLoginPassword.setOnAction { manejarLogin() }

        txtRegistroUsuario.setOnAction { manejarRegistro() }
        txtRegistroPassword.setOnAction { manejarRegistro() }

        txtLoginUsuario.textProperty().addListener { _, _, newValue -> comprobar67(newValue) }
        txtRegistroUsuario.textProperty().addListener { _, _, newValue -> comprobar67(newValue) }

        rootPane.setOnKeyTyped { event ->
            bufferTeclas += event.character
            if (bufferTeclas.length > 10) {
                bufferTeclas = bufferTeclas.takeLast(10)
            }
            if (bufferTeclas.endsWith("67") && !popupMostrado) {
                mostrarPopup67()
            }
        }
    }

    private fun comprobar67(texto: String) {
        if (texto.contains("67") && !popupMostrado) {
            mostrarPopup67()
        }
    }

    private fun mostrarPopup67() {
        popupMostrado = true
        val popupStage = Stage()
        popupStage.initModality(Modality.APPLICATION_MODAL)
        popupStage.title = "67"

        val url = javaClass.getResource("/assets/images/67.png")
        val content = if (url != null) {
            val imgView = ImageView(Image(url.toExternalForm()))
            imgView.fitWidth = 400.0
            imgView.fitHeight = 400.0
            imgView.isPreserveRatio = true
            VBox(imgView).apply {
                alignment = Pos.CENTER
                style = "-fx-background-color: #1A1412; -fx-padding: 20;"
            }
        } else {
            val label = Label("67").apply {
                style = "-fx-font-size: 80px; -fx-text-fill: #E6C280; -fx-font-weight: bold;"
            }
            VBox(label).apply {
                alignment = Pos.CENTER
                style = "-fx-background-color: #1A1412; -fx-padding: 40;"
            }
        }

        popupStage.setOnHidden {
            popupMostrado = false
        }

        popupStage.scene = Scene(content, 500.0, 500.0)
        popupStage.show()
    }

    private fun manejarRegistro() {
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
        val (ok, usuario) = gestorUsuarios.iniciarSesion(
            txtLoginUsuario.text,
            txtLoginPassword.text
        )

        if (ok && usuario != null) {
            val jugador = usuario.toJugador()
            lblEstado.text = "Bienvenido ${jugador.nombre}"

            val loader = FXMLLoader(javaClass.getResource("/principal.fxml"))
            val root = loader.load<Parent>()

            val principalController = loader.getController<PrincipalController>()
            principalController.jugador = jugador

            val stage = btnLogin.scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } else {
            lblEstado.text = "Usuario o contrasena incorrectos"
        }
    }
}