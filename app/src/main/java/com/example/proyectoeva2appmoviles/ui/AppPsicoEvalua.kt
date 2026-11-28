package com.example.proyectoeva2appmoviles.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.proyectoeva2appmoviles.data.Aplicacion
import com.example.proyectoeva2appmoviles.data.MemoriaAplicaciones
import com.example.proyectoeva2appmoviles.data.Usuario
import com.example.proyectoeva2appmoviles.data.Material
import com.example.proyectoeva2appmoviles.ui.theme.Blanco
import com.example.proyectoeva2appmoviles.ui.theme.Borde
import com.example.proyectoeva2appmoviles.ui.theme.Fondo
import com.example.proyectoeva2appmoviles.ui.theme.PillPendienteFondo
import com.example.proyectoeva2appmoviles.ui.theme.PillPendienteTexto
import com.example.proyectoeva2appmoviles.ui.theme.PillProcesoFondo
import com.example.proyectoeva2appmoviles.ui.theme.PillProcesoTexto
import com.example.proyectoeva2appmoviles.ui.theme.Texto
import com.example.proyectoeva2appmoviles.ui.theme.TextoSuave
import com.example.proyectoeva2appmoviles.ui.theme.Verde
import com.example.proyectoeva2appmoviles.ui.theme.VerdeSuave
import androidx.activity.compose.BackHandler
import com.example.proyectoeva2appmoviles.data.MemoriaMateriales
import com.example.proyectoeva2appmoviles.data.Puente

private val FormaTarjeta = RoundedCornerShape(16.dp)
private val FormaBoton = RoundedCornerShape(14.dp)
private val cursos = listOf(
    "Primero Básico",
    "Segundo Básico",
    "Tercero Básico",
    "Cuarto Básico"
)

private sealed class Pantalla {
    data object Inicio : Pantalla()
    data object Login : Pantalla()
    data object Lista : Pantalla()
    data object Nueva : Pantalla()
    data class Detalle(val codigo: String) : Pantalla()
    data object Ingreso : Pantalla()
    data class Preguntas(val codigo: String) : Pantalla()
    data object Enviado : Pantalla()

    data object Materiales : Pantalla()
    data class EditarMaterial(val id: String) : Pantalla()
}

@Composable
fun AppPsicoEvalua() {
    val puente = remember { Puente() }
    val memoria = remember { MemoriaAplicaciones(puente) }
    val materiales = remember { MemoriaMateriales(puente) }
    var sesion by remember { mutableStateOf<Usuario?>(null) }
    var pantalla by remember { mutableStateOf<Pantalla>(Pantalla.Inicio) }

    BackHandler(enabled = pantalla !is Pantalla.Inicio) {
        pantalla = when (pantalla) {
            Pantalla.Login, Pantalla.Ingreso, Pantalla.Enviado -> Pantalla.Inicio
            Pantalla.Lista -> {
                sesion = null
                Pantalla.Inicio
            }
            Pantalla.Nueva, Pantalla.Materiales -> Pantalla.Lista
            is Pantalla.Detalle -> Pantalla.Lista
            is Pantalla.EditarMaterial -> Pantalla.Materiales
            is Pantalla.Preguntas -> Pantalla.Ingreso
            Pantalla.Inicio -> Pantalla.Inicio
        }
    }


    Scaffold(containerColor = Fondo) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (val actual = pantalla) {
                Pantalla.Inicio -> PantallaInicio(
                    onPsicologo = { pantalla = Pantalla.Login },
                    onEstudiante = { pantalla = Pantalla.Ingreso }
                )
                Pantalla.Login -> PantallaLogin(
                    puente = puente,
                    onEntrar = {
                        sesion = it
                        pantalla = Pantalla.Lista
                    },
                    onVolver = { pantalla = Pantalla.Inicio }
                )
                Pantalla.Lista -> {
                    if (sesion == null) {
                        pantalla = Pantalla.Login
                    } else {
                        PantallaLista(
                            base = memoria,
                            usuario = sesion?.usuario ?: "",
                            onNueva = { pantalla = Pantalla.Nueva },
                            onMateriales = { pantalla = Pantalla.Materiales },
                            onAbrir = { pantalla = Pantalla.Detalle(it) },
                            onVolver = {
                                sesion = null
                                pantalla = Pantalla.Inicio
                            }
                        )
                    }
                }
                Pantalla.Nueva -> {
                    if (sesion == null) {
                        pantalla = Pantalla.Login
                    } else {
                        PantallaNueva(
                            base = memoria,
                            materiales = materiales,
                            onVolver = { pantalla = Pantalla.Lista }
                        )
                    }
                }
                is Pantalla.Detalle -> {
                    if (sesion == null) {
                        pantalla = Pantalla.Login
                    } else {
                        PantallaDetalle(
                            base = memoria,
                            codigo = actual.codigo,
                            usuario = sesion?.usuario ?: "",
                            onVolver = { pantalla = Pantalla.Lista }
                        )
                    }
                }
                Pantalla.Materiales -> {
                    if (sesion == null) {
                        pantalla = Pantalla.Login
                    } else {
                        PantallaMateriales(
                            materiales = materiales,
                            onAbrir = { pantalla = Pantalla.EditarMaterial(it) },
                            onVolver = { pantalla = Pantalla.Lista }
                        )
                    }
                }
                is Pantalla.EditarMaterial -> {
                    if (sesion == null) {
                        pantalla = Pantalla.Login
                    } else {
                        PantallaEditarMaterial(
                            base = memoria,
                            materiales = materiales,
                            id = actual.id,
                            onVolver = { pantalla = Pantalla.Materiales }
                        )
                    }
                }
                Pantalla.Ingreso -> PantallaIngreso(
                    base = memoria,
                    onEntrar = { pantalla = Pantalla.Preguntas(it) },
                    onVolver = { pantalla = Pantalla.Inicio }
                )
                is Pantalla.Preguntas -> PantallaPreguntas(
                    base = memoria,
                    materiales = materiales,
                    codigo = actual.codigo,
                    onEnviado = { pantalla = Pantalla.Enviado }
                )
                Pantalla.Enviado -> PantallaEnviado(
                    onVolver = { pantalla = Pantalla.Inicio }
                )
            }
        }
    }
}

@Composable
private fun Marca() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Verde),
            contentAlignment = Alignment.Center
        ) {
            Text("M", color = Blanco, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text("MPAZ PsicoEvalúa", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    }
}

@Composable
private fun Barra(titulo: String, onVolver: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            "←",
            color = Texto,
            fontSize = 22.sp,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onVolver)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
        Text(
            titulo,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            color = Texto,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(28.dp))
    }
}

@Composable
private fun Etiqueta(texto: String) {
    Text(
        texto.uppercase(),
        color = TextoSuave,
        fontSize = 12.sp,
        letterSpacing = 1.sp,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun BotonVerde(texto: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = FormaBoton,
        colors = ButtonDefaults.buttonColors(containerColor = Verde, contentColor = Blanco)
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BotonBlanco(texto: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(FormaBoton)
            .border(1.dp, Borde, FormaBoton)
            .background(Blanco)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = Texto, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Pastilla(estado: String) {
    val (fondo, tinta) = when (estado) {
        "pendiente" -> PillPendienteFondo to PillPendienteTexto
        "en desarrollo" -> PillProcesoFondo to PillProcesoTexto
        else -> VerdeSuave to Verde
    }
    val nombre = when (estado) {
        "pendiente" -> "Pendiente"
        "en desarrollo" -> "En desarrollo"
        "finalizada" -> "Finalizada"
        else -> "Revisada"
    }
    Text(
        nombre,
        color = tinta,
        fontSize = 12.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun PantallaInicio(onPsicologo: () -> Unit, onEstudiante: () -> Unit) {
    Marca()
    Spacer(modifier = Modifier.height(18.dp))
    Etiqueta("Bienvenida y bienvenido")
    Text("¿Cómo quieres ingresar?", color = Texto, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
    Text("Selecciona una opción para comenzar la demostración.", color = TextoSuave)
    TarjetaOpcion("Soy psicólogo", "Revisar aplicaciones", onPsicologo)
    TarjetaOpcion("Soy estudiante", "Ingresar con un código", onEstudiante)
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        "Esta demostración no solicita datos personales.",
        color = TextoSuave,
        fontSize = 12.sp,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun PantallaLogin(
    puente: Puente,
    onEntrar: (Usuario) -> Unit,
    onVolver: () -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }

    Barra("Ingreso del psicólogo", onVolver)
    Etiqueta("Cuenta profesional")
    Text("Inicia sesión", color = Texto, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    Text("La cuenta se comprueba en la base de datos.", color = TextoSuave)
    OutlinedTextField(
        value = usuario,
        onValueChange = { usuario = it },
        label = { Text("Usuario") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = FormaTarjeta
    )
    OutlinedTextField(
        value = contrasena,
        onValueChange = { contrasena = it },
        label = { Text("Contraseña") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        shape = FormaTarjeta
    )
    BotonVerde("Entrar") {
        val encontrado = puente.ingresar(usuario, contrasena)
        if (encontrado == null) {
            aviso = "Usuario o contraseña incorrectos."
        } else {
            onEntrar(encontrado)
        }
    }
    if (aviso.isNotEmpty()) Text(aviso, color = Texto)
    Text("Cuenta de prueba: psicologo / 1234", color = TextoSuave, fontSize = 13.sp)
}

@Composable
private fun TarjetaOpcion(titulo: String, detalle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .border(1.dp, Borde, FormaTarjeta)
            .background(Blanco)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(detalle, color = TextoSuave, fontSize = 13.sp)
        }
        Text("›", color = TextoSuave, fontSize = 22.sp)
    }
}

@Composable
private fun PantallaLista(
    base: MemoriaAplicaciones,
    usuario: String,
    onNueva: () -> Unit,
    onMateriales: () -> Unit,
    onAbrir: (String) -> Unit,
    onVolver: () -> Unit
) {

    val lista = base.listar()
    Barra("Aplicaciones", onVolver)
    Etiqueta("Psicólogo PIE · $usuario")
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("Aplicaciones recientes", color = Texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(
            lista.size.toString(),
            color = Verde,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(CircleShape)
                .background(VerdeSuave)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
    BotonVerde("+   Nueva aplicación", onClick = onNueva)
    BotonBlanco("Materiales", onClick = onMateriales)
    if (lista.isEmpty()) {
        Text("Todavía no hay aplicaciones.", color = TextoSuave)
    }
    lista.forEach { aplicacion ->
        FilaAplicacion(aplicacion, onClick = { onAbrir(aplicacion.codigo) })
    }
}

@Composable
private fun FilaAplicacion(aplicacion: Aplicacion, onClick: () -> Unit) {
    val corto = aplicacion.instrumento.removeSuffix(" (simulado)")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .border(1.dp, Borde, FormaTarjeta)
            .background(Blanco)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(VerdeSuave),
            contentAlignment = Alignment.Center
        ) {
            Text(aplicacion.estudiante.take(3), color = Verde, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(aplicacion.estudiante, color = Texto, fontWeight = FontWeight.SemiBold)
            Text(corto, color = TextoSuave, fontSize = 13.sp)
        }
        Pastilla(aplicacion.estado)
        Spacer(modifier = Modifier.width(6.dp))
        Text("›", color = TextoSuave, fontSize = 20.sp)
    }
}

@Composable
private fun PantallaNueva(
    base: MemoriaAplicaciones, materiales: MemoriaMateriales, onVolver: () -> Unit) {
    var estudiante by remember { mutableStateOf("") }
    var curso by remember { mutableStateOf(cursos.first()) }
    var codigo by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf("") }
    var materialId by remember { mutableStateOf(materiales.listar().firstOrNull()?.id) }

    Barra("Nueva aplicación", onVolver)
    Etiqueta("Aplicación simulada")
    Text("Configura la actividad", color = Texto, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("Completa los datos ficticios antes de generar el código.", color = TextoSuave)
    SelectorMaterial(
        materiales = materiales.listar(),
        elegidoId = materialId,
        onElegir = { materialId = it }
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SelectorCurso(
            curso = curso,
            onElegir = { curso = it },
            modifier = Modifier.weight(1f)
        )
        Campo(
            "Identificador",
            estudiante,
            { estudiante = it },
            Modifier.weight(1f)
        )
    }
    if (codigo == null) {
        BotonVerde(
            "Generar código",
            onClick = {
                if (estudiante.isBlank()) {
                    aviso = "Escribe el identificador."
                    return@BotonVerde
                }
                val material = materialId?.let { materiales.buscar(it) }
                if (material == null || material.preguntas.isEmpty()) {
                    aviso = "Elige un material con preguntas."
                    return@BotonVerde
                }
                val nuevo = base.crear(estudiante.trim(), curso.trim(), material.nombre)
                if (nuevo == null) {
                    aviso = "No se pudo crear la aplicación."
                } else {
                    codigo = nuevo
                    aviso = ""
                }
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FormaTarjeta)
                .background(VerdeSuave)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Código temporal generado", color = TextoSuave)
            Text(codigo!!, color = Texto, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Text("Compártelo solo con el estudiante.", color = TextoSuave, fontSize = 13.sp)
        }
        BotonBlanco("Volver a aplicaciones", onVolver)
    }
    if (aviso.isNotEmpty()) Text(aviso, color = Texto)
}

@Composable
private fun CajaDato(titulo: String, valor: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .border(1.dp, Borde, FormaTarjeta)
            .background(Blanco)
            .padding(14.dp)
    ) {
        Text(titulo, color = TextoSuave, fontSize = 12.sp)
        Text(valor, color = Texto, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorCurso(curso: String, onElegir: (String) -> Unit, modifier: Modifier) {
    var abierto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = abierto,
        onExpandedChange = { abierto = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = curso,
            onValueChange = {},
            readOnly = true,
            label = { Text("Curso") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            shape = FormaTarjeta
        )
        ExposedDropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false }
        ) {
            cursos.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onElegir(opcion)
                        abierto = false
                    }
                )
            }
        }
    }
}

@Composable
private fun Campo(titulo: String, valor: String, onChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(titulo) },
        modifier = modifier,
        singleLine = true,
        shape = FormaTarjeta
    )
}

@Composable
private fun PantallaDetalle(
    base: MemoriaAplicaciones,
    codigo: String,
    usuario: String,
    onVolver: () -> Unit
) {
    var aplicacion by remember { mutableStateOf(base.buscar(codigo)) }
    var observacion by remember(aplicacion?.codigo) { mutableStateOf(aplicacion?.observacion ?: "") }
    var aviso by remember { mutableStateOf("") }
    val actual = aplicacion

    Barra("Detalle", onVolver)
    if (actual == null) {
        Text("No se encontró esa aplicación.", color = TextoSuave)
    } else {
        CajaDato("Usuario responsable", usuario)
        CajaDato("Estudiante", "${actual.estudiante} · ${actual.curso}")
        CajaDato("Instrumento", actual.instrumento)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Código ${actual.codigo}", color = Texto, fontWeight = FontWeight.Medium)
            Pastilla(actual.estado)
        }
        if (actual.fechaInicio.isNotBlank()) CajaDato("Inicio", actual.fechaInicio)
        if (actual.fechaTermino.isNotBlank()) CajaDato("Término", actual.fechaTermino)
        when (actual.estado) {
            "pendiente" -> Text("El estudiante todavía no empieza.", color = TextoSuave)
            "en desarrollo" -> Text("El estudiante está respondiendo.", color = TextoSuave)
            else -> {
                CajaDato("Respuestas", if (actual.respuestas.isBlank()) "Sin respuestas." else actual.respuestas)
                Text(
                    "Puntaje de prueba: ${actual.puntaje}. No es un diagnóstico.",
                    color = Texto,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (actual.estado == "finalizada") {
            OutlinedTextField(
                value = observacion,
                onValueChange = { observacion = it },
                label = { Text("Observación") },
                modifier = Modifier.fillMaxWidth(),
                shape = FormaTarjeta
            )
            BotonVerde("Guardar") {
                if (observacion.isBlank()) {
                    aviso = "Escribe una observación."
                    return@BotonVerde
                }
                val ok = base.guardarObservacion(actual.codigo, observacion.trim())
                if (ok) {
                    aplicacion = base.buscar(actual.codigo)
                    aviso = "Quedó revisada."
                } else {
                    aviso = "No se pudo guardar."
                }
            }
        }
        if (actual.estado == "revisada" && actual.observacion.isNotBlank()) {
            CajaDato("Observación", actual.observacion)
        }
    }
    if (aviso.isNotEmpty()) Text(aviso, color = Verde, fontWeight = FontWeight.Medium)
}

@Composable
private fun PantallaIngreso(
    base: MemoriaAplicaciones,
    onEntrar: (String) -> Unit,
    onVolver: () -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }

    Barra("Ingreso", onVolver)
    Etiqueta("Estudiante")
    Text("Ingresa con un código", color = Texto, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    Text("Escribe el código que te entregó el psicólogo.", color = TextoSuave)
    OutlinedTextField(
        value = codigo,
        onValueChange = { codigo = it },
        label = { Text("Código") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = FormaTarjeta
    )
    BotonVerde("Entrar") {
        val encontrada = base.buscar(codigo)
        when {
            encontrada == null -> aviso = "Ese código no existe."
            encontrada.estado == "finalizada" || encontrada.estado == "revisada" ->
                aviso = "Este código ya fue respondido."
            encontrada.estado == "pendiente" || encontrada.estado == "en desarrollo" ->
                onEntrar(encontrada.codigo)
        }
    }
    if (aviso.isNotEmpty()) Text(aviso, color = Texto)
}

@Composable
private fun PantallaPreguntas(
    base: MemoriaAplicaciones,
    materiales: MemoriaMateriales,
    codigo: String,
    onEnviado: () -> Unit
) {
    var indice by remember { mutableIntStateOf(0) }
    var puntos by remember { mutableIntStateOf(0) }
    var respuestas by remember { mutableStateOf(listOf<String>()) }
    val aplicacion = base.buscar(codigo)
    val material = aplicacion?.let { materiales.buscarPorNombre(it.instrumento) }
    val preguntas = material?.preguntas.orEmpty()

    LaunchedEffect(codigo) {
        val actual = base.buscar(codigo)
        if (actual?.estado == "pendiente") {
            base.empezar(codigo)
        }
    }

    if (preguntas.isEmpty()) {
        Text("Este material no tiene preguntas.", color = TextoSuave)
        return
    }

    val pregunta = preguntas[indice]
    Etiqueta(material?.nombre ?: "Material")
    Text("Pregunta ${indice + 1} de ${preguntas.size}", color = TextoSuave)
    Text(pregunta.texto, color = Texto, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
    if (indice == 0) {
        Text("Responde según lo que haces en clases. No hay respuestas buenas ni malas.", color = TextoSuave)
    }
    pregunta.opciones.forEach { opcion ->
        TarjetaOpcion(opcion.texto, "") {
            val nuevas = respuestas + "${indice + 1}. ${opcion.texto}"
            val total = puntos + opcion.puntos
            if (indice == preguntas.lastIndex) {
                base.enviar(codigo, nuevas.joinToString("\n"), total.toString())
                onEnviado()
            } else {
                respuestas = nuevas
                puntos = total
                indice += 1
            }
        }
    }
}

@Composable
private fun PantallaEnviado(onVolver: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(VerdeSuave),
            contentAlignment = Alignment.Center
        ) {
            Text("✓", color = Verde, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        }
        Etiqueta("Actividad completada")
        Text("Respuestas enviadas", color = Texto, fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            "Tus respuestas fueron guardadas. Ya puedes devolver el teléfono a la persona a cargo.",
            color = TextoSuave,
            textAlign = TextAlign.Center
        )
        Text(
            "Esta pantalla no muestra puntaje, resultado ni diagnóstico.",
            color = TextoSuave,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(FormaTarjeta)
                .border(1.dp, Borde, FormaTarjeta)
                .background(Blanco)
                .padding(16.dp)
        )
        BotonBlanco("Volver al inicio", onVolver)
    }
}

@Composable
private fun PantallaMateriales(
    materiales: MemoriaMateriales,
    onAbrir: (String) -> Unit,
    onVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }
    var lista by remember { mutableStateOf(materiales.listar()) }

    Barra("Materiales", onVolver)
    Text("Crea o modifica un material", color = Texto, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("Estos son los cuestionarios que después se asignan a un estudiante.", color = TextoSuave)
    Campo("Nombre del material", nombre, { nombre = it }, Modifier.fillMaxWidth())
    BotonVerde("Crear material") {
        val id = materiales.crear(nombre)
        if (id == null) {
            aviso = "Escribe un nombre que no esté repetido."
        } else {
            nombre = ""
            aviso = ""
            lista = materiales.listar()
            onAbrir(id)
        }
    }
    if (aviso.isNotEmpty()) Text(aviso, color = Texto)
    lista.forEach { material ->
        FilaMaterial(material.nombre, material.preguntas.size) { onAbrir(material.id) }
    }
}

@Composable
private fun FilaMaterial(nombre: String, cantidad: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaTarjeta)
            .border(1.dp, Borde, FormaTarjeta)
            .background(Blanco)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(nombre, color = Texto, fontWeight = FontWeight.SemiBold)
            Text("$cantidad preguntas", color = TextoSuave, fontSize = 13.sp)
        }
        Text("›", color = TextoSuave, fontSize = 20.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorMaterial(
    materiales: List<Material>,
    elegidoId: String?,
    onElegir: (String) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    val elegido = materiales.find { it.id == elegidoId }?.nombre ?: "Elige un material"
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
        OutlinedTextField(
            value = elegido,
            onValueChange = {},
            readOnly = true,
            label = { Text("Material") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            shape = FormaTarjeta
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            materiales.forEach { material ->
                DropdownMenuItem(
                    text = { Text(material.nombre) },
                    onClick = {
                        onElegir(material.id)
                        abierto = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PantallaEditarMaterial(
    base: MemoriaAplicaciones,
    materiales: MemoriaMateriales,
    id: String,
    onVolver: () -> Unit
) {
    var material by remember { mutableStateOf(materiales.buscar(id)) }
    var nombre by remember(material?.id) { mutableStateOf(material?.nombre ?: "") }
    var aviso by remember { mutableStateOf("") }
    val actual = material

    Barra("Editar material", onVolver)
    if (actual == null) {
        Text("No se encontró ese material.", color = TextoSuave)
        return
    }
    Campo("Nombre", nombre, { nombre = it }, Modifier.fillMaxWidth())
    BotonVerde("Guardar nombre") {
        val anterior = materiales.cambiarNombre(actual.id, nombre)
        if (anterior == null) {
            aviso = "Ese nombre está vacío o repetido."
        } else {
            base.renombrarInstrumento(anterior, nombre.trim())
            material = materiales.buscar(actual.id)
            aviso = "Nombre guardado."
        }
    }
    actual.preguntas.forEachIndexed { indice, pregunta ->
        EditorPregunta(
            numero = indice + 1,
            textoInicial = pregunta.texto,
            onGuardar = { texto ->
                val ok = materiales.cambiarPregunta(actual.id, indice, texto)
                aviso = if (ok) "Pregunta guardada." else "La pregunta no puede quedar vacía."
                material = materiales.buscar(actual.id)
            }
        )
    }
    BotonVerde("Agregar pregunta") {
        materiales.agregarPregunta(actual.id)
        material = materiales.buscar(actual.id)
        aviso = ""
    }
    if (aviso.isNotEmpty()) Text(aviso, color = Verde, fontWeight = FontWeight.Medium)
}

@Composable
private fun EditorPregunta(numero: Int, textoInicial: String, onGuardar: (String) -> Unit) {
    var texto by remember(textoInicial) { mutableStateOf(textoInicial) }
    Campo("Pregunta $numero", texto, { texto = it }, Modifier.fillMaxWidth())
    BotonBlanco("Guardar pregunta $numero") { onGuardar(texto) }
}
