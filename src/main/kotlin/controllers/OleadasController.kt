package controllers

import `class`.ArañaGigante
import `class`.AventureroExperimentadoMaldito
import `class`.AventureroNovato
import `class`.Caballero
import `class`.ChamanPeruano
import `class`.DuendeGuerrero
import `class`.DuendeIgnifugo
import `class`.DuendeTonto
import `class`.EnemigosClass
import `class`.EspejoMaldito
import `class`.HombreLobo
import `class`.Esqueleto
import `class`.GargolaMaldita
import `class`.GestorCombate
import `class`.HombreRata
import `class`.JOJOPearl
import `class`.Lamuerte
import `class`.Minotauro
import `class`.NigromanteEsqueletico
import `class`.PrincipeDiablo
import `class`.SlimeBasura
import `class`.TripleT
import `class`.RanaDios
import `class`.TomElChocolatero
import `class`.Vampiro
import `class`.Zombi
import `class`.duendeSaqueador
import `class`.jojoElMaldito
import `class`.jugadoresClass
import `class`.rubenMogger
import `class`.sharknado
import `class`.spikeLiso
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
    @FXML private lateinit var btnPocionVeneno: Button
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
            if (::btnPocionVeneno.isInitialized) btnPocionVeneno.isDisable = true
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
            if (::btnPocionVeneno.isInitialized) btnPocionVeneno.isDisable = true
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
    private fun onUsarPocionVeneno() {
        if (!::gestor.isInitialized || gestor.combateTerminado) return

        val enemigo = gestor.enemigoActual
        val danoVeneno = jugador.usarPocionVeneno(enemigo)
        if (danoVeneno <= 0) {
            lblMensaje.text = "No tienes ninguna pocion de veneno."
            actualizarVista()
            return
        }

        lblMensaje.text = if (enemigo.vida <= 0) {
            "Usas Pocion de Veneno (-$danoVeneno HP) y derrotas a ${enemigo.nombre}! Pulsa Atacar para continuar."
        } else {
            "Usas Pocion de Veneno! ${enemigo.nombre} pierde $danoVeneno HP (10% de su vida)."
        }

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
            //guardo el jugador actual y actualizo las estats nuevas del personaje al json y csv
            SesionJuego.jugadorActual = jugador
            gestorUsuarios.actualizarStats(jugador)
        }
    }

    private fun actualizarVista() {
        //actualizo a tiempo real las estats
        lblOleada.text = "Oleada ${gestor.rondaActual}"
        lblStatsJugador.text = "Nv. ${jugador.nivel} | Dano: ${jugador.dano} | Oro: ${jugador.oro} | Pociones: ${jugador.pociones} | Ronda max: ${jugador.rondaMaxima}"

        lblNombreJugador.text = "${jugador.nombre} (${jugador.rol})"
        lblVidaJugador.text = "Vida: ${jugador.vida}/${jugador.vidaMaxima}"

        if (::btnPocion.isInitialized) {
            btnPocion.text = "Usar Pocion (${jugador.pociones})"
            btnPocion.isDisable = gestor.combateTerminado || jugador.pociones <= 0 || jugador.vida >= jugador.vidaMaxima
        }
        if (::btnPocionVeneno.isInitialized) {
            btnPocionVeneno.text = if (jugador.pocionVeneno) "Veneno (1/1)" else "Veneno (0/1)"
            btnPocionVeneno.isDisable = gestor.combateTerminado || !jugador.pocionVeneno || gestor.enemigoActual.vida <= 0
        }
//creo la variable enemigo que es el enemigoactual que a tocado por sorteo
        val enemigo = gestor.enemigoActual
        lblNombreEnemigo.text = enemigo.nombre
        lblVidaEnemigo.text = "Vida: ${enemigo.vida}"
        cargarImagenEnemigo(enemigo)
    }

    private fun cargarImagenJugador() {
        //creo las variables para ver que personaje tiene seleccionado el jugador
        val esTripleT = jugador is TripleT || jugador.rol.equals("Triple T", ignoreCase = true)
        val esRanaDios = jugador is RanaDios || jugador.rol.equals("Rana dios", ignoreCase = true)
        val esJOJOPearl = jugador is JOJOPearl || jugador.rol.equals("JOJO Pearl", ignoreCase = true)
        //cargo la imagen segun cual personake tenga el jugador elegido
        val ruta = if (esTripleT) {
            "/assets/Caracters/tripleT.png"
        } else if (esRanaDios){
            "/assets/Caracters/RanaDios.png"
        }
        else if (esJOJOPearl){
            "/assets/Caracters/JOJOPearl.png"
        }
        else {
            "/assets/Caracters/Caballeroatras.png"
        }

        val url = javaClass.getResource(ruta) ?: return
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
            is Vampiro -> "/assets/Caracters/Vampiro.png"
            is ArañaGigante -> "/assets/Caracters/AranaGigante.png"
            is HombreLobo -> "/assets/Caracters/HombreLobo.png"
            is NigromanteEsqueletico -> "/assets/Caracters/NigromanteEsqueltico.png"
            is DuendeGuerrero -> "/assets/Caracters/DuendeGuerrero.png"
            is ChamanPeruano -> "/assets/Caracters/ChamanPeruano.png"
            is TomElChocolatero -> "/assets/Caracters/TomElChocolatero.png"
            is rubenMogger -> "/assets/Caracters/RubenMogger.png"
            is spikeLiso -> "/assets/Caracters/spikeLiso.png"
            is HombreRata -> "/assets/Caracters/HombreRata.png"
            is GargolaMaldita -> "/assets/Caracters/gargolaMaldita.png"
            is AventureroNovato -> "/assets/Caracters/jovenAventurero.png"
            is AventureroExperimentadoMaldito -> "/assets/Caracters/AventureroExperimentadoMaldito.png"
            is jojoElMaldito -> "/assets/Caracters/JOJOElMaldito.png"
            is Lamuerte -> "/assets/Caracters/lamuerte.png"
            is duendeSaqueador -> "/assets/Caracters/duendeSaqueador.png"
            is sharknado -> "/assets/Caracters/sharknado.png"
            else -> "/assets/Caracters/sharkNado.png"
        }
        val url = javaClass.getResource(ruta) ?: javaClass.getResource("/assets/Caracters/esqueleto.png")
        if (url == null) {
            println("no hay ruta $ruta")
            return
        }
        imgEnemigo.image = Image(url.toExternalForm())}
}