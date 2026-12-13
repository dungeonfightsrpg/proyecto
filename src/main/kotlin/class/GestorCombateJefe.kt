package `class`

class GestorCombateJefe(
    private val jugador: jugadoresClass,
    val jefe: EnemigosClass,
    val frase: String,
    val nivelesRecompensa: Int = (1..3).random()
) {
    var combateTerminado: Boolean = false
        private set

    var victoria: Boolean = false
        private set

    fun atacar(): String {
        if (combateTerminado) return "El combate contra ${jefe.nombre} ya ha terminado."

        val log = StringBuilder()
        when ((1..4).random()) {
            1 -> {
                val danoCritico = (jugador.dano * 1.4).toInt().coerceAtLeast(1)
                jefe.recibirDano(danoCritico)
                log.append("${jugador.nombre} mete un critico de $danoCritico de daño. ")
            }
            2 -> {
                val danoNormal = jugador.dano.coerceAtLeast(0)
                jefe.recibirDano(danoNormal)
                log.append("${jugador.nombre} ataca con $danoNormal de daño. ")
            }
            3 -> {
                val danoNormal = jugador.dano.coerceAtLeast(0)
                jefe.recibirDano(danoNormal)
                log.append("${jugador.nombre} ataca con $danoNormal de daño. ")
            }
            4 -> {
                log.append("${jugador.nombre} ha fallado el ataque. ")
            }
        }

        log.append(resolverTurnoJefe())
        return log.toString()
    }

    fun atacarEspecial(): String {
        if (combateTerminado) return "El combate contra ${jefe.nombre} ya ha terminado."

        val log = StringBuilder()
        when ((1..5).random()) {
            1, 5 -> {
                val danoEspecial = (jugador.dano * 3).toInt().coerceAtLeast(1)
                jefe.recibirDano(danoEspecial)
                log.append("${jugador.nombre} acierta su ataque especial por $danoEspecial de daño. ")
            }
            else -> {
                log.append("${jugador.nombre} ha fallado el ataque especial. ")
            }
        }

        log.append(resolverTurnoJefe())
        return log.toString()
    }

    fun usarPocion(): String {
        if (combateTerminado) return "El combate ya ha terminado."
        if (jugador.pociones <= 0) return "No te quedan pociones."
        if (jugador.vida >= jugador.vidaMaxima) return "Ya tienes la vida al maximo."

        val vidaAntes = jugador.vida
        jugador.usarPocion()
        val curado = jugador.vida - vidaAntes
        return "${jugador.nombre} usa una poción y recupera $curado HP (${jugador.vida}/${jugador.vidaMaxima})."
    }

    private fun resolverTurnoJefe(): String {
        val log = StringBuilder()

        if (!jefe.estaVivo) {
            combateTerminado = true
            victoria = true
            jugador.ganarOro(jefe.recompensaOro)
            jugador.subirNivel(nivelesRecompensa)
            jugador.finalizarPartida()
            log.append("Has derrotado a ${jefe.nombre} +${jefe.recompensaOro} oro y +$nivelesRecompensa niveles (Nivel ${jugador.nivel}).")
            return log.toString()
        }

        jefe.atacar(jugador)
        log.append("${jefe.nombre} te golpea por ${jefe.dano} de daño. ")

        if (jugador.vida <= 0) {
            combateTerminado = true
            victoria = false
            jugador.finalizarPartida()
            log.append("Has sido derrotado por ${jefe.nombre}. Vida restaurada a ${jugador.vida}/${jugador.vidaMaxima}.")
        }

        return log.toString()
    }

    fun salirPartida() {
        combateTerminado = true
        jugador.finalizarPartida()
    }
}