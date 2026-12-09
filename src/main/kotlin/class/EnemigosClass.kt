package `class`

import `class`.jugadoresClass

open class EnemigosClass(
    val nombre: String,
    var vida: Int,
    var dano: Int,
    val recompensaOro: Int
) {
    val estaVivo: Boolean
        get() = vida > 0

    open fun atacar(objetivo: jugadoresClass) {
        if (estaVivo) {
            objetivo.recibirDano(dano)
        }
    }

    fun recibirDano(cantidad: Int) {
        if (cantidad > 0) {
            vida = (vida - cantidad).coerceAtLeast(0)
        }
    }
}

class Esqueleto(ronda: Int = 1) : EnemigosClass(
    nombre = "Esqueleto",
    vida = 15,
    dano = 9,
    recompensaOro = 5
)

class Zombi(ronda: Int = 1) : EnemigosClass(
    nombre = "Zombi",
    vida = 18,
    dano = 6,
    recompensaOro = 6
)

class DuendeIgnifugo(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende ignifugo",
    vida = 20,
    dano = 10,
    recompensaOro = 8
)

class DuendeTonto(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende tonto",
    vida = 5,
    dano = 2,
    recompensaOro = 18
)
class PrincipeDiablo(ronda: Int = 1) : EnemigosClass(
    nombre = "Principe diablillo",
    vida = 25,
    dano = 13,
    recompensaOro = 1
)

fun crearEnemigoAleatorio(ronda: Int = 1): EnemigosClass {
    return when ((1..5).random()) {
        1 -> Esqueleto(ronda)
        2 -> Zombi(ronda)
        3 -> DuendeIgnifugo(ronda)
        5-> PrincipeDiablo(ronda)
        else -> DuendeTonto(ronda)
    }
}