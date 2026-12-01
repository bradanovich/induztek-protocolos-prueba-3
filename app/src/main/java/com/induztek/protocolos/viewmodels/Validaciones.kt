package com.induztek.protocolos.viewmodels

/** reglas del formularia **/


object Validaciones {  // crea un objeto único Validaciones


    private const val LETRA = "[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]"
    // expresión regular para letras


    private val SOLO_LETRAS_Y_ESPACIOS = Regex("^$LETRA+( $LETRA+)*$")
    // expresión regular para letras y espacios

    fun esSoloLetras(valor: String): Boolean = SOLO_LETRAS_Y_ESPACIOS.matches(valor) //


    // VALIDACIONES DEL FORMULARIO DE PRUEBAS
    // La pantalla PruebaFormScreen llama a estas funciones antes de guardar.
    fun validarTipoEquipo(tipo: String): String? =
        if (tipo.isBlank()) "Seleccione un tipo de equipo" else null // si está vacío devuelve un mensaje de error

    fun validarCodigoEquipo(codigo: String): String? =
        if (codigo.isBlank()) "El código es obligatorio" else null

    fun validarCliente(cliente: String): String? =
        if (cliente.isBlank()) "Debe seleccionar una empresa" else null


    fun validarMedicion(valor: String, numeroMedicion: Int): String? {
        if (valor.isBlank()) return "La medición $numeroMedicion es obligatoria"

        val numero = valor.replace(",", ".").toDoubleOrNull()
        return if (numero == null) "La medición $numeroMedicion debe ser un valor numérico" else null
    }

    fun textoAMedicion(valor: String): Double = valor.replace(",", ".").trim().toDouble()
                                                    // reemplaza las comas por puntos y devuelve un Double// reemplaza las comas por puntos y devuelve un Double
}
