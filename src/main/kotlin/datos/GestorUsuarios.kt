package datos

import `class`.Caballero
import `class`.TripleT
import `class`.RanaDios
import `class`.JOJOPearl
import `class`.jugadoresClass
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.IOException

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
    val tripleTDesbloqueado: Boolean = false,
    val RanaDiosDesbloqueado: Boolean = false,
    val JOJOPearlDesbloqueado: Boolean = false,
    val pocionVeneno: Boolean = false
)

// Convierte los datos guardados en un personaje jugable
fun UsuarioGuardado.toJugador(): jugadoresClass {
    val personaje: jugadoresClass = when (rol) {
        "Triple T" -> TripleT(nombre = nombre)
        "Rana dios" -> RanaDios(nombre = nombre)
        "JOJO Pearl" -> JOJOPearl(nombre = nombre)
        else -> Caballero(nombre = nombre)
    }
    personaje.nivel = nivel.coerceAtLeast(1)
    personaje.oro = oro.coerceAtLeast(0)
    personaje.dano = if (dano > 0) dano else personaje.dano
    personaje.vidaMaxima = if (vidaMaxima > 0) vidaMaxima else personaje.vidaMaxima
    personaje.vida = personaje.vidaMaxima
    personaje.rondaMaxima = rondaMaxima.coerceAtLeast(1)
    personaje.pociones = pociones.coerceAtLeast(0)
    personaje.pocionVeneno = pocionVeneno
    return personaje
}

class GestorUsuarios {
    private val carpetaDatos = File("datos")
    private val archivoJson = File(carpetaDatos, "usuarios.json")
    private val archivoCsv = File(carpetaDatos, "usuarios.csv")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    // guarda el ultimo fallo por si pasa algo con los ficheros
    var ultimoError: String? = null
        private set

    // miro si la carpeta datos existe si no existe la creo
    init {
        try {
            if (!carpetaDatos.exists()) {
                carpetaDatos.mkdirs()
            }
        } catch (e: SecurityException) {
            ultimoError = "No hay permisos para crear la carpeta datos: ${e.message}"
            println("ERROR: $ultimoError")
        }
    }

    // Registra usuario nuevo con stats a 0 y guarda en JSON y CSV
    fun registrar(nombre: String, password: String): Pair<Boolean, String> {
        return try {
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
                tripleTDesbloqueado = false,
                RanaDiosDesbloqueado = false,
                JOJOPearlDesbloqueado = false,
                pocionVeneno = false
            )

            lista.add(nuevo)
            if (!guardarTodo(lista)) {
                return false to (ultimoError ?: "No se a podido guardar el usuario en el archivo.")
            }
            true to "Usuario '$limpio' registrado con stats a 0"
        } catch (e: Exception) {
            ultimoError = "Fallo al registrar el usuario: ${e.message}"
            println("ERROR: $ultimoError")
            false to "Error al registrar usuario: ${e.message}"
        }
    }

    // Comprueba usuario y contrasena y devuelve sus datos cargados
    fun iniciarSesion(nombre: String, password: String): Pair<Boolean, UsuarioGuardado?> {
        return try {
            val limpio = nombre.trim()
            val lista = cargarDesdeJson()
            val encontrado = lista.find {
                it.nombre.equals(limpio, ignoreCase = true) && it.password == password
            }
            if (encontrado != null) true to encontrado else false to null
        } catch (e: Exception) {
            ultimoError = "Error al leer los datos al iniciar sesion${e.message}"
            println("Error: $ultimoError")
            false to null
        }
    }

    fun obtenerUsuario(nombre: String): UsuarioGuardado? {
        return try {
            cargarDesdeJson().find { it.nombre.equals(nombre, ignoreCase = true) }
        } catch (e: Exception) {
            ultimoError = "No se a podido buscar el usuario '$nombre': ${e.message}"
            println("ERROR: $ultimoError")
            null
        }
    }

    // actualizo los datos y los guardo en csv y en json
    fun actualizarStats(
        jugador: jugadoresClass,
        tripleTDesbloqueado: Boolean? = null,
        RanaDiosDesbloqueado: Boolean? = null,
        JOJOPearlDesbloqueado: Boolean? = null
    ) {
        try {
            val lista = cargarDesdeJson().toMutableList()
            val index = lista.indexOfFirst { it.nombre.equals(jugador.nombre, ignoreCase = true) }
            if (index != -1) {
                val actual = lista[index]
                val mejorRonda = maxOf(actual.rondaMaxima, jugador.rondaMaxima)
                jugador.rondaMaxima = mejorRonda
                val desbloqueadoFinal = tripleTDesbloqueado
                    ?: (actual.tripleTDesbloqueado || jugador is TripleT)
                val desbloqueadoFinal2 = RanaDiosDesbloqueado
                    ?: (actual.RanaDiosDesbloqueado || jugador is RanaDios)
                val desbloqueadoFinal3 = JOJOPearlDesbloqueado
                    ?: (actual.JOJOPearlDesbloqueado || jugador is JOJOPearl)

                lista[index] = actual.copy(
                    rol = jugador.rol,
                    nivel = jugador.nivel,
                    oro = jugador.oro,
                    dano = jugador.dano,
                    vidaMaxima = jugador.vidaMaxima,
                    rondaMaxima = mejorRonda,
                    pociones = jugador.pociones,
                    tripleTDesbloqueado = desbloqueadoFinal,
                    RanaDiosDesbloqueado = desbloqueadoFinal2,
                    JOJOPearlDesbloqueado = desbloqueadoFinal3,
                    pocionVeneno = jugador.pocionVeneno
                )
                guardarTodo(lista)
            }
        } catch (e: Exception) {
            ultimoError = "Fallo al actualizar las stats de ${jugador.nombre}: ${e.message}"
            println("ERROR: $ultimoError")
        }
    }

    // Guarda en los dos formatos a la vez
    private fun guardarTodo(lista: List<UsuarioGuardado>): Boolean {
        return try {
            if (!carpetaDatos.exists()) {
                carpetaDatos.mkdirs()
            }

            archivoJson.writeText(gson.toJson(lista))

            val lineasCsv = mutableListOf(
                "nombre;password;rol;nivel;oro;dano;vidaMaxima;rondaMaxima;pociones;tripleTDesbloqueado;RanaDiosDesbloqueado;JOJOPearlDesbloqueado;pocionVeneno"
            )
            for (u in lista) {
                lineasCsv.add(
                    "${u.nombre};${u.password};${u.rol};${u.nivel};${u.oro};${u.dano};${u.vidaMaxima};${u.rondaMaxima};${u.pociones};${u.tripleTDesbloqueado};${u.RanaDiosDesbloqueado};${u.JOJOPearlDesbloqueado};${u.pocionVeneno}"
                )
            }
            archivoCsv.writeText(lineasCsv.joinToString("\n"))
            ultimoError = null
            true
        } catch (e: IOException) {
            ultimoError = "No se a podido escribir en los archivos de guardado: ${e.message}"
            println("ERROR: $ultimoError")
            false
        } catch (e: SecurityException) {
            ultimoError = "No tienes permisos para guardar la partida: ${e.message}"
            println("ERROR: $ultimoError")
            false
        }
    }

    // Lee los usuarios desde JSON y utilizo csv si no
    fun cargarDesdeJson(): List<UsuarioGuardado> {
        if (!archivoJson.exists()) {
            println("${archivoJson.path} no existe cargo el csv de respaldo")
            return cargarDesdeCsv()
        }

        return try {
            val texto = archivoJson.readText()
            if (texto.isNotBlank()) {
                val tipo = object : TypeToken<List<UsuarioGuardado>>() {}.type
                gson.fromJson<List<UsuarioGuardado>>(texto, tipo) ?: emptyList()
            } else {
                cargarDesdeCsv()
            }
        } catch (e: JsonSyntaxException) {
            ultimoError = "El archivo usuarios.json esta corrupto o mal escrito, cargando desde csv"
            println("Error $ultimoError (${e.message})")
            cargarDesdeCsv()
        } catch (e: IOException) {
            ultimoError = "No se a podido leer el usuarios.json: ${e.message}"
            println("Error $ultimoError")
            cargarDesdeCsv()
        } catch (e: Exception) {
            ultimoError = "Fallo raro leyendo el json: ${e.message}"
            println("Error $ultimoError")
            emptyList()
        }
    }

    fun cargarDesdeCsv(): List<UsuarioGuardado> {
        if (!archivoCsv.exists()) {
            println("AVISO: ${archivoCsv.path} tampoco existe, devuelvo lista vacia")
            return emptyList()
        }

        return try {
            archivoCsv.readLines()
                .drop(1)
                .filter { it.isNotBlank() }
                .mapNotNull { linea ->
                    try {
                        val partes = linea.split(";")
                        if (partes.size >= 9) {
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
                                tripleTDesbloqueado = partes.getOrNull(9)?.toBooleanStrictOrNull() ?: (partes[2] == "Triple T"),
                                RanaDiosDesbloqueado = partes.getOrNull(10)?.toBooleanStrictOrNull() ?: (partes[2] == "Rana dios"),
                                JOJOPearlDesbloqueado = partes.getOrNull(11)?.toBooleanStrictOrNull() ?: (partes[2] == "JOJO Pearl"),
                                pocionVeneno = partes.getOrNull(12)?.toBooleanStrictOrNull() ?: false
                            )
                        } else {
                            println("AVISO: linea mal puesta en el csv: $linea")
                            null
                        }
                    } catch (e: Exception) {
                        println("fallo leyendo linea del csv '$linea': ${e.message}")
                        null
                    }
                }
        } catch (e: IOException) {
            ultimoError = "No se a podido leer el usuarios.csv: ${e.message}"
            println("$ultimoError")
            emptyList()
        }
    }

    // paso los datos del json a un csv aparte para la conversion de formatos
    fun convertirJsonACsv(rutaSalidaCsv: String = "datos/exportacion_usuarios.csv"): Boolean {
        return try {
            if (!archivoJson.exists()) {
                ultimoError = "No existe ${archivoJson.path} para pasarlo a csv"
                println("$ultimoError")
                return false
            }
//lee er archivo json para luego convertirlo en csv
            val textoJson = archivoJson.readText()
            if (textoJson.isBlank()) {
                ultimoError = "El archivo ${archivoJson.path} esta vacio"
                println("$ultimoError")
                return false
            }

            val tipo = object : TypeToken<List<UsuarioGuardado>>() {}.type
            val listaUsuarios: List<UsuarioGuardado> = gson.fromJson(textoJson, tipo) ?: emptyList()

            val lineasCsv = mutableListOf(
                "nombre;password;rol;nivel;oro;dano;vidaMaxima;rondaMaxima;pociones;tripleTDesbloqueado;RanaDiosDesbloqueado;JOJOPearlDesbloqueado;pocionVeneno"
            )
            for (u in listaUsuarios) {
                lineasCsv.add(
                    "${u.nombre};${u.password};${u.rol};${u.nivel};${u.oro};${u.dano};${u.vidaMaxima};${u.rondaMaxima};${u.pociones};${u.tripleTDesbloqueado};${u.RanaDiosDesbloqueado};${u.JOJOPearlDesbloqueado};${u.pocionVeneno}"
                )
            }

            val archivoDestino = File(rutaSalidaCsv)
            archivoDestino.parentFile?.mkdirs()
            archivoDestino.writeText(lineasCsv.joinToString("\n"))

            println("Conversion de JSON a Csv echa en: ${archivoDestino.path}")
            true
        } catch (e: JsonSyntaxException) {
            ultimoError = "No se puede convertir porque el json esta mal${e.message}"
            println("Eror $ultimoError")
            false
        } catch (e: IOException) {
            ultimoError = "Fallo al escribir el csv exportado${e.message}"
            println("ERROR CONVERSION: $ultimoError")
            false
        } catch (e: Exception) {
            ultimoError = "Error raro convirtiendo json a csv${e.message}"
            println("Error $ultimoError")
            false
        }
    }
}