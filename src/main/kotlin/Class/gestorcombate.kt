package Class
import jugadoresClass


import kotlin.random.Random

// Lleva las rondas y el turno de pegar
class GestorCombate(
    private val jugador: jugadoresClass
) {
    var rondaActual: Int = 1
        private set

    var enemigoActual: EnemigoClass = crearEnemigoParaRonda(rondaActual)
        private set

    var combateTerminado: Boolean = false
        private set

    // Saca esqueleto o zombi segun la ronda
    private fun crearEnemigoParaRonda(ronda: Int): EnemigoClass {
        return if (Random.nextBoolean()) Esqueleto(ronda) else Zombi(ronda)
    }

    // Accion de atacar: tu pegas y luego se mira que pasa
    fun atacar(): String {
        if (combateTerminado) return "La partida ya acabo en la ronda $rondaActual."

        val log = StringBuilder()
        enemigoActual.recibirDano(jugador.dano)
        log.append("${jugador.nombre} pega ${jugador.dano} de dano. ")

        log.append(resolverEstadoTrasAtaque())
        return log.toString()
    }

    // Mira si cae el enemigo o si te pega el de vuelta
    private fun resolverEstadoTrasAtaque(): String {
        val log = StringBuilder()

        // Si muere el enemigo: oro, +1 nivel (+1 vida, +1 vidaMax, +1 dano) y siguiente ronda
        if (!enemigoActual.estaVivo) {
            jugador.ganarOro(enemigoActual.recompensaOro)
            jugador.subirNivel()
            log.append(
                "Enemigo derrotado +${enemigoActual.recompensaOro} de oro y nivel ${jugador.nivel} (+1 vida, +1 dano). "
            )

            rondaActual += 1
            enemigoActual = crearEnemigoParaRonda(rondaActual)
            log.append("Ronda $rondaActual: sale un ${enemigoActual.nombre} (Vida: ${enemigoActual.vida}).")
            return log.toString()
        }

        //Si sigue vivo te ataca de vuelta
        enemigoActual.atacar(jugador)
        log.append("${enemigoActual.nombre} te pega ${enemigoActual.dano} de dano. ")

        //si llegas a 0 de vida, pierdes y se restaura la vida
        if (jugador.vida <= 0) {
            combateTerminado = true
            jugador.finalizarPartida()
            log.append("Has palmado en la ronda $rondaActual. Vida restaurada a ${jugador.vida}/${jugador.vidaMaxima}.")
        }

        return log.toString()
    }

    //salir antes
    fun salirPartida() {
        combateTerminado = true
        jugador.finalizarPartida()
    }
}