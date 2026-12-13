package `class`

import javafx.beans.property.SimpleBooleanProperty
import javafx.beans.property.SimpleIntegerProperty

open class jugadoresClass(
    val nombre: String,
    val rol: String,
    vidaMaximainicial: Int,
    nivelInicial: Int = 1,
    oroInicial: Int = 0,
    danoInicial: Int,
    rondaMaximaInicial: Int = 1,
    pocionesIniciales: Int = 0,
    pocionVenenoInicial: Boolean = false
) {

    //variables simplificadas para llamarlas de una manera mas eficiente
    val vidaMaximaProperty = SimpleIntegerProperty(vidaMaximainicial)
    val vidaProperty = SimpleIntegerProperty(vidaMaximainicial)
    val nivelProperty = SimpleIntegerProperty(nivelInicial)
    val oroProperty = SimpleIntegerProperty(oroInicial)
    val danoProperty = SimpleIntegerProperty(danoInicial)
    val rondaMaximaProperty = SimpleIntegerProperty(rondaMaximaInicial)
    val pocionesProperty = SimpleIntegerProperty(pocionesIniciales)
    val pocionVenenoProperty = SimpleBooleanProperty(pocionVenenoInicial)

    //le pongo un valor minimo a las variables por ejemplo la vida maxima no puede ser menor de 1
    var vidaMaxima: Int
        get() = vidaMaximaProperty.get()
        set(value) = vidaMaximaProperty.set(value.coerceAtLeast(1))

    var vida: Int
        get() = vidaProperty.get()
        set(value) = vidaProperty.set(value.coerceIn(0, vidaMaxima))

    var nivel: Int
        get() = nivelProperty.get()
        set(value) = nivelProperty.set(value.coerceAtLeast(1))

    var oro: Int
        get() = oroProperty.get()
        set(value) = oroProperty.set(value.coerceAtLeast(0))

    var dano: Int
        get() = danoProperty.get()
        set(value) = danoProperty.set(value.coerceAtLeast(0))

    var rondaMaxima: Int
        get() = rondaMaximaProperty.get()
        set(value) = rondaMaximaProperty.set(value.coerceAtLeast(1))

    var pociones: Int
        get() = pocionesProperty.get()
        set(value) = pocionesProperty.set(value.coerceAtLeast(0))

    var pocionVeneno: Boolean
        get() = pocionVenenoProperty.get()
        set(value) = pocionVenenoProperty.set(value)
    //guarda la ronda maxima en caso de ser sobrepasada
    fun registrarRonda(rondaAlcanzada: Int) {
        if (rondaAlcanzada > rondaMaxima) {
            rondaMaxima = rondaAlcanzada
        }
    }
    //funcion de subir de nivel sube 1 al nivel vida y dano si la cantidad que recibi de xp es mas de 0
    fun subirNivel(cantidad: Int = 1) {
        if (cantidad <= 0) return
        nivel += cantidad
        vidaMaxima += cantidad
        vida += cantidad
        dano += cantidad
    }

    //suma oro al jugador si la cantidad es positiva
    fun ganarOro(cantidad: Int) {
        if (cantidad > 0) oro += cantidad
    }

    //resta oro si tiene suficiente y devuelve true si se pudo comprar
    fun gastarOro(cantidad: Int): Boolean {
        if (cantidad <= 0 || oro < cantidad) return false
        oro -= cantidad
        return true
    }

    //resta vida al jugador cuando recibe un golpe
    fun recibirDano(cantidad: Int) {
        if (cantidad > 0) vida -= cantidad
    }

    //cura puntos de vida sin pasarse de la vida maxima
    fun curar(cantidad: Int) {
        if (cantidad > 0) {
            vida += cantidad
        }
    }

    //gasta una pocion normal para curar 10 puntos de vida
    fun usarPocion(): Boolean {
        if (pociones <= 0 || vida >= vidaMaxima) return false
        pociones -= 1
        curar(10)
        return true
    }

    //quita el 15% de la vida del enemigo (minimo 1 de dano) y devuelve cuanto dano hizo
    fun usarPocionVeneno(enemigo: EnemigosClass): Int {
        if (!pocionVeneno || enemigo.vida <= 0) return 0
        pocionVeneno = false
        val danoVeneno = (enemigo.vida * 0.15).toInt().coerceAtLeast(1)
        enemigo.vida = (enemigo.vida - danoVeneno).coerceAtLeast(0)
        return danoVeneno
    }

    //restaura toda la vida del jugador al terminar el combate
    fun finalizarPartida() {
        vida = vidaMaxima
    }
}

//los personajes jugables con sus estats personalizadas

class Caballero(nombre: String = "Caballero") : jugadoresClass(
    nombre = nombre,
    rol = "Caballero",
    vidaMaximainicial = 25,
    danoInicial = 5
)

class TripleT(nombre: String = "Triple T") : jugadoresClass(
    nombre = nombre,
    rol = "Triple T",
    vidaMaximainicial = 30,
    danoInicial = 7
)

class RanaDios(nombre: String = "RanaDios") : jugadoresClass(
    nombre = nombre,
    rol = "Rana dios",
    vidaMaximainicial = 75,
    danoInicial = 20
)

class JOJOPearl(nombre: String = "JOJO Pearl") : jugadoresClass(
    nombre = nombre,
    rol = "JOJO Pearl",
    vidaMaximainicial = 50,
    danoInicial = 15
)