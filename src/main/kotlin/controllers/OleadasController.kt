package controllers

import `class`.Caballero
import `class`.DuendeIgnifugo
import `class`.DuendeTonto
import `class`.EnemigosClass
import `class`.EspejoMaldito
import `class`.Esqueleto
import `class`.GestorCombate
import `class`.Minotauro
import datos.GestorUsuarios
import `class`.PrincipeDiablo
import `class`.SlimeBasura
import `class`.Zombi
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.stage.Stage
import `class`.jugadoresClass

class OleadasController {

    @FXML private lateinit var lblOleada: Label
    @FXML private lateinit var lblStatsJugador: Label

    @FXML private lateinit var imgJugador: ImageView
    @FXML private lateinit var lblNombreJugador: Label
    @FXML private lateinit var lblVidaJugador: Label

    @FXML private lateinit var imgEnemigo: ImageView
    @FXML private lateinit var lblNombreEnemigo: Label
    @FXML private lateinit var lblVidaEnemigo: Label

    @FXML private lateinit var lblMensaje: Label
    @FXML private lateinit var btnAtacar: Button
    @FXML private lateinit var btnAtacarespecial: Button

    @FXML private lateinit var btnSalir: Button

    private lateinit var jugador: jugadoresClass
    private lateinit var gestor: GestorCombate
    private val gestorUsuarios = GestorUsuarios()

    // Se ejecuta solo al cargar Oleadas.fxml como pantalla inicial
    @FXML
    fun initialize() {
        iniciarCombate(Caballero("Caballero"))
    }

    // Sirve tanto para arrancar solo como si otro dia le pasas un personaje ya creado
    fun iniciarCombate(personajeElegido: jugadoresClass) {
        this.jugador = personajeElegido
        this.gestor = GestorCombate(personajeElegido)
        btnAtacar.isDisable = false
        cargarImagenJugador()
        actualizarVista()
    }

    @FXML
    private fun onAtacar() {
        if (!::gestor.isInitialized) return

        lblMensaje.text = gestor.atacar()
        actualizarVista()

        if (gestor.combateTerminado) {
            btnAtacar.isDisable = true
            gestorUsuarios.actualizarStats(jugador)
        }
    }
    @FXML
    private fun onAtacarespecial() {
        if (!::gestor.isInitialized) return

        lblMensaje.text = gestor.atacarEspecial()
        actualizarVista()

        if (gestor.combateTerminado) {
            btnAtacarespecial.isDisable = true
            gestorUsuarios.actualizarStats(jugador)
        }
    }

    @FXML
    private fun onSalir() {
        if (::gestor.isInitialized) {
            gestor.salirPartida()
            gestorUsuarios.actualizarStats(jugador)
        }
        val loader = FXMLLoader(javaClass.getResource("/principal.fxml"))
        val root = loader.load<Parent>()

        val principalController = loader.getController<PrincipalController>()
        if (::jugador.isInitialized) {
            principalController.jugador = jugador
        }

        val stage = btnSalir.scene.window as Stage
        stage.scene = Scene(root, 1920.0, 1080.0)
        root.requestLayout()
        stage.show()
    }

    private fun actualizarVista() {
        lblOleada.text = "Oleada ${gestor.rondaActual}"
        lblStatsJugador.text = "Nv. ${jugador.nivel} | Dano: ${jugador.dano} | Oro: ${jugador.oro}| Ronda maxima: ${jugador.rondaMaxima}"

        lblNombreJugador.text = "${jugador.nombre} (${jugador.rol})"
        lblVidaJugador.text = "Vida: ${jugador.vida}/${jugador.vidaMaxima}"

        val enemigo = gestor.enemigoActual
        lblNombreEnemigo.text = enemigo.nombre
        lblVidaEnemigo.text = "Vida: ${enemigo.vida}"
        cargarImagenEnemigo(enemigo)
    }

    private fun cargarImagenJugador() {
        val ruta = "/assets/Caracters/Caballeroatras.png"
        val url = javaClass.getResource(ruta)
        if (url == null) {
            println("error en la ruta $ruta")
            return
        }
        imgJugador.image = Image(url.toExternalForm())
    }

    private fun cargarImagenEnemigo(enemigo: EnemigosClass) {
        val ruta = when (enemigo) {
            is Esqueleto -> "/assets/Caracters/esqueleto.png"
            is Zombi -> "/assets/Caracters/zombi.png"
            is DuendeIgnifugo -> "/assets/Caracters/duende_ignifugo.png"
            is DuendeTonto -> "/assets/Caracters/duende_tonto.png"
            is PrincipeDiablo -> "/assets/Caracters/principediablo.png"
            is Minotauro -> "/assets/Caracters/minotauro.png"
            is EspejoMaldito -> "/assets/Caracters/spejo_maldito.png"
            is SlimeBasura -> "/assets/Caracters/slimebasura.png"
            else -> "/assets/Caracters/esqueleto.png"
        }
        val url = javaClass.getResource(ruta)
        if (url == null) {
            println("no hay ruta$ruta")
            return
        }
        imgEnemigo.image = Image(url.toExternalForm())
    }
}