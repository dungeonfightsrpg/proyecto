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
    dano = (6..9).random(),
    recompensaOro = (4..8).random(),
    frase = "*CLINK CLINK"
)

class Zombi(ronda: Int = 1) : EnemigosClass(
    nombre = "Zombi",
    vida = (16..19).random(),
    dano = 5,
    recompensaOro = (8..10).random(),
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
    dano = 7,
    recompensaOro = 17,
    frase = "Jajajaja"
)

class Minotauro(ronda: Int = 1) : EnemigosClass(
    nombre = "Minotauro",
    vida = 35,
    dano = 4,
    recompensaOro = 20,
    frase = "bffff bfff"
)
class EspejoMaldito(ronda: Int = 1) : EnemigosClass(
    nombre = "Espejo Maldito",
    vida = (20..23).random(),
    dano = (5..12).random(),
    recompensaOro = (19..20).random(),
    frase = "Soy tu"
)

class SlimeBasura(ronda: Int = 1) : EnemigosClass(
    nombre = "Slime de basura",
    vida = (5..11).random(),
    dano = (3..5).random(),
    recompensaOro = (4..6).random(),
    frase = "Basura !!!"
)

class Vampiro(ronda: Int = 1) : EnemigosClass(
    nombre = "Vampiro",
    vida = (30..34).random(),
    dano = (5..7).random(),
    recompensaOro = (10..21).random(),
    frase = "Sangre"
)
class ArañaGigante(ronda: Int = 1) : EnemigosClass(
    nombre = "Araña gigante",
    vida = (55..60).random(),
    dano = (10..12).random(),
    recompensaOro = (20..25).random(),
    frase = "SHHHHHH"
)
class HombreLobo(ronda: Int = 1) : EnemigosClass(
    nombre = "Hommbre lobo",
    vida = (60..70).random(),
    dano = (11..14).random(),
    recompensaOro = (30..45).random(),
    frase = "AUUUUUUUUU!!!"
)
class NigromanteEsqueletico(ronda: Int = 1) : EnemigosClass(
    nombre = "Nigromante Esqueletico",
    vida = (50..60).random(),
    dano = (15..17).random(),
    recompensaOro = (40..42).random(),
    frase = "Te convertire en zombi"
)

class DuendeGuerrero(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende guerrero",
    vida = (21..24).random(),
    dano = (4..5).random(),
    recompensaOro = (40..42).random(),
    frase = "A luchar!"
)
class ChamanPeruano(ronda: Int = 1) : EnemigosClass(
    nombre = "Chaman Peruano",
    vida = (40..44).random(),
    dano = (13..15).random(),
    recompensaOro = (40..42).random(),
    frase = "Viva peru pe!"
)
class TomElChocolatero(ronda: Int = 1) : EnemigosClass(
    nombre = "Tom El Chocolatero",
    vida = (80..85).random(),
    dano = (8..9).random(),
    recompensaOro = (50..52).random(),
    frase = "Quieres de mi chocolate casero???"
)
class spikeLiso(ronda: Int = 1) : EnemigosClass(
    nombre = "Spike Liso",
    vida = (10..15).random(),
    dano = (4..6).random(),
    recompensaOro = (5..10).random(),
    frase = "Nooo Javier Noooo!!!"
)
class rubenMogger(ronda: Int = 1) : EnemigosClass(
    nombre = "Ruben Mogger",
    vida = (40..42).random(),
    dano = (4..8).random(),
    recompensaOro = (12..25).random(),
    frase = "Te voy a moggear"
)
class HombreRata(ronda: Int = 1) : EnemigosClass(
    nombre = "Hombre ratar",
    vida = (12..13).random(),
    dano = (4..5).random(),
    recompensaOro = (5..8).random(),
    frase = "Quesoooo"
)




fun crearEnemigoAleatorio(ronda: Int = 1): EnemigosClass {
    return when ((1..11).random()) {
        1 -> Esqueleto(ronda)
        2 -> Zombi(ronda)
        3 -> DuendeIgnifugo(ronda)
        5-> PrincipeDiablo(ronda)
        6-> Minotauro(ronda)
        7-> SlimeBasura(ronda)
        8-> Vampiro(ronda)
        9-> DuendeGuerrero(ronda)
        10-> spikeLiso(ronda)
        11 -> HombreRata(ronda)
        else -> DuendeTonto(ronda)
    }
}
fun crearEnemigoRondaAlta(ronda: Int = 1): EnemigosClass {
    return when ((1..16).random()) {
        1 -> Esqueleto(ronda)
        2 -> Zombi(ronda)
        3 -> DuendeIgnifugo(ronda)
        5-> PrincipeDiablo(ronda)
        6-> Minotauro(ronda)
        7-> SlimeBasura(ronda)
        8-> Vampiro(ronda)
        9-> ArañaGigante(ronda)
        10-> HombreLobo(ronda)
        11-> NigromanteEsqueletico(ronda)
        12-> DuendeGuerrero(ronda)
        13-> ChamanPeruano(ronda)
        14-> TomElChocolatero(ronda)
        15-> spikeLiso(ronda)
        16-> rubenMogger(ronda)
        17 -> HombreRata(ronda)
        else -> DuendeTonto(ronda)
    }
}