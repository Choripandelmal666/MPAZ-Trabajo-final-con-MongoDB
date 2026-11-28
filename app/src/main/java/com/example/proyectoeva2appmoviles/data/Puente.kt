package com.example.proyectoeva2appmoviles.data

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

const val URL_PUENTE = "http://192.168.1.42:3000"

class Puente(private val baseUrl: String = URL_PUENTE) {
    private val hilo = Executors.newSingleThreadExecutor()

    fun ingresar(usuario: String, contrasena: String): Usuario? = esperar(null) {
        val respuesta = pedir(
            "POST",
            "/ingresar",
            JSONObject().put("usuario", usuario.trim()).put("contrasena", contrasena)
        )
        if (respuesta.codigo != 200) return@esperar null
        val json = JSONObject(respuesta.cuerpo)
        Usuario(json.getString("id"), json.getString("usuario"), contrasena)
    }

    fun listarMateriales(): List<Material> = esperar(emptyList()) {
        val respuesta = pedir("GET", "/materiales")
        if (respuesta.codigo != 200) return@esperar emptyList()
        val lista = JSONArray(respuesta.cuerpo)
        buildList {
            for (indice in 0 until lista.length()) {
                add(leerMaterial(lista.getJSONObject(indice)))
            }
        }
    }

    fun crearMaterial(nombre: String): String? = esperar(null) {
        val respuesta = pedir("POST", "/materiales", JSONObject().put("nombre", nombre))
        if (respuesta.codigo != 200) return@esperar null
        JSONObject(respuesta.cuerpo).getString("id")
    }

    fun cambiarNombre(id: String, nombre: String): Boolean = esperar(false) {
        pedir("PUT", "/materiales/$id", JSONObject().put("nombre", nombre)).codigo == 200
    }

    fun cambiarPregunta(id: String, indice: Int, texto: String): Boolean = esperar(false) {
        pedir(
            "PUT",
            "/materiales/$id/preguntas/$indice",
            JSONObject().put("texto", texto)
        ).codigo == 200
    }

    fun agregarPregunta(id: String): Boolean = esperar(false) {
        pedir("POST", "/materiales/$id/preguntas").codigo == 200
    }

    fun listarAplicaciones(): List<Aplicacion> = esperar(emptyList()) {
        val respuesta = pedir("GET", "/aplicaciones")
        if (respuesta.codigo != 200) return@esperar emptyList()
        leerAplicaciones(JSONArray(respuesta.cuerpo))
    }

    fun buscarAplicacion(codigo: String): Aplicacion? = esperar(null) {
        val respuesta = pedir("GET", "/aplicaciones/${codigo.trim()}")
        if (respuesta.codigo != 200) return@esperar null
        leerAplicacion(JSONObject(respuesta.cuerpo))
    }

    fun crearAplicacion(estudiante: String, curso: String, instrumento: String): String? = esperar(null) {
        val respuesta = pedir(
            "POST",
            "/aplicaciones",
            JSONObject()
                .put("estudiante", estudiante)
                .put("curso", curso)
                .put("instrumento", instrumento)
        )
        if (respuesta.codigo != 200) return@esperar null
        JSONObject(respuesta.cuerpo).getString("codigo")
    }

    fun empezar(codigo: String): Boolean = esperar(false) {
        val respuesta = pedir("POST", "/aplicaciones/$codigo/empezar")
        respuesta.codigo == 200 && JSONObject(respuesta.cuerpo).optBoolean("ok")
    }

    fun enviar(codigo: String, respuestas: String, puntaje: String): Boolean = esperar(false) {
        val respuesta = pedir(
            "POST",
            "/aplicaciones/$codigo/enviar",
            JSONObject().put("respuestas", respuestas).put("puntaje", puntaje)
        )
        respuesta.codigo == 200 && JSONObject(respuesta.cuerpo).optBoolean("ok")
    }

    fun guardarObservacion(codigo: String, observacion: String): Boolean = esperar(false) {
        val respuesta = pedir(
            "POST",
            "/aplicaciones/$codigo/observacion",
            JSONObject().put("observacion", observacion)
        )
        respuesta.codigo == 200 && JSONObject(respuesta.cuerpo).optBoolean("ok")
    }

    private fun <T> esperar(siFalla: T, bloque: () -> T): T {
        return try {
            hilo.submit(bloque).get()
        } catch (_: Exception) {
            siFalla
        }
    }

    private fun pedir(metodo: String, ruta: String, cuerpo: JSONObject? = null): RespuestaHttp {
        val conexion = (URL(baseUrl + ruta).openConnection() as HttpURLConnection).apply {
            requestMethod = metodo
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Content-Type", "application/json")
            if (cuerpo != null) {
                doOutput = true
                outputStream.use { it.write(cuerpo.toString().toByteArray()) }
            }
        }
        val codigo = conexion.responseCode
        val origen = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
        val texto = origen?.bufferedReader()?.use { it.readText() }.orEmpty()
        conexion.disconnect()
        return RespuestaHttp(codigo, texto)
    }

    private fun leerMaterial(json: JSONObject): Material {
        val preguntasJson = json.getJSONArray("preguntas")
        val preguntas = buildList {
            for (indice in 0 until preguntasJson.length()) {
                val item = preguntasJson.getJSONObject(indice)
                val opcionesJson = item.getJSONArray("opciones")
                val opciones = buildList {
                    for (indiceOpcion in 0 until opcionesJson.length()) {
                        val opcion = opcionesJson.getJSONObject(indiceOpcion)
                        add(Opcion(opcion.getString("texto"), opcion.getInt("puntos")))
                    }
                }
                add(Pregunta(item.getString("texto"), opciones))
            }
        }
        return Material(json.getString("id"), json.getString("nombre"), preguntas)
    }

    private fun leerAplicaciones(lista: JSONArray): List<Aplicacion> {
        return buildList {
            for (indice in 0 until lista.length()) {
                add(leerAplicacion(lista.getJSONObject(indice)))
            }
        }
    }

    private fun leerAplicacion(json: JSONObject): Aplicacion {
        return Aplicacion(
            id = json.optString("id"),
            codigo = json.optString("codigo"),
            estudiante = json.optString("estudiante"),
            curso = json.optString("curso"),
            instrumento = json.optString("instrumento"),
            estado = json.optString("estado"),
            respuestas = json.optString("respuestas"),
            fechaInicio = json.optString("fechaInicio"),
            fechaTermino = json.optString("fechaTermino"),
            puntaje = json.optString("puntaje"),
            observacion = json.optString("observacion")
        )
    }
}

private data class RespuestaHttp(val codigo: Int, val cuerpo: String)
