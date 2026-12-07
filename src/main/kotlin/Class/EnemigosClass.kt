package Class
//llamno a jugadores clase para usar algunas funciones
import jugadoresClass
open class EnemigoClass(
    val nombre: String,
    var vida: Int,
    open var dano: Int,
    val recompensaOro: Int
) {

    //verifico que el enemigo este vivio mirando si vida es mayor que 0
    val estaVivo: Boolean
        get() = vida > 0

    open fun atacar(objetivo: jugadoresClass) {
        if (estaVivo) objetivo.recibirDano(dano)
    }

    fun recibirDano(cantidad: Int) {
        if (cantidad > 0) vida = (vida - cantidad).coerceAtLeast(0)
    }
}
//ENEMIGOS actuales

class Esqueleto(ronda: Int = 1) : EnemigoClass(
    nombre = "Esqueleto",
    vida = 8 + (ronda - 1) * 2,
    dano = 2 + (ronda - 1),
    recompensaOro = 5 + ronda * 2
)

class Zombi(ronda: Int = 1) : EnemigoClass(
    nombre = "Zombi",
    vida = 12 + (ronda - 1) * 3,
    dano = 1 + (ronda - 1),
    recompensaOro = 6 + ronda * 2
)