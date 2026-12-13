package controllers

import `class`.Caballero
import `class`.EnemigosClass
import `class`.GestorCombateJefe
import `class`.JOJOPearl
import `class`.RanaDios
import `class`.TripleT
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
    @FXML private lateinit var btnPocionVeneno: Button
    @FXML private lateinit var btnSalir: Button

    private lateinit var jugador: jugadoresClass
    private lateinit var gestor: GestorCombateJefe
    private val gestorUsuarios = GestorUsuarios()
    private var nivelJefeActual: Int = 5

    @FXML
    fun initialize() {
        //mira que en el titulo este el nombre del nivel y si falla te manda ante la dudad al de nivel 5
        val titulo = if (::lblTituloJefe.isInitialized) lblTituloJefe.text else ""
        val nivelDetectado = when {
            titulo.contains("50") -> 50
            titulo.contains("25") -> 25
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

        // Asigno stats y frase a los jefes
        val (enemigoJefe, rutaSpriteJefe, nivelesRecompensa) = when (nivelJefe) {
            5 -> Triple(
                crearEnemigoJefe(
                    //redeclaro las variables con los valores de cada jefe
                    nombreJefe = "Rey del bosque",
                    vida = 90,
                    dano = (10..12).random(),
                    oro = 50,
                    frase = "Fuera de mi bosque!!"
                ),
                "/assets/Caracters/ReyDelBosque.png",
                1
            )
            10 -> Triple(
                crearEnemigoJefe(
                    nombreJefe = "Rey del castillo",
                    vida = 120,
                    dano = (14..18).random(),
                    oro = 100,
                    frase = "Te ejecutare"
                ),
                "/assets/Caracters/ReyDelCastillo.png",
                (1..2).random()
            )
            20, 25 -> Triple(
                crearEnemigoJefe(
                    nombreJefe = "Rey del volcan",
                    vida = 210,
                    dano = (29..39).random(),
                    oro = 175,
                    frase = "Te voy a quemar"
                ),
                "/assets/Caracters/ReyDelVolcan.png",
                (2..3).random()
            )
            50 -> Triple(
                crearEnemigoJefe(
                    nombreJefe = "Rey de la isla MR. J",
                    vida = 525,
                    dano = (61..66).random(),
                    oro = 350,
                    frase = "No te va a gustar lo que va a pasar, nadie sale de mi isla"
                ),
                "/assets/Caracters/ReyDeLaIslaMRJ.png",
                (4..5).random()
            )
            else -> Triple(
                crearEnemigoJefe(
                    nombreJefe = "Rey del bosque",
                    vida = 60,
                    dano = (10..12).random(),
                    oro = 50,
                    frase = "Fuera de mi bosque!!"
                ),
                "/assets/Caracters/ReyDelBosque.png",
                2
            )
        }

        this.gestor = GestorCombateJefe(personaje, enemigoJefe, enemigoJefe.frase, nivelesRecompensa)
        lblTituloJefe.text = "COMBATE DE JEFE - NIVEL $nivelJefe"
        lblMensaje.text = "${enemigoJefe.nombre} te ha dicho: \"${enemigoJefe.frase}\""

        btnAtacar.isDisable = false
        btnAtacarEspecial.isDisable = false

        cargarImagenJugador()
        cargarImagenEnemigo(rutaSpriteJefe)
        actualizarVista()
    }

    // Creo los jefes con stats y frase personalizados
    private fun crearEnemigoJefe(
        nombreJefe: String,
        vida: Int,
        dano: Int,
        oro: Int,
        frase: String
    ): EnemigosClass {
        return object : EnemigosClass(
            nombre = nombreJefe,
            vida = vida,
            dano = dano,
            recompensaOro = oro,
            frase = frase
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
        //guardo progreso en json y csv despuies de la accion para restar las botellas usadas y actualizo la vista para que veas cuantass te quedan llamando a la funcioon
        guardarProgreso()
        actualizarVista()
    }

    @FXML
    private fun onUsarPocionVeneno() {
        if (!::gestor.isInitialized || gestor.combateTerminado) return
        val jefe = gestor.jefe
        val danoVeneno = jugador.usarPocionVeneno(jefe)
        if (danoVeneno <= 0) {
            lblMensaje.text = "No tienes ninguna pocion de veneno."
            actualizarVista()
            return
        }

        lblMensaje.text = if (jefe.vida <= 0) {
            "Usas Pocion de Veneno (-$danoVeneno HP) contra ${jefe.nombre}! Rematalo con un ataque."
        } else {
            "Usas Pocion de Veneno! ${jefe.nombre} pierde $danoVeneno HP (10% de su vida)."
        }

        guardarProgreso()
        actualizarVista()
    }

    // En caso de que el combate haya terminado desactivo los botones
    private fun comprobarFinCombate() {
        if (gestor.combateTerminado) {
            btnAtacar.isDisable = true
            btnAtacarEspecial.isDisable = true
            btnPocion.isDisable = true
            if (::btnPocionVeneno.isInitialized) btnPocionVeneno.isDisable = true
        }
    }

    // Boton para salir al principal (mismo sistema que en oleadas)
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
        lblStatsJugador.text = "Nv. ${jugador.nivel} | Dano: ${jugador.dano} | Oro: ${jugador.oro} | Pociones: ${jugador.pociones}"
        lblNombreJugador.text = "${jugador.nombre} (${jugador.rol})"
        lblVidaJugador.text = "Vida: ${jugador.vida}/${jugador.vidaMaxima}"

        btnPocion.text = "Usar Pocion (${jugador.pociones})"
        btnPocion.isDisable = gestor.combateTerminado || jugador.pociones <= 0 || jugador.vida >= jugador.vidaMaxima

        if (::btnPocionVeneno.isInitialized) {
            btnPocionVeneno.text = if (jugador.pocionVeneno) "Veneno (1/1)" else "Veneno (0/1)"
            btnPocionVeneno.isDisable = gestor.combateTerminado || !jugador.pocionVeneno || gestor.jefe.vida <= 0
        }

        val jefe = gestor.jefe
        lblNombreEnemigo.text = jefe.nombre
        lblVidaEnemigo.text = "Vida: ${jefe.vida}"
    }

    private fun cargarImagenJugador() {
        val esTripleT = jugador is TripleT || jugador.rol.equals("Triple T", ignoreCase = true)
        val esRanaDios = jugador is RanaDios || jugador.rol.equals("Rana dios", ignoreCase = true)
        val esJOJOPearl = jugador is JOJOPearl || jugador.rol.equals("JOJO Pearl", ignoreCase = true)
        val ruta = when {
            esTripleT -> "/assets/Caracters/tripleT.png"
            esRanaDios -> "/assets/Caracters/RanaDios.png"
            esJOJOPearl -> "/assets/Caracters/JOJOPearl.png"
            else -> "/assets/Caracters/Caballeroatras.png"
        }

        val url = javaClass.getResource(ruta) ?: return
        imgJugador.image = Image(url.toExternalForm())
    }

    private fun cargarImagenEnemigo(ruta: String) {
        val url = javaClass.getResource(ruta) ?: return
        imgEnemigo.image = Image(url.toExternalForm())
    }
}