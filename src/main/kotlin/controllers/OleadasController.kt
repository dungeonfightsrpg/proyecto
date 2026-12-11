package controllers

import `class`.Caballero
import `class`.DuendeIgnifugo
import `class`.DuendeTonto
import `class`.EnemigosClass
import `class`.EspejoMaldito
import `class`.Esqueleto
import `class`.GestorCombate
import `class`.Minotauro
import `class`.PrincipeDiablo
import `class`.SlimeBasura
import `class`.TripleT
import `class`.Zombi
import `class`.jugadoresClass
import datos.GestorUsuarios
import datos.SesionJuego
import datos.toJugador
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.stage.Stage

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
    @FXML private lateinit var btnAtacarEspecial: Button
    @FXML private lateinit var btnPocion: Button
    @FXML private lateinit var btnSalir: Button

    private lateinit var jugador: jugadoresClass
    private lateinit var gestor: GestorCombate
    private val gestorUsuarios = GestorUsuarios()

    @FXML
    fun initialize() {
        val activo = SesionJuego.jugadorActual
        val personaje = if (activo != null) {
            gestorUsuarios.obtenerUsuario(activo.nombre)?.toJugador() ?: activo
        } else {
            Caballero("Caballero")
        }
        iniciarCombate(personaje)
    }

    fun iniciarCombate(personajeElegido: jugadoresClass) {
        val actualizado = gestorUsuarios.obtenerUsuario(personajeElegido.nombre)?.toJugador() ?: personajeElegido
        actualizado.vida = actualizado.vidaMaxima
        SesionJuego.jugadorActual = actualizado

        this.jugador = actualizado
        this.gestor = GestorCombate(actualizado)

        btnAtacar.isDisable = false
        btnAtacarEspecial.isDisable = false
        cargarImagenJugador()
        actualizarVista()
    }

    @FXML
    private fun onAtacar() {
        if (!::gestor.isInitialized) return

        lblMensaje.text = gestor.atacar()
        guardarProgresoCombate()
        actualizarVista()

        if (gestor.combateTerminado) {
            btnAtacar.isDisable = true
            btnAtacarEspecial.isDisable = true
            if (::btnPocion.isInitialized) btnPocion.isDisable = true
        }
    }

    @FXML
    private fun onAtacarespecial() {
        if (!::gestor.isInitialized) return

        lblMensaje.text = gestor.atacarEspecial()
        guardarProgresoCombate()
        actualizarVista()

        if (gestor.combateTerminado) {
            btnAtacar.isDisable = true
            btnAtacarEspecial.isDisable = true
            if (::btnPocion.isInitialized) btnPocion.isDisable = true
        }
    }

    @FXML
    private fun onUsarPocion() {
        if (!::gestor.isInitialized) return

        lblMensaje.text = gestor.usarPocion()
        guardarProgresoCombate()
        actualizarVista()
    }

    @FXML
    private fun onSalir() {
        try {
            if (::gestor.isInitialized) {
                gestor.salirPartida()
                guardarProgresoCombate()
            }

            val url = javaClass.getResource("/principal.fxml")
            if (url == null) {
                println("ERROR: No se ha encontrado /principal.fxml")
                return
            }

            val loader = FXMLLoader(url)
            val root = loader.load<Parent>()

            val controller = loader.getController<PrincipalController>()
            if (::jugador.isInitialized) {
                controller.jugador = jugador
            }

            val stage = btnSalir.scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR al salir de oleadas: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun guardarProgresoCombate() {
        if (::jugador.isInitialized) {
            SesionJuego.jugadorActual = jugador
            gestorUsuarios.actualizarStats(jugador)
        }
    }

    private fun actualizarVista() {
        lblOleada.text = "Oleada ${gestor.rondaActual}"
        lblStatsJugador.text = "Nv. ${jugador.nivel} | Daño: ${jugador.dano} | Oro: ${jugador.oro} | Pociones: ${jugador.pociones} | Ronda máx: ${jugador.rondaMaxima}"

        lblNombreJugador.text = "${jugador.nombre} (${jugador.rol})"
        lblVidaJugador.text = "Vida: ${jugador.vida}/${jugador.vidaMaxima}"

        if (::btnPocion.isInitialized) {
            btnPocion.text = "Usar Poción (${jugador.pociones})"
            btnPocion.isDisable = gestor.combateTerminado || jugador.pociones <= 0 || jugador.vida >= jugador.vidaMaxima
        }

        val enemigo = gestor.enemigoActual
        lblNombreEnemigo.text = enemigo.nombre
        lblVidaEnemigo.text = "Vida: ${enemigo.vida}"
        cargarImagenEnemigo(enemigo)
    }

    private fun cargarImagenJugador() {
        //Si el jugador en lugar de tener el personakje por defecto tiene a triple t se pondra a este en caso contrario por defecto al caballero
        val esTripleT = jugador is TripleT || jugador.rol.equals("Triple T", ignoreCase = true)
        val ruta = if (esTripleT) {
            "/assets/Caracters/tripleT.png"
        } else {
            "/assets/Caracters/Caballeroatras.png"
        }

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
            is EspejoMaldito -> "/assets/Caracters/espeja_maldito.png"
            is SlimeBasura -> "/assets/Caracters/slimebasura.png"
            else -> "/assets/Caracters/esqueleto.png"
        }
        val url = javaClass.getResource(ruta)
        if (url == null) {
            println("no hay ruta $ruta")
            return
        }
        imgEnemigo.image = Image(url.toExternalForm())
    }
}