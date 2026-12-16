let categoriaActiva = "";
let plataformaActiva = "";
let temporizador = null;

function estrellas(valoracion) {
  const caja = el("span", null, "estrella");
  caja.append(icono("estrella"), " " + Number(valoracion).toFixed(1));
  return caja;
}

function portada(v, clase) {
  const caja = el("div", null, clase);
  if (v.imagen) {
    const foto = document.createElement("img");
    foto.src = "/uploads/" + encodeURIComponent(v.imagen);
    foto.alt = v.nombre;
    caja.append(foto);
  } else {
    caja.append(icono("juego"));
  }
  return caja;
}

// ---------- Filtros ----------
function crearChip(texto, grupo, valor, clase, activo) {
  const chip = el("button", texto, "chip " + clase + (activo ? " activo" : ""));
  chip.onclick = () => {
    if (grupo === "categoria") categoriaActiva = valor; else plataformaActiva = valor;
    chip.parentElement.querySelectorAll(".chip").forEach(c => c.classList.remove("activo"));
    chip.classList.add("activo");
    cargarCatalogo();
  };
  return chip;
}

async function cargarFiltros() {
  const categorias = await api("/api/categorias");
  const contCategorias = document.getElementById("chips");
  contCategorias.textContent = "";
  contCategorias.append(crearChip("Todos", "categoria", "", "cat", true));
  for (const c of categorias) contCategorias.append(crearChip(c.nombre, "categoria", String(c.id), "cat", false));

  const todos = await api("/api/videojuegos");
  const plataformas = [];
  for (const v of todos) if (!plataformas.includes(v.plataforma)) plataformas.push(v.plataforma);
  const contPlat = document.getElementById("chips-plataforma");
  contPlat.textContent = "";
  contPlat.append(crearChip("Todas las plataformas", "plataforma", "", "plat", true));
  for (const p of plataformas) contPlat.append(crearChip(p, "plataforma", p, "plat", false));
}

// ---------- Catálogo ----------
async function cargarCatalogo() {
  const parametros = new URLSearchParams({
    q: document.getElementById("buscar").value,
    categoria: categoriaActiva,
    plataforma: plataformaActiva
  });
  const lista = await api("/api/videojuegos?" + parametros.toString());
  const catalogo = document.getElementById("catalogo");
  catalogo.textContent = "";
  if (lista.length === 0) {
    catalogo.append(el("p", "No se encontraron videojuegos.", "vacio"));
    return;
  }
  for (const v of lista) catalogo.append(crearTarjeta(v));
}

function botonAgregar(v) {
  const boton = el("button", null, "btn");
  boton.append(icono("carrito"), " Agregar");
  boton.disabled = v.stock <= 0;
  boton.onclick = (evento) => {
    evento.stopPropagation(); // no abrir la ficha al agregar
    agregarAlCarrito(v.id);
    boton.textContent = "";
    boton.append(icono("check"), " ¡Agregado!");
    setTimeout(() => { boton.textContent = ""; boton.append(icono("carrito"), " Agregar"); }, 900);
  };
  return boton;
}

function crearTarjeta(v) {
  const tarjeta = el("div", null, "tarjeta");
  tarjeta.title = "Ver detalles";
  tarjeta.onclick = () => abrirFicha(v.id);
  const cuerpo = el("div", null, "cuerpo");
  const meta = el("div", null, "meta");
  meta.append(el("span", v.plataforma), estrellas(v.valoracion));
  cuerpo.append(el("span", v.categoria, "etiqueta"), el("h3", v.nombre), meta,
    el("span", colones(v.precio), "precio"),
    el("p", v.stock > 0 ? "Stock: " + v.stock : "Agotado", "stock"), botonAgregar(v));
  tarjeta.append(portada(v, "img"), cuerpo);
  return tarjeta;
}

// ---------- Ficha del juego + recomendaciones (grafo) ----------
async function abrirFicha(id) {
  const modal = document.getElementById("modal");
  try {
    const v = await api("/api/videojuegos/" + encodeURIComponent(id));
    const sugeridos = await api("/api/videojuegos/" + encodeURIComponent(id) + "/recomendaciones");

    modal.textContent = "";
    const caja = el("div", null, "modal-caja");
    const cerrar = el("button", null, "modal-cerrar");
    cerrar.append(icono("cerrar"));
    cerrar.title = "Cerrar";
    cerrar.onclick = cerrarFicha;

    const cuerpo = el("div", null, "modal-cuerpo");
    const meta = el("div", null, "meta");
    meta.append(el("span", v.plataforma), estrellas(v.valoracion), el("span", v.stock > 0 ? "Stock: " + v.stock : "Agotado"));
    const pie = el("div", null, "modal-pie");
    pie.append(el("span", colones(v.precio), "precio"), botonAgregar(v));
    cuerpo.append(el("span", v.categoria, "etiqueta"), el("h2", v.nombre), meta);
    if (v.descripcion) cuerpo.append(el("p", v.descripcion, "desc"));
    cuerpo.append(pie);

    if (sugeridos.length > 0) {
      cuerpo.append(el("p", "Si te gusta " + v.nombre + ", te recomendamos:", "rec-titulo"));
      const lista = el("div", null, "rec-lista");
      for (const s of sugeridos) {
        const rec = el("button", null, "rec");
        const m = el("div", null, "meta");
        m.append(el("span", s.plataforma), estrellas(s.valoracion));
        rec.append(el("strong", s.nombre), m, el("span", colones(s.precio), "precio"));
        rec.onclick = () => abrirFicha(s.id); // abre la ficha de la recomendación
        lista.append(rec);
      }
      cuerpo.append(lista);
    }
    caja.append(cerrar, portada(v, "modal-portada"), cuerpo);
    modal.append(caja);
    modal.hidden = false;
  } catch (e) {
    mostrarMensaje("mensaje", "No se pudo abrir el juego: " + e.message, false);
  }
}

function cerrarFicha() {
  document.getElementById("modal").hidden = true;
}

document.getElementById("modal").addEventListener("click", (e) => {
  if (e.target.id === "modal") cerrarFicha(); // clic en el fondo borroso
});
document.addEventListener("keydown", (e) => { if (e.key === "Escape") cerrarFicha(); });

document.getElementById("buscar").addEventListener("input", () => {
  clearTimeout(temporizador);
  temporizador = setTimeout(cargarCatalogo, 250);
});

(async () => {
  await cargarMenu();
  try {
    await cargarFiltros();
    await cargarCatalogo();
  } catch (e) {
    mostrarMensaje("mensaje", "No se pudo cargar el catálogo: " + e.message, false);
  }
})();
