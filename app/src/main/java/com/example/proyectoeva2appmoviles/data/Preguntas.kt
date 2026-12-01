package com.example.proyectoeva2appmoviles.data

data class Opcion(val texto: String, val puntos: Int)

data class Pregunta(val texto: String, val opciones: List<Opcion>)

