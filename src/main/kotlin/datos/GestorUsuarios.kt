package datos

import `class`.Caballero
import `class`.TripleT
import `class`.jugadoresClass
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File

// Datos que se guardan en JSON y CSV
data class UsuarioGuardado(
    val nombre: String,
    val password: String,
    val rol: String = "Caballero",
    val nivel: Int = 0,
    val oro: Int = 0,
    val dano: Int = 0,
    val vidaMaxima: Int = 0,
    val rondaMaxima: Int = 1,
    val pociones: Int = 0,
    val tripleTDesbloqueado: Boolean = false
)

// Convierte los datos guardados en un personaje jugable
fun UsuarioGuardado.toJugador(): jugadoresClass {
    val personaje: jugadoresClass = when (rol) {
        "Triple T" -> TripleT(nombre = nombre)
        else -> Caballero(nombre = nombre)
    }
    personaje.nivel = nivel.coerceAtLeast(1)
    personaje.oro = oro.coerceAtLeast(0)
    personaje.dano = if (dano > 0) dano else personaje.dano
    personaje.vidaMaxima = if (vidaMaxima > 0) vidaMaxima else personaje.vidaMaxima
    personaje.vida = personaje.vidaMaxima
    personaje.rondaMaxima = rondaMaxima.coerceAtLeast(1)
    personaje.pociones = pociones.coerceAtLeast(0)
    return personaje
}

class GestorUsuarios {
    private val carpetaDatos = File("datos")
    private val archivoJson = File(carpetaDatos, "usuarios.json")
    private val archivoCsv = File(carpetaDatos, "usuarios.csv")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    // miro si la carpeta datos existe si no existe la creo
    init {
        if (!carpetaDatos.exists()) {
            carpetaDatos.mkdirs()
        }
    }

    // Registra usuario nuevo con stats a 0 y guarda en JSON y CSV
    fun registrar(nombre: String, password: String): Pair<Boolean, String> {
        val limpio = nombre.trim()
        if (limpio.length < 3) return false to "El usuario necesita al menos 3 letras"
        if (password.length < 4) return false to "La contrasena necesita al menos 4 letras"

        val lista = cargarDesdeJson().toMutableList()
        if (lista.any { it.nombre.equals(limpio, ignoreCase = true) }) {
            return false to "Ese nombre de usuario ya existe."
        }

        // las variables que guardare en el json con un valor por defecto
        val nuevo = UsuarioGuardado(
            nombre = limpio,
            password = password,
            rol = "Caballero",
            nivel = 0,
            oro = 0,
            dano = 0,
            vidaMaxima = 0,
            rondaMaxima = 1,
            pociones = 0,
            tripleTDesbloqueado = false
        )

        lista.add(nuevo)
        guardarTodo(lista)
        return true to "Usuario '$limpio' registrado con stats a 0"
    }

    // Comprueba usuario y contrasena y devuelve sus datos cargados
    fun iniciarSesion(nombre: String, password: String): Pair<Boolean, UsuarioGuardado?> {
        val limpio = nombre.trim()
        val lista = cargarDesdeJson()
        val encontrado = lista.find {
            it.nombre.equals(limpio, ignoreCase = true) && it.password == password
        }
        return if (encontrado != null) true to encontrado else false to null
    }

    fun obtenerUsuario(nombre: String): UsuarioGuardado? {
        return cargarDesdeJson().find { it.nombre.equals(nombre, ignoreCase = true) }
    }

    // actualizo los datos y los guardo en csv y en json
    fun actualizarStats(jugador: jugadoresClass, tripleTDesbloqueado: Boolean? = null) {
        val lista = cargarDesdeJson().toMutableList()
        val index = lista.indexOfFirst { it.nombre.equals(jugador.nombre, ignoreCase = true) }
        if (index != -1) {
            val actual = lista[index]
            val mejorRonda = maxOf(actual.rondaMaxima, jugador.rondaMaxima)
            jugador.rondaMaxima = mejorRonda
            val desbloqueadoFinal = tripleTDesbloqueado
                ?: (actual.tripleTDesbloqueado || jugador is TripleT)

            lista[index] = actual.copy(
                // datos a guardar
                rol = jugador.rol,
                nivel = jugador.nivel,
                oro = jugador.oro,
                dano = jugador.dano,
                vidaMaxima = jugador.vidaMaxima,
                rondaMaxima = mejorRonda,
                pociones = jugador.pociones,
                tripleTDesbloqueado = desbloqueadoFinal
            )
            guardarTodo(lista)
        }
    }

    // Guarda en los dos formatos a la vez
    private fun guardarTodo(lista: List<UsuarioGuardado>) {
        archivoJson.writeText(gson.toJson(lista))

        val lineasCsv = mutableListOf("nombre;password;rol;nivel;oro;dano;vidaMaxima;rondaMaxima;pociones;tripleTDesbloqueado")
        for (u in lista) {
            lineasCsv.add("${u.nombre};${u.password};${u.rol};${u.nivel};${u.oro};${u.dano};${u.vidaMaxima};${u.rondaMaxima};${u.pociones};${u.tripleTDesbloqueado}")
        }
        archivoCsv.writeText(lineasCsv.joinToString("\n"))
    }

    // Lee los usuarios desde JSON y utilizo csv si no
    fun cargarDesdeJson(): List<UsuarioGuardado> {
        if (archivoJson.exists()) {
            val texto = archivoJson.readText()
            if (texto.isNotBlank()) {
                val tipo = object : TypeToken<List<UsuarioGuardado>>() {}.type
                return gson.fromJson(texto, tipo) ?: emptyList()
            }
        }
        return cargarDesdeCsv()
    }

    fun cargarDesdeCsv(): List<UsuarioGuardado> {
        if (!archivoCsv.exists()) return emptyList()
        return archivoCsv.readLines()
            .drop(1)
            .filter { it.isNotBlank() }
            .mapNotNull { linea ->
                val partes = linea.split(";")
                // dividido en partes para leer
                if (partes.size >= 7) {
                    UsuarioGuardado(
                        nombre = partes[0],
                        password = partes[1],
                        rol = partes[2],
                        nivel = partes[3].toIntOrNull() ?: 0,
                        oro = partes[4].toIntOrNull() ?: 0,
                        dano = partes[5].toIntOrNull() ?: 0,
                        vidaMaxima = partes[6].toIntOrNull() ?: 0,
                        rondaMaxima = partes.getOrNull(7)?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                        pociones = partes.getOrNull(8)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        tripleTDesbloqueado = partes.getOrNull(9)?.toBooleanStrictOrNull() ?: (partes[2] == "Triple T")
                    )
                } else null
            }
    }
}