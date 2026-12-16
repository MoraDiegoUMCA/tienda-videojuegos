let categoriaActiva = "";
let temporizador = null;

async function cargarCategorias() {
  const contenedor = document.getElementById("chips");
  const categorias = await api("/api/categorias");
  contenedor.textContent = "";
  const todas = el("button", "Todos", "chip activo");
  todas.onclick = () => elegirCategoria("", todas);
  contenedor.append(todas);
  for (const c of categorias) {
    const chip = el("button", c.nombre, "chip");
    chip.onclick = () => elegirCategoria(String(c.id), chip);
    contenedor.append(chip);
  }
}

function elegirCategoria(id, chip) {
  categoriaActiva = id;
  document.querySelectorAll(".chip").forEach(c => c.classList.remove("activo"));
  chip.classList.add("activo");
  cargarCatalogo();
}

async function cargarCatalogo() {
  const texto = document.getElementById("buscar").value;
  const parametros = new URLSearchParams({ q: texto, categoria: categoriaActiva });
  const lista = await api("/api/videojuegos?" + parametros.toString());
  const catalogo = document.getElementById("catalogo");
  catalogo.textContent = "";
  if (lista.length === 0) {
    catalogo.append(el("p", "No se encontraron videojuegos.", "vacio"));
    return;
  }
  for (const v of lista) catalogo.append(crearTarjeta(v));
}

function crearTarjeta(v) {
  const tarjeta = el("div", null, "tarjeta");
  const img = el("div", null, "img");
  if (v.imagen) {
    const foto = document.createElement("img");
    foto.src = "/uploads/" + encodeURIComponent(v.imagen);
    foto.alt = v.nombre;
    img.append(foto);
  } else {
    img.append(icono("juego"));
  }
  const cuerpo = el("div", null, "cuerpo");
  cuerpo.append(el("span", v.categoria, "etiqueta"), el("h3", v.nombre),
    el("p", v.descripcion, "desc"), el("span", colones(v.precio), "precio"),
    el("p", v.stock > 0 ? "Stock: " + v.stock : "Agotado", "stock"));
  const boton = el("button", null, "btn");
  boton.append(icono("carrito"), " Agregar");
  boton.disabled = v.stock <= 0;
  boton.onclick = () => {
    agregarAlCarrito(v.id);
    boton.textContent = "";
    boton.append(icono("check"), " ¡Agregado!");
    setTimeout(() => { boton.textContent = ""; boton.append(icono("carrito"), " Agregar"); }, 900);
  };
  cuerpo.append(boton);
  tarjeta.append(img, cuerpo);
  return tarjeta;
}

document.getElementById("buscar").addEventListener("input", () => {
  clearTimeout(temporizador);
  temporizador = setTimeout(cargarCatalogo, 250);
});

(async () => {
  await cargarMenu();
  try {
    await cargarCategorias();
    await cargarCatalogo();
  } catch (e) {
    mostrarMensaje("mensaje", "No se pudo cargar el catálogo: " + e.message, false);
  }
})();
