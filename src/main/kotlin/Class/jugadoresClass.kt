import javafx.beans.property.SimpleIntegerProperty
import kotlin.random.Random

open class jugadoresClass (
    val nombre: String,
    val rol: String,
    vidaMaximainicial: Int,
    nivelInicial: Int = 1,
    oroInicial: Int = 0,
    danoInicial: Int
) {
    // variables para llamar desde el javafx
    val vidaMaximaProperty = SimpleIntegerProperty(vidaMaximainicial)
    val vidaProperty = SimpleIntegerProperty(vidaMaximainicial)
    val nivelProperty = SimpleIntegerProperty(nivelInicial)
    val oroProperty = SimpleIntegerProperty(oroInicial)
    val danoProperty = SimpleIntegerProperty(danoInicial)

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


}