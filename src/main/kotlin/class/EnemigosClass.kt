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
    vida = (12..17).random(),
    dano = (6..9).random(),
    recompensaOro = (4..7).random(),
    frase = "*CLINK CLINK"
)

class Zombi(ronda: Int = 1) : EnemigosClass(
    nombre = "Zombi",
    vida = (16..19).random(),
    dano = 5,
    recompensaOro = (7..8).random(),
    frase = "GRR GRRR"
)

class DuendeIgnifugo(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende ignifugo",
    vida = (19..22).random(),
    dano = 9,
    recompensaOro = 8,
    frase = "Te voy a quemar"
)

class DuendeTonto(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende tonto",
    vida = (4..6).random(),
    dano = 2,
    recompensaOro = 1,
    frase = "No me mates :("
)
class PrincipeDiablo(ronda: Int = 1) : EnemigosClass(
    nombre = "Principe diablillo",
    vida = (24..27).random(),
    dano = 7,
    recompensaOro = 12,
    frase = "Jajajaja"
)

class Minotauro(ronda: Int = 1) : EnemigosClass(
    nombre = "Minotauro",
    vida = 35,
    dano = 4,
    recompensaOro = 18,
    frase = "bffff bfff"
)
class EspejoMaldito(ronda: Int = 1) : EnemigosClass(
    nombre = "Espejo Maldito",
    vida = (20..23).random(),
    dano = (5..12).random(),
    recompensaOro = (11..12).random(),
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
    recompensaOro = (10..11).random(),
    frase = "Sangre"
)
class ArañaGigante(ronda: Int = 1) : EnemigosClass(
    nombre = "Araña gigante",
    vida = (55..60).random(),
    dano = (10..12).random(),
    recompensaOro = (20..21).random(),
    frase = "SHHHHHH"
)
class HombreLobo(ronda: Int = 1) : EnemigosClass(
    nombre = "Hommbre lobo",
    vida = (60..70).random(),
    dano = (11..14).random(),
    recompensaOro = (20..25).random(),
    frase = "AUUUUUUUUU!!!"
)
class NigromanteEsqueletico(ronda: Int = 1) : EnemigosClass(
    nombre = "Nigromante Esqueletico",
    vida = (50..60).random(),
    dano = (15..17).random(),
    recompensaOro = (25..29).random(),
    frase = "Te convertire en zombi"
)

class DuendeGuerrero(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende guerrero",
    vida = (21..24).random(),
    dano = (4..5).random(),
    recompensaOro = (13..15).random(),
    frase = "A luchar!"
)
class ChamanPeruano(ronda: Int = 1) : EnemigosClass(
    nombre = "Chaman Peruano",
    vida = (40..44).random(),
    dano = (13..15).random(),
    recompensaOro = (20..28).random(),
    frase = "Viva peru pe!"
)
class TomElChocolatero(ronda: Int = 1) : EnemigosClass(
    nombre = "Tom El Chocolatero",
    vida = (80..85).random(),
    dano = (8..9).random(),
    recompensaOro = (20..28).random(),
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
    recompensaOro = (12..14).random(),
    frase = "Te voy a moggear"
)
class HombreRata(ronda: Int = 1) : EnemigosClass(
    nombre = "Hombre ratar",
    vida = (12..13).random(),
    dano = (4..5).random(),
    recompensaOro = (5..8).random(),
    frase = "Quesoooo"
)

class GargolaMaldita(ronda: Int = 1) : EnemigosClass(
    nombre = "Gargola Malditar",
    vida = (50..52).random(),
    dano = (10..11).random(),
    recompensaOro = (10..15).random(),
    frase = "Maldicion"
)
class AventureroNovato(ronda: Int = 1) : EnemigosClass(
    nombre = "Aventurero novato",
    vida = (4..6).random(),
    dano = (2..3).random(),
    recompensaOro = (2..3).random(),
    frase = "Esto es una referencia?"
)
class AventureroExperimentadoMaldito(ronda: Int = 1) : EnemigosClass(
    nombre = "Aventurero expermientado maldito",
    vida = (110),
    dano = (20..23).random(),
    recompensaOro = (60..70).random(),
    frase = "Esto es una referencia? otra vez? diavolo?"
)
class jojoElMaldito(ronda: Int = 1) : EnemigosClass(
    nombre = "JOJO el maldito",
    vida = (100),
    dano = (25..30).random(),
    recompensaOro = (62..65).random(),
    frase = "Parece que tenemos el mismo tipo de stand"
)
class Lamuerte(ronda: Int = 1) : EnemigosClass(
    nombre = "La muerte",
    vida = (90),
    dano = (32..37).random(),
    recompensaOro = (60..65).random(),
    frase = "Eres el siguiente"
)
class duendeSaqueador(ronda: Int = 1) : EnemigosClass(
    nombre = "Duende saqueador",
    vida = (15..16).random(),
    dano = (4..6).random(),
    recompensaOro = (4..10).random(),
    frase = "Te voy a robar"
)
class sharknado(ronda: Int = 1) : EnemigosClass(
    nombre = "Sharknado",
    vida = (110..120).random(),
    dano = (28..32).random(),
    recompensaOro = (4..10).random(),
    frase = "Tormenta de tiburones"
)







fun crearEnemigoAleatorio(ronda: Int = 1): EnemigosClass {
    return when ((1..13).random()) {
        1 -> Esqueleto(ronda)
        2 -> Zombi(ronda)
        3 -> DuendeIgnifugo(ronda)
        5-> PrincipeDiablo(ronda)
        6-> SlimeBasura(ronda)
        7-> DuendeGuerrero(ronda)
        8-> spikeLiso(ronda)
        9 -> HombreRata(ronda)
        10 -> AventureroNovato(ronda)
        11 -> DuendeTonto(ronda)
        12 -> EspejoMaldito(ronda)
        13 -> duendeSaqueador(ronda)
        else -> DuendeTonto(ronda)
    }
}
fun crearEnemigoRondaAlta(ronda: Int = 1): EnemigosClass {
    return when ((1..21).random()) {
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
        18 -> GargolaMaldita(ronda)
        19 -> DuendeTonto(ronda)
        20 -> EspejoMaldito(ronda)
        21 -> duendeSaqueador(ronda)
        else -> DuendeTonto(ronda)
    }
}
fun crearEnemigoRondaMuyAlta(ronda: Int = 1): EnemigosClass {
    return when ((1..17).random()) {
        1 -> DuendeIgnifugo(ronda)
        2-> PrincipeDiablo(ronda)
        3-> Minotauro(ronda)
        4-> Vampiro(ronda)
        5-> ArañaGigante(ronda)
        6-> HombreLobo(ronda)
        7-> NigromanteEsqueletico(ronda)
        8 -> DuendeGuerrero(ronda)
        9 -> ChamanPeruano(ronda)
        10-> TomElChocolatero(ronda)
        12-> rubenMogger(ronda)
        13 -> GargolaMaldita(ronda)
        14 -> AventureroExperimentadoMaldito(ronda)
        15 -> jojoElMaldito(ronda)
        16 -> Lamuerte(ronda)
        17 -> sharknado(ronda)
        else -> DuendeTonto(ronda)
    }
}