package `class`

import `class`.jugadoresClass

open class EnemigosClass(
    val nombre: String,
    var vida: Int,
    var dano: Int,
    val recompensaOro: Int,
    var frase: String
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
    dano = (7..10).random(),
    recompensaOro = (4..10).random(),
    frase = "*CLINK CLINK"
)

class Zombi(ronda: Int = 1) : EnemigosClass(
    nombre = "Zombi",
    vida = (16..19).random(),
    dano = 6,
    recompensaOro = (8..11).random(),
    frase = "GRR GRRR"
)

class DuendeIgnifugo(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende ignifugo",
    vida = 20,
    dano = 9,
    recompensaOro = 8,
    frase = "Te voy a quemar"
)

class DuendeTonto(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende tonto",
    vida = 5,
    dano = 2,
    recompensaOro = 1,
    frase = "No me mates :("
)
class PrincipeDiablo(ronda: Int = 1) : EnemigosClass(
    nombre = "Principe diablillo",
    vida = 25,
    dano = 9,
    recompensaOro = 19,
    frase = "Jajajaja"
)

class Minotauro(ronda: Int = 1) : EnemigosClass(
    nombre = "Minotauro",
    vida = 35,
    dano = 5,
    recompensaOro = 22,
    frase = "bffff bfff"
)
class EspejoMaldito(ronda: Int = 1) : EnemigosClass(
    nombre = "Espejo Maldito",
    vida = (20..23).random(),
    dano = (5..16).random(),
    recompensaOro = (19..25).random(),
    frase = "Soy tu"
)

class SlimeBasura(ronda: Int = 1) : EnemigosClass(
    nombre = "Slime de basura",
    vida = (5..11).random(),
    dano = (3..5).random(),
    recompensaOro = (4..6).random(),
    frase = "Basura !!!"
)



fun crearEnemigoAleatorio(ronda: Int = 1): EnemigosClass {
    return when ((1..6).random()) {
        1 -> Esqueleto(ronda)
        2 -> Zombi(ronda)
        3 -> DuendeIgnifugo(ronda)
        5-> PrincipeDiablo(ronda)
        6-> Minotauro(ronda)
        7-> SlimeBasura(ronda)
        else -> DuendeTonto(ronda)
    }
}