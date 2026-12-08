import javafx.beans.property.SimpleIntegerProperty
import kotlin.random.Random

open class jugadoresClass (
    val nombre: String,
    val rol: String,
    vidaMaximainicial: Int,
    nivelInicial: Int = 1,
    oroInicial: Int = 0,
    danoInicial: Int,
    rondaMaximaInicial: Int = 1

) {
    // variables para llamar desde el javafx
    val vidaMaximaProperty = SimpleIntegerProperty(vidaMaximainicial)
    val vidaProperty = SimpleIntegerProperty(vidaMaximainicial)
    val nivelProperty = SimpleIntegerProperty(nivelInicial)
    val oroProperty = SimpleIntegerProperty(oroInicial)
    val danoProperty = SimpleIntegerProperty(danoInicial)
    val rondaMaximaProperty = SimpleIntegerProperty(rondaMaximaInicial)

    var vidaMaxima: Int
        get() = vidaMaximaProperty.get()
        set(value) = vidaMaximaProperty.set(value.coerceAtLeast(1))
//aseguro que el valor nunca baje de 0
    var vida: Int
        get() = vidaProperty.get()
        set(value) = vidaProperty.set(value.coerceIn(0, vidaMaxima))
    //no puedes ser menos de nivel 1
    var nivel: Int
        get() = nivelProperty.get()
        set(value) = nivelProperty.set(value.coerceAtLeast(1))
    //no puedes tener menos 0 de oro
    var oro: Int
        get() = oroProperty.get()
        set(value) = oroProperty.set(value.coerceAtLeast(0))
    //el daño no puede ser menor d e0
    var dano: Int
        get() = danoProperty.get()
        set(value) = danoProperty.set(value.coerceAtLeast(0))
    var rondaMaxima: Int
        get() = rondaMaximaProperty.get()
        set(value) = rondaMaximaProperty.set(value.coerceAtLeast(1))


    fun registrarRonda(rondaAlcanzada: Int) {
        if (rondaAlcanzada > rondaMaxima) {
            rondaMaxima = rondaAlcanzada
        }
    }
    // Sube nivel y suma 1 a sius estats
    fun subirNivel(cantidad: Int = 1) {
        require(cantidad > 0) {" Es menos que 0 tiene que ser mas" }
        nivel += cantidad
        vidaMaxima += cantidad
        vida += cantidad
        dano += cantidad
    }



    fun ganarOro(cantidad: Int) {
        if (cantidad > 0) oro += cantidad
    }

    fun recibirDano(cantidad: Int) {
        if (cantidad > 0) vida -= cantidad
    }

    // Restaura la vida al terminar o salir de la partida
    fun finalizarPartida() {
        vida = vidaMaxima
    }
}

//clase de el protagonista por ahora solo pongo 1 personaje con sus estats
class Caballero(nombre: String = "Caballero") : jugadoresClass(
    nombre = nombre,
    rol = "Caballero",
    vidaMaximainicial = 20,
    danoInicial = 7
)
