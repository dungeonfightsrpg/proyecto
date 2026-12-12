package controllers

import `class`.Caballero
import `class`.EnemigosClass
import `class`.GestorCombateJefe
import `class`.Minotauro
import `class`.PrincipeDiablo
import `class`.TripleT
import `class`.RanaDios
import `class`.Zombi
import `class`.jugadoresClass
import datos.GestorUsuarios
import datos.SesionJuego
import datos.toJugador
import javafx.fxml.FXML
import javafx.event.ActionEvent
import javafx.scene.Node
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.stage.Stage

class CombateJefeController {

    @FXML private lateinit var lblTituloJefe: Label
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
    private lateinit var gestor: GestorCombateJefe
    private val gestorUsuarios = GestorUsuarios()
    private var nivelJefeActual: Int = 5


    @FXML
    fun initialize() {
        val titulo = if (::lblTituloJefe.isInitialized) lblTituloJefe.text else ""
        val nivelDetectado = when {
            titulo.contains("20") -> 20
            titulo.contains("10") -> 10
            else -> 5
        }
        configurarJefe(nivelDetectado)
    }

    fun configurarJefe(nivelJefe: Int) {
        this.nivelJefeActual = nivelJefe

        val activo = SesionJuego.jugadorActual
        val personaje = if (activo != null) {
            gestorUsuarios.obtenerUsuario(activo.nombre)?.toJugador() ?: activo
        } else {
            Caballero("Caballero")
        }
        personaje.vida = personaje.vidaMaxima
        SesionJuego.jugadorActual = personaje
        this.jugador = personaje
//le asigno las estats a los jefes
        val (enemigoJefe, rutaSpriteJefe, nivelesRecompensa) = when (nivelJefe) {
            5 -> Triple(
                crearEnemigoJefe("Rey del bosque", vida = 60, dano = (10..12).random(), oro = 50),
                "/assets/Caracters/ReyDelBosque.png",
                2
            )
            10 -> Triple(
                crearEnemigoJefe("Rey del castillo", vida = 100, (12..18).random(), oro = 100),
                "/assets/Caracters/ReyDelCastillo.png",
                3
            )
            else -> Triple(
                crearEnemigoJefe("Rey del volcan", vida = 150, dano = (25..35).random(), oro = 175),
                "/assets/Caracters/ReyDelVolcan.png",
                5
            )
        }

        this.gestor = GestorCombateJefe(personaje, enemigoJefe, nivelesRecompensa)

        lblTituloJefe.text = "COMBATE DE JEFE - NIVEL $nivelJefe"
        lblMensaje.text = "¡${enemigoJefe.nombre} te desafía! (${enemigoJefe.frase})"

        btnAtacar.isDisable = false
        btnAtacarEspecial.isDisable = false

        cargarImagenJugador()
        cargarImagenEnemigo(rutaSpriteJefe)
        actualizarVista()
    }
//En lugar de crear los enemigos jefes como los otros los creo de una manera unica para poder tunear mejor la vida y daño
    private fun crearEnemigoJefe(nombreJefe: String, vida: Int, dano: Int, oro: Int): EnemigosClass {
        return object : EnemigosClass(
            nombre = nombreJefe,
            vida = vida,
            dano = dano,
            recompensaOro = oro,
            frase = "Nadie sale vivo de mi arena"
        ) {}
    }

    @FXML
    private fun onAtacar() {
        if (!::gestor.isInitialized) return
        lblMensaje.text = gestor.atacar()
        guardarProgreso()
        actualizarVista()
        comprobarFinCombate()
    }

    @FXML
    private fun onAtacarespecial() {
        if (!::gestor.isInitialized) return
        lblMensaje.text = gestor.atacarEspecial()
        guardarProgreso()
        actualizarVista()
        comprobarFinCombate()
    }

    @FXML
    private fun onUsarPocion() {
        if (!::gestor.isInitialized) return
        lblMensaje.text = gestor.usarPocion()
        guardarProgreso()
        actualizarVista()
    }
//en caso de que el combate haya temrinado desactivo los botones
    private fun comprobarFinCombate() {
        if (gestor.combateTerminado) {
            btnAtacar.isDisable = true
            btnAtacarEspecial.isDisable = true
            btnPocion.isDisable = true
        }
    }
//boton para salir al principal mismo sistema que usamos en oleadas
    @FXML
    private fun onSalir(event: ActionEvent) {
        try {
            if (::gestor.isInitialized) {
                gestor.salirPartida()
                guardarProgreso()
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

            val stage = (event.source as Node).scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR al salir del jefe: ${e.message}")
            e.printStackTrace()
        }


    }
    private fun guardarProgreso() {
        if (::jugador.isInitialized) {
            SesionJuego.jugadorActual = jugador
            gestorUsuarios.actualizarStats(jugador)
        }
    }

    private fun actualizarVista() {
        lblStatsJugador.text = "Nv. ${jugador.nivel} | Daño: ${jugador.dano} | Oro: ${jugador.oro} | Pociones: ${jugador.pociones}"
        lblNombreJugador.text = "${jugador.nombre} (${jugador.rol})"
        lblVidaJugador.text = "Vida: ${jugador.vida}/${jugador.vidaMaxima}"

        btnPocion.text = "Usar Pocion (${jugador.pociones})"
        btnPocion.isDisable = gestor.combateTerminado || jugador.pociones <= 0 || jugador.vida >= jugador.vidaMaxima

        val jefe = gestor.jefe
        lblNombreEnemigo.text = jefe.nombre
        lblVidaEnemigo.text = "Vida: ${jefe.vida}"
    }

    private fun cargarImagenJugador() {
        val esTripleT = jugador is TripleT || jugador.rol.equals("Triple T", ignoreCase = true)
        val esRanaDios = jugador is RanaDios || jugador.rol.equals("Rana dios", ignoreCase = true)
        val ruta = if (esTripleT) {
            "/assets/Caracters/tripleT.png"
        } else if (esRanaDios){
            "/assets/Caracters/RanaDios.png"
        }
        else {
            "/assets/Caracters/Caballeroatras.png"
        }

        val url = javaClass.getResource(ruta) ?: return
        imgJugador.image = Image(url.toExternalForm())
    }

    private fun cargarImagenEnemigo(ruta: String) {
        val url = javaClass.getResource(ruta) ?: return
        imgEnemigo.image = Image(url.toExternalForm())
    }
}