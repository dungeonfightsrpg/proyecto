package controllers

import `class`.Caballero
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
import javafx.stage.Stage

class tiendaController {

    var jugador: jugadoresClass? = null
    private val gestorUsuarios = GestorUsuarios()

    @FXML private lateinit var lblOro: Label
    @FXML private lateinit var lblPociones: Label
    @FXML private lateinit var lblPocionVeneno: Label
    @FXML private lateinit var lblStats: Label
    @FXML private lateinit var lblEstado: Label
    @FXML private lateinit var btnTripleT: Button
    @FXML private lateinit var btnJOJOPearl: Button
    @FXML private lateinit var btnRanaDios: Button
    @FXML private lateinit var btnPocionVeneno: Button
    private var oroJOJO = 500
    private var oroLocal = 150
    private var oroRana = 750
    private var pocionesLocal = 0
    private var tieneVenenoLocal = false
    private var desbloqueadoTripleT = false
    private var desbloqueadoJOJO = false
    private var desbloqueadoRana = false

    @FXML
    fun initialize() {
        val logueado = SesionJuego.jugadorActual
        if (logueado != null) {
            setDatosJugador(logueado)
        } else {
            actualizarHUD()
        }
    }

    fun setDatosJugador(jugadorActual: jugadoresClass?) {
        if (jugadorActual != null) {
            SesionJuego.jugadorActual = jugadorActual
        }
        val activo = jugadorActual ?: SesionJuego.jugadorActual
        this.jugador = activo

        if (activo != null) {
            val guardado = gestorUsuarios.obtenerUsuario(activo.nombre)
            if (guardado != null) {
                val reconstruido = guardado.toJugador()
                this.jugador = reconstruido
                SesionJuego.jugadorActual = reconstruido
                desbloqueadoTripleT = guardado.tripleTDesbloqueado || (reconstruido is TripleT)
                desbloqueadoJOJO = guardado.JOJOPearlDesbloqueado || (reconstruido is JOJOPearl)
                desbloqueadoRana = guardado.RanaDiosDesbloqueado || (reconstruido is RanaDios)
            } else {
                desbloqueadoTripleT = activo is TripleT
                desbloqueadoJOJO = activo is JOJOPearl
                desbloqueadoRana = activo is RanaDios
            }
        }
        actualizarHUD()
    }

    private fun guardarPartidaActual() {
        jugador?.let { j ->
            SesionJuego.jugadorActual = j
            gestorUsuarios.actualizarStats(j, desbloqueadoTripleT, desbloqueadoRana, desbloqueadoJOJO)
        }
    }

    @FXML
    fun comprarMejoraDano() {
        //coste a descontar al oro
        val coste = 50
        if (!descontarOro(coste)) {
            mostrarEstado("No tienes suficiente oro! Necesitas $coste de oro para mejorar el dano.")
            return
        }

        jugador?.let { j ->
            j.dano += 1
            guardarPartidaActual()
            mostrarEstado("Dano aumentado a ${j.dano}! (-$coste oro)")
        } ?: mostrarEstado("Dano mejorado en modo prueba! (-$coste oro)")

        actualizarHUD()
    }

    @FXML
    fun comprarMejoraVida() {
        //coste a descontar al oro
        val coste = 50
        //en caso de no llegar al oro suficiente 50) te manda mensaje de error
        if (!descontarOro(coste)) {
            mostrarEstado("No tienes suficiente oro! Necesitas $coste de oro para mejorar la vida.")
            return
        }

        jugador?.let { j ->
            j.vidaMaxima += 1
            j.vida += 1
            guardarPartidaActual()
            mostrarEstado("Vida maxima aumentada a ${j.vidaMaxima} (-$coste oro)")
        } ?: mostrarEstado("Vida mejorada (-$coste oro)")

        actualizarHUD()
    }

    @FXML
    fun comprarPocion() {
        //coste de la pocion
        val coste = 30
        if (!descontarOro(coste)) {
            mostrarEstado("No ttienes oro necesitas $coste de oro para comprar una pocion.")
            return
        }

        jugador?.let { j ->
            j.pociones += 1
            guardarPartidaActual()
            mostrarEstado("Pocion comprada cura de 10 de HP. Tienes ${j.pociones}.")
        } ?: run {
            pocionesLocal += 1
            mostrarEstado("Pocion comprada cura 10 de hp Tienes $pocionesLocal.")
        }

        actualizarHUD()
    }

    @FXML
    fun comprarPocionVeneno() {
        //coste de la pocion de veneno (maximo 1)
        val coste = 120
        val yaTiene = jugador?.pocionVeneno ?: tieneVenenoLocal

        if (yaTiene) {
            mostrarEstado("Ya tienes 1 Pocion de Veneno maximo 1")
            actualizarHUD()
            return
        }

        if (!descontarOro(coste)) {
            mostrarEstado("No tienes oro necesitas $coste de oro para comprar la pocion de veneno.")
            return
        }

        jugador?.let { j ->
            j.pocionVeneno = true
            guardarPartidaActual()
            mostrarEstado("Pocion de veneno comprada quita 15% de vida al enemigo.")
        } ?: run {
            tieneVenenoLocal = true
            mostrarEstado("Pocion de veneno comprada quita 15% de vida al enemigo.")
        }

        actualizarHUD()
    }

    @FXML
    fun seleccionarPersonajeBase(event: ActionEvent) {
        val actual = jugador
        if (actual == null) {
            mostrarEstado("Caballero seleccionado (sin jugador cargado).")
            return
        }
        if (actual is Caballero) {
            mostrarEstado("Ya llevas equipado al Caballero.")
            return
        }

        val nuevo = Caballero(actual.nombre).apply {
            copiarProgresoDesde(actual)
        }
        jugador = nuevo
        SesionJuego.jugadorActual = nuevo
        guardarPartidaActual()
        mostrarEstado("Personaje cambiado a Caballero.")
        actualizarHUD()
    }

    @FXML
    fun comprarPersonajeExtra(event: ActionEvent) {
        val coste = 150
        val actual = jugador

        if (actual == null) {
            if (!desbloqueadoTripleT) {
                if (oroLocal < coste) {
                    mostrarEstado(" Necesitas $coste de oro para desbloquear a Triple T.")
                    return
                }
                oroLocal -= coste
                desbloqueadoTripleT = true
            }
            mostrarEstado("Triple T equipado")
            actualizarHUD()
            return
        }

        if (!desbloqueadoTripleT) {
            if (!actual.gastarOro(coste)) {
                mostrarEstado(" Necesitas $coste de oro para desbloquear a Triple T.")
                return
            }
            desbloqueadoTripleT = true
            guardarPartidaActual()
        }

        if (actual is TripleT) {
            mostrarEstado("Ya llevas equipado a Triple T.")
            actualizarHUD()
            return
        }

        val nuevo = TripleT(actual.nombre).apply {
            copiarProgresoDesde(actual)
        }
        jugador = nuevo
        SesionJuego.jugadorActual = nuevo
        guardarPartidaActual()
        mostrarEstado("Triple T equipado ")
        actualizarHUD()
    }

    @FXML
    fun comprarJOJOPearl(event: ActionEvent) {
        val coste = 500
        val actual = jugador

        if (actual == null) {
            if (!desbloqueadoJOJO) {
                if (oroJOJO < coste) {
                    mostrarEstado("Necesitas $coste de oro para desbloquear a JOJO Pearl.")
                    return
                }
                oroJOJO -= coste
                desbloqueadoJOJO = true
            }
            mostrarEstado("JOJO Pearl equipado")
            actualizarHUD()
            return
        }

        if (!desbloqueadoJOJO) {
            if (!actual.gastarOro(coste)) {
                mostrarEstado("Necesitas $coste de oro para desbloquear a JOJO Pearl.")
                return
            }
            desbloqueadoJOJO = true
            guardarPartidaActual()
        }

        if (actual is JOJOPearl) {
            mostrarEstado("Ya llevas equipado a JOJO Pearl.")
            actualizarHUD()
            return
        }

        val nuevo = JOJOPearl(actual.nombre).apply {
            copiarProgresoDesde(actual)
        }
        jugador = nuevo
        SesionJuego.jugadorActual = nuevo
        guardarPartidaActual()
        mostrarEstado("JOJO Pearl equipado")
        actualizarHUD()
    }

    @FXML
    fun comprarRanaDios(event: ActionEvent) {
        val coste = 750
        val actual = jugador

        if (actual == null) {
            if (!desbloqueadoRana) {
                if (oroRana < coste) {
                    mostrarEstado("Necesitas $coste de oro para desbloquear a Rana Dios.")
                    return
                }
                oroRana -= coste
                desbloqueadoRana = true
            }
            mostrarEstado("Rana Dios equipado")
            actualizarHUD()
            return
        }

        if (!desbloqueadoRana) {
            if (!actual.gastarOro(coste)) {
                mostrarEstado("Necesitas $coste de oro para desbloquear a Rana Dios.")
                return
            }
            desbloqueadoRana = true
            guardarPartidaActual()
        }

        if (actual is RanaDios) {
            mostrarEstado("Ya llevas equipado a Rana Dios.")
            actualizarHUD()
            return
        }

        val nuevo = RanaDios(actual.nombre).apply {
            copiarProgresoDesde(actual)
        }
        jugador = nuevo
        SesionJuego.jugadorActual = nuevo
        guardarPartidaActual()
        mostrarEstado("Rana Dios equipado")
        actualizarHUD()
    }

    @FXML
    fun volverAlMenu(event: ActionEvent) {
        guardarPartidaActual()
        try {
            val url = javaClass.getResource("/principal.fxml")
            if (url == null) {
                println("ERROR: No se ha encontrado /principal.fxml")
                return
            }

            val loader = FXMLLoader(url)
            val root = loader.load<Parent>()

            val controller = loader.getController<PrincipalController>()
            controller.jugador = jugador

            val stage = (event.source as Node).scene.window as Stage
            stage.scene = Scene(root, 1920.0, 1080.0)
            root.requestLayout()
            stage.show()
        } catch (e: Exception) {
            println("ERROR al volver al menu: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun descontarOro(coste: Int): Boolean {
        val j = jugador
        return if (j != null) {
            j.gastarOro(coste)
        } else {
            if (oroLocal >= coste) {
                oroLocal -= coste
                true
            } else {
                false
            }
        }
    }

    private fun jugadoresClass.copiarProgresoDesde(origen: jugadoresClass) {
        oro = origen.oro
        nivel = origen.nivel
        rondaMaxima = origen.rondaMaxima
        pociones = origen.pociones
        pocionVeneno = origen.pocionVeneno

        val baseTemp = when (origen) {
            is TripleT -> TripleT(origen.nombre)
            is JOJOPearl -> JOJOPearl(origen.nombre)
            is RanaDios -> RanaDios(origen.nombre)
            else -> Caballero(origen.nombre)
        }

        val bonusVida = (origen.vidaMaxima - baseTemp.vidaMaxima).coerceAtLeast(0)
        val bonusDano = (origen.dano - baseTemp.dano).coerceAtLeast(0)

        vidaMaxima += bonusVida
        vida = vidaMaxima
        dano += bonusDano
    }

    //funcion que se encarga de actualizar los valores de la tienda como el oro o la cantidad de pociones
    private fun actualizarHUD() {
        val j = jugador
        val oroActual = j?.oro ?: oroLocal
        val pocionesActuales = j?.pociones ?: pocionesLocal
        val tieneVenenoActual = j?.pocionVeneno ?: tieneVenenoLocal

        if (::lblOro.isInitialized) {
            lblOro.text = "Oro: $oroActual"
        }
        if (::lblPociones.isInitialized) {
            lblPociones.text = "Pociones cura 10 HP: $pocionesActuales"
        }
        if (::lblPocionVeneno.isInitialized) {
            lblPocionVeneno.text = if (tieneVenenoActual) " 1/1" else " 0/1"
        }
        if (::btnPocionVeneno.isInitialized) {
            btnPocionVeneno.isDisable = tieneVenenoActual
            btnPocionVeneno.text = if (tieneVenenoActual) "Comprada solo puedes tener 1)" else "Comprar Veneno (120 Oro)"
        }
        if (::lblStats.isInitialized && j != null) {
            lblStats.text = "${j.rol} | Vida: ${j.vida}/${j.vidaMaxima} | Dano: ${j.dano}"
        }
        if (::btnTripleT.isInitialized) {
            btnTripleT.text = when {
                j is TripleT -> "Equipado"
                desbloqueadoTripleT -> "Equipar (Desbloqueado)"
                //si no tienes desbloqueado te indica el precio
                else -> "Comprar (150 Oro)"
            }
        }
        if (::btnJOJOPearl.isInitialized) {
            btnJOJOPearl.text = when {
                j is JOJOPearl -> "Equipado"
                desbloqueadoJOJO -> "Equipar (Desbloqueado)"
                //si no tienes desbloqueado te indica el precio
                else -> "Comprar (500 Oro)"
            }
        }
        if (::btnRanaDios.isInitialized) {
            btnRanaDios.text = when {
                j is RanaDios -> "Equipado"
                desbloqueadoRana -> "Equipar (Desbloqueado)"
                //si no tienes desbloqueado te indica el precio
                else -> "Comprar (750 Oro)"
            }
        }
    }

    private fun mostrarEstado(mensaje: String) {
        if (::lblEstado.isInitialized) {
            lblEstado.text = mensaje
        }
        println(mensaje)
    }
}