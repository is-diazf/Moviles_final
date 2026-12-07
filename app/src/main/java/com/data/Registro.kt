
package com.data

data class Registro(
    val id: Long = 0,
    val acceso: String,
    val clasificacion: String,
    val rangoEtario: String,
    val tipoCompania: String,
    val comprasOtraTienda: Boolean,
    val fecha: String,
    val hora: String,
    val observador: String
)
