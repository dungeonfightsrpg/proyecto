package controllers

import Caballero
import Class.Esqueleto
import Class.GestorCombate
import javafx.fxml.FXML
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.stage.Stage
import jugadoresClass
import Class.GestorUsuarios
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
    @FXML private lateinit var btnSalir: Button

    private lateinit var jugador: jugadoresClass
    private lateinit var gestor: GestorCombate

    // Se ejecuta solo al cargar Oleadas.fxml como pantalla inicial
    @FXML
    fun initialize() {
        iniciarCombate(Caballero("Caballero"))
    }
    private val gestorUsuarios = GestorUsuarios()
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
        //en caso de que no pase nada devuelvo
        if (!::gestor.isInitialized) return

        //mensaje de ataque y actualizo
        lblMensaje.text = gestor.atacar()
        actualizarVista()

        //miro si el jugador sigue vivio
        if (gestor.combateTerminado) {
            btnAtacar.isDisable = true
            gestorUsuarios.actualizarStats(jugador)
        }
    }

    @FXML
    private fun onSalir() {
        if (::gestor.isInitialized) {
            //actualizo las estats
            gestor.salirPartida()
            //guarda todo el progreso de la sesion en usuarios.json y usuarios.csv
            gestorUsuarios.actualizarStats(jugador)
        }
        //cierra la ventana del juego
        val stage = btnSalir.scene.window as Stage
        stage.close()
    }
    private fun actualizarVista() {
        lblOleada.text = "Oleada ${gestor.rondaActual}"
        lblStatsJugador.text = "Nv. ${jugador.nivel} | Dano: ${jugador.dano} | Oro: ${jugador.oro}"

        lblNombreJugador.text = "${jugador.nombre} (${jugador.rol})"
        lblVidaJugador.text = "Vida: ${jugador.vida}/${jugador.vidaMaxima}"

        val enemigo = gestor.enemigoActual
        lblNombreEnemigo.text = enemigo.nombre
        lblVidaEnemigo.text = "Vida: ${enemigo.vida}"
        cargarImagenEnemigo(enemigo is Esqueleto)
    }

    private fun cargarImagenJugador() {
        val ruta = "/assets/Caracters/Caballeroatras.png"
        val url = javaClass.getResource(ruta)
        if (url == null) {
            println("ERROR: No se encontro la imagen en $ruta")
            return
        }
        imgJugador.image = Image(url.toExternalForm())
    }

    private fun cargarImagenEnemigo(esEsqueleto: Boolean) {
        val ruta = if (esEsqueleto) "/assets/images/esqueleto.png" else "/assets/images/zombi.png"
        val url = javaClass.getResource(ruta)
        if (url == null) {
            println("ERROR: No se encontro la imagen en $ruta")
            return
        }
        imgEnemigo.image = Image(url.toExternalForm())
    }
}