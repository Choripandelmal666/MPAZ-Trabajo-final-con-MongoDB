package com.example.proyectoeva2appmoviles.data

data class Material(
    val id: String,
    val nombre: String,
    val preguntas: List<Pregunta>
)

class MemoriaMateriales(private val puente: Puente) {
    fun listar(): List<Material> = puente.listarMateriales()

    fun buscar(id: String): Material? = listar().find { it.id == id }

    fun buscarPorNombre(nombre: String): Material? = listar().find { it.nombre == nombre }

    fun crear(nombre: String): String? = puente.crearMaterial(nombre)

    fun cambiarNombre(id: String, nombre: String): String? {
        val anterior = buscar(id)?.nombre ?: return null
        return if (puente.cambiarNombre(id, nombre)) anterior else null
    }

    fun cambiarPregunta(id: String, indicePregunta: Int, texto: String): Boolean {
        return puente.cambiarPregunta(id, indicePregunta, texto)
    }

    fun agregarPregunta(id: String): Boolean = puente.agregarPregunta(id)
}
