package com.example.proyectoeva2appmoviles.data

class MemoriaAplicaciones(private val puente: Puente) {
    fun crear(estudiante: String, curso: String, instrumento: String): String? {
        return puente.crearAplicacion(estudiante, curso, instrumento)
    }

    fun listar(): List<Aplicacion> = puente.listarAplicaciones()

    fun buscar(codigo: String): Aplicacion? = puente.buscarAplicacion(codigo)

    fun renombrarInstrumento(anterior: String, nuevo: String) {
        if (anterior == nuevo) return
    }

    fun empezar(codigo: String): Boolean = puente.empezar(codigo)

    fun enviar(codigo: String, respuestas: String, puntaje: String): Boolean {
        return puente.enviar(codigo, respuestas, puntaje)
    }

    fun guardarObservacion(codigo: String, observacion: String): Boolean {
        return puente.guardarObservacion(codigo, observacion)
    }
}
