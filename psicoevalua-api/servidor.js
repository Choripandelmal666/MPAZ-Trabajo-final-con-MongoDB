const express = require("express");
const cors = require("cors");
const { MongoClient, ObjectId } = require("mongodb");
const { mongoUrl } = require("./config");

const app = express();
app.use(cors());
app.use(express.json());

const opciones = [
  { texto: "Casi nunca", puntos: 0 },
  { texto: "A veces", puntos: 1 },
  { texto: "Casi siempre", puntos: 2 }
];

function pregunta(texto) {
  return { texto, opciones };
}

function codigoNuevo() {
  return String(Math.floor(1000 + Math.random() * 9000));
}

function ahora() {
  return new Date().toLocaleString("es-CL", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
    hour12: false
  });
}

async function iniciar() {
  const cliente = new MongoClient(mongoUrl);
  await cliente.connect();
  const db = cliente.db("psicoevalua");
  const usuarios = db.collection("usuarios");
  const materiales = db.collection("materiales");
  const aplicaciones = db.collection("aplicaciones");

  if ((await usuarios.countDocuments()) === 0) {
    await usuarios.insertOne({ usuario: "psicologo", contrasena: "1234" });
  }

  if ((await materiales.countDocuments()) === 0) {
    await materiales.insertMany([
      {
        nombre: "Hábitos de estudio (simulado)",
        preguntas: [
          pregunta("¿Organizas tus útiles antes de empezar a estudiar?"),
          pregunta("¿Terminas las tareas el día en que te las piden?"),
          pregunta("¿Estudias en un lugar tranquilo?"),
          pregunta("¿Repasas lo visto en clases?")
        ]
      },
      {
        nombre: "Atención en clases (simulado)",
        preguntas: [
          pregunta("¿Logras mantener la concentración cuando el profesor explica la materia?"),
          pregunta("¿Te distraes con facilidad por ruidos o movimientos dentro de la sala?"),
          pregunta("¿Tomas apuntes de los puntos importantes sin quedarte atrás?"),
          pregunta("¿Logras terminar una actividad en clase sin dejarla a medias?")
        ]
      }
    ]);
  }

  app.post("/ingresar", async (req, res) => {
    const usuario = String(req.body.usuario || "").trim();
    const contrasena = String(req.body.contrasena || "");
    const encontrado = await usuarios.findOne({ usuario, contrasena });
    if (!encontrado) {
      res.status(401).json({ error: "Usuario o contraseña incorrectos." });
      return;
    }
    res.json({ id: encontrado._id.toString(), usuario: encontrado.usuario });
  });

  app.get("/materiales", async (_req, res) => {
    const lista = await materiales.find().toArray();
    res.json(lista.map((item) => ({
      id: item._id.toString(),
      nombre: item.nombre,
      preguntas: item.preguntas
    })));
  });

  app.post("/materiales", async (req, res) => {
    const nombre = String(req.body.nombre || "").trim();
    if (!nombre) {
      res.status(400).json({ error: "Escribe un nombre." });
      return;
    }
    const repetido = await materiales.findOne({
      nombre: { $regex: `^${nombre}$`, $options: "i" }
    });
    if (repetido) {
      res.status(400).json({ error: "Ese nombre ya existe." });
      return;
    }
    const creado = await materiales.insertOne({
      nombre,
      preguntas: [pregunta("Escribe aquí la pregunta")]
    });
    res.json({ id: creado.insertedId.toString() });
  });

  app.put("/materiales/:id", async (req, res) => {
    const nombre = String(req.body.nombre || "").trim();
    const actual = await materiales.findOne({ _id: new ObjectId(req.params.id) });
    if (!actual || !nombre) {
      res.status(400).json({ error: "No se pudo guardar el nombre." });
      return;
    }
    await materiales.updateOne({ _id: actual._id }, { $set: { nombre } });
    await aplicaciones.updateMany(
        { instrumento: actual.nombre },
        { $set: { instrumento: nombre } }
    );
    res.json({ ok: true });
  });

  app.put("/materiales/:id/preguntas/:indice", async (req, res) => {
    const texto = String(req.body.texto || "").trim();
    const indice = Number(req.params.indice);
    const actual = await materiales.findOne({ _id: new ObjectId(req.params.id) });
    if (!actual || !texto || !actual.preguntas[indice]) {
      res.status(400).json({ error: "No se pudo guardar la pregunta." });
      return;
    }
    actual.preguntas[indice].texto = texto;
    await materiales.updateOne(
        { _id: actual._id },
        { $set: { preguntas: actual.preguntas } }
    );
    res.json({ ok: true });
  });

  app.post("/materiales/:id/preguntas", async (req, res) => {
    const actual = await materiales.findOne({ _id: new ObjectId(req.params.id) });
    if (!actual) {
      res.status(404).json({ error: "No existe ese material." });
      return;
    }
    actual.preguntas.push(pregunta("Escribe aquí la pregunta"));
    await materiales.updateOne(
        { _id: actual._id },
        { $set: { preguntas: actual.preguntas } }
    );
    res.json({ ok: true });
  });

  app.get("/aplicaciones", async (_req, res) => {
    const lista = await aplicaciones.find().sort({ _id: -1 }).toArray();
    res.json(lista.map((item) => ({ ...item, id: item._id.toString(), _id: undefined })));
  });

  app.get("/aplicaciones/:codigo", async (req, res) => {
    const item = await aplicaciones.findOne({ codigo: req.params.codigo });
    if (!item) {
      res.status(404).json({ error: "Ese código no existe." });
      return;
    }
    res.json({ ...item, id: item._id.toString(), _id: undefined });
  });

  app.post("/aplicaciones", async (req, res) => {
    let codigo = codigoNuevo();
    while (await aplicaciones.findOne({ codigo })) codigo = codigoNuevo();
    await aplicaciones.insertOne({
      codigo,
      estudiante: String(req.body.estudiante || "").trim(),
      curso: String(req.body.curso || "").trim(),
      instrumento: String(req.body.instrumento || "").trim(),
      estado: "pendiente",
      respuestas: "",
      fechaInicio: "",
      fechaTermino: "",
      puntaje: "",
      observacion: ""
    });
    res.json({ codigo });
  });

  app.post("/aplicaciones/:codigo/empezar", async (req, res) => {
    const resultado = await aplicaciones.updateOne(
        { codigo: req.params.codigo, estado: "pendiente" },
        { $set: { estado: "en desarrollo", fechaInicio: ahora() } }
    );
    res.json({ ok: resultado.modifiedCount === 1 });
  });

  app.post("/aplicaciones/:codigo/enviar", async (req, res) => {
    const resultado = await aplicaciones.updateOne(
        { codigo: req.params.codigo, estado: "en desarrollo" },
        {
          $set: {
            estado: "finalizada",
            respuestas: String(req.body.respuestas || ""),
            puntaje: String(req.body.puntaje || ""),
            fechaTermino: ahora()
          }
        }
    );
    res.json({ ok: resultado.modifiedCount === 1 });
  });

  app.post("/aplicaciones/:codigo/observacion", async (req, res) => {
    const resultado = await aplicaciones.updateOne(
        { codigo: req.params.codigo, estado: "finalizada" },
        { $set: { estado: "revisada", observacion: String(req.body.observacion || "").trim() } }
    );
    res.json({ ok: resultado.modifiedCount === 1 });
  });

  app.listen(3000, "0.0.0.0", () => {
    console.log("Puente listo en http://localhost:3000");
  });
}

iniciar().catch((error) => {
  console.error("No se pudo conectar con Mongo.");
  console.error(error);
  process.exit(1);
});