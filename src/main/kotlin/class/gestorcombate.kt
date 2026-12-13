package `class`

import `class`.jugadoresClass
import kotlin.math.roundToInt

// Lleva las rondas y el turno de pegar
class GestorCombate(
    private val jugador: jugadoresClass
) {

    var rondaActual: Int = 1
        private set

    var enemigoActual: EnemigosClass = crearEnemigoAleatorio(rondaActual)
        private set

    var combateTerminado: Boolean = false
        private set

    init {
        jugador.registrarRonda(rondaActual)
    }

    // Dado de ataque: 1 = Critico (x1.2), 2 = Normal, 3 = Fallo
    private fun tirarDadoAtaque(danoBase: Int): Pair<Int, String> {
        return when ((1..3).random()) {
            1 -> {
                val danoCritico = (danoBase * 1.2).roundToInt().coerceAtLeast(1)
                Pair(danoCritico, "Critico (x1.2)")
            }
            2 -> Pair(danoBase, "Normal")
            else -> Pair(0, "Fallo")
        }
    }

    // Accion de atacar: tu pegas y luego se mira que pasa
    fun atacar(): String {
        if (combateTerminado) return "La partida ya acabo en la ronda $rondaActual."

        val log = StringBuilder()
        val random = (1..4).random()

        when (random) {
            // Elige un numero random de la variable random y escoge si aciertas y con cuanta fuerza le das o si fallas
            1 -> {
                val danoCritico = (jugador.dano * 1.4).toInt().coerceAtLeast(1)
                enemigoActual.recibirDano(danoCritico)
                log.append("${jugador.nombre} Has echo un ataque critico pega $danoCritico de dano. ")
            }
            2 -> {
                val danoNormal = jugador.dano.coerceAtLeast(0)
                enemigoActual.recibirDano(danoNormal)
                log.append("${jugador.nombre} Ataque normal $danoNormal de dano ")
            }
            3 -> {
                val danoDebil = (jugador.dano * 0.7).toInt().coerceAtLeast(1)
                enemigoActual.recibirDano(danoDebil)
                log.append("${jugador.nombre} Ataque debil $danoDebil de dano ")
            }
            4 -> {
                log.append("${jugador.nombre}  Has fallado el ataque")
            }
        }

        log.append(resolverEstadoTrasAtaque())
        return log.toString()
    }

    fun atacarEspecial(): String {
        if (combateTerminado) return "La partida ya acabo en la ronda $rondaActual."

        val log = StringBuilder()
        val random = (1..5).random()

        when (random) {
            1, 5 -> {
                val danoCritico = (jugador.dano * 3).toInt().coerceAtLeast(1)
                enemigoActual.recibirDano(danoCritico)
                log.append("${jugador.nombre} El ataque especial a acertado!!! pega $danoCritico de dano. ")
            }
            else -> {
                log.append("${jugador.nombre}  Has fallado el ataque")
            }
        }

        log.append(resolverEstadoTrasAtaque())
        return log.toString()
    }

    // Usa una pocion del inventario cura 10 de vidallamo  a funcion usarPocion
    fun usarPocion(): String {
        if (combateTerminado) return "La partida ya acabo en la ronda $rondaActual."
        //si no tienes pociones te manda mensaje diciendo que no tienes
        if (jugador.pociones <= 0) return "No te quedan pociones."
        //no te puedes curar con vida al maximo y lo mando mensaje
        if (jugador.vida >= jugador.vidaMaxima) return "Ya tienes la vida al maximo."

        val vidaAntes = jugador.vida
        jugador.usarPocion()
        val curado = jugador.vida - vidaAntes
        return "${jugador.nombre} usa una pocion y recupera $curado HP (Vida: ${jugador.vida}/${jugador.vidaMaxima}). Te quedan ${jugador.pociones} pociones."
    }

    // Mira si cae el enemigo o si te pega el de vuelta
    private fun resolverEstadoTrasAtaque(): String {
        val log = StringBuilder()

        // Si muere el enemigo: oro, +1 nivel (+1 vida, +1 vidaMax, +1 dano) y siguiente ronda
        if (!enemigoActual.estaVivo) {
            jugador.ganarOro(enemigoActual.recompensaOro)

            val subeNivel = when {
                //cuanto mas nivel seas es mas dificil subir d enivel
                jugador.nivel >= 40 -> (1..5).random() == 1
                jugador.nivel >= 20 -> (1..4).random() == 1
                jugador.nivel >= 10 -> (1..3).random() == 1
                jugador.nivel >= 5 -> (1..2).random() == 1
                else -> (1..3).random() != 2
            }

            if (subeNivel) {
                jugador.subirNivel()
            } else {
                log.append("No has subido de nivel esta vez ")
            }

            log.append(
                "Enemigo derrotado +${enemigoActual.recompensaOro} de oro y eres nivel ${jugador.nivel}  "
            )
            // sumo uno a la ronda si se pasa
            rondaActual += 1
            jugador.registrarRonda(rondaActual)
            // creo al enemigo segun la ronda
            enemigoActual = if (rondaActual >= 30) {
                crearEnemigoRondaMuyAlta(rondaActual)
            }else if(rondaActual >= 10){
                crearEnemigoRondaAlta(rondaActual)
            }

            else {
                crearEnemigoAleatorio(rondaActual)
            }

            log.append("Ronda $rondaActual: sale un ${enemigoActual.nombre} (Vida: ${enemigoActual.vida}) a dicho: ${enemigoActual.frase}.")
            return log.toString()
        }

        // Si sigue vivo te ataca de vuelta
        enemigoActual.atacar(jugador)
        log.append("${enemigoActual.nombre} te pega ${enemigoActual.dano} de dano. ")

        // Si llegas a 0 de vida, pierdes y se restaura la vida
        if (jugador.vida <= 0) {
            combateTerminado = true
            jugador.finalizarPartida()
            log.append("Has palmado en la ronda $rondaActual. Vida restaurada a ${jugador.vida}/${jugador.vidaMaxima}.")
        }

        return log.toString()
    }

    // Salir antes
    fun salirPartida() {
        combateTerminado = true
        jugador.finalizarPartida()
    }
}