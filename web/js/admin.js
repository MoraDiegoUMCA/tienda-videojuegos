const campos = {
  id: document.getElementById("id"),
  nombre: document.getElementById("nombre"),
  precio: document.getElementById("precio"),
  stock: document.getElementById("stock"),
  categoria: document.getElementById("categoria"),
  plataforma: document.getElementById("plataforma"),
  valoracion: document.getElementById("valoracion"),
  descripcion: document.getElementById("descripcion"),
  imagen: document.getElementById("imagen")
};

function limpiarForm() {
  document.getElementById("form").reset();
  campos.id.value = "";
  document.getElementById("titulo-form").textContent = "Nuevo videojuego";
}

async function cargarTabla() {
  const lista = await api("/api/videojuegos");
  const filas = document.getElementById("filas");
  filas.textContent = "";
  for (const v of lista) {
    const fila = document.createElement("tr");
    const editar = el("button", null, "btn verde chico"); editar.append(icono("lapiz")); editar.title = "Editar";
    editar.onclick = () => {
      campos.id.value = v.id;
      campos.nombre.value = v.nombre;
      campos.precio.value = v.precio;
      campos.stock.value = v.stock;
      campos.categoria.value = v.idCategoria;
      campos.plataforma.value = v.plataforma;
      campos.valoracion.value = v.valoracion;
      campos.descripcion.value = v.descripcion;
      document.getElementById("titulo-form").textContent = "Editando: " + v.nombre;
      window.scrollTo({ top: 0, behavior: "smooth" });
    };
    const borrar = el("button", null, "btn rojo chico"); borrar.append(icono("basura")); borrar.title = "Eliminar";
    borrar.onclick = async () => {
      if (!confirm("¿Eliminar \"" + v.nombre + "\"?")) return;
      try {
        await api("/api/videojuegos/" + v.id, { method: "DELETE" });
        mostrarMensaje("mensaje", "Videojuego eliminado", true);
        cargarTabla();
      } catch (e) {
        mostrarMensaje("mensaje", e.message, false);
      }
    };
    const acciones = document.createElement("td");
    acciones.append(editar, " ", borrar);
    let imagen = "—";
    if (v.imagen) imagen = "Sí";
    fila.append(el("td", v.id), el("td", v.nombre), el("td", v.categoria), el("td", v.plataforma), el("td", v.valoracion), el("td", colones(v.precio)),
      el("td", v.stock), el("td", imagen), acciones);
    filas.append(fila);
  }
}

document.getElementById("form").addEventListener("submit", async evento => {
  evento.preventDefault();
  const datos = {
    nombre: campos.nombre.value, precio: campos.precio.value, stock: campos.stock.value,
    idCategoria: campos.categoria.value, plataforma: campos.plataforma.value,
    valoracion: campos.valoracion.value, descripcion: campos.descripcion.value
  };
  try {
    let guardado;
    if (campos.id.value) {
      guardado = await enviarForm("/api/videojuegos/" + campos.id.value, "PUT", datos);
    } else {
      guardado = await enviarForm("/api/videojuegos", "POST", datos);
    }
    const archivo = campos.imagen.files[0];
    if (archivo) {
      if (archivo.size > 2 * 1024 * 1024) throw new Error("La imagen no puede pesar más de 2 MB");
      // El archivo viaja como cuerpo de la solicitud; el servidor lo vuelve a validar
      await api("/api/videojuegos/" + guardado.id + "/imagen", {
        method: "POST", headers: { "Content-Type": archivo.type }, body: archivo
      });
    }
    mostrarMensaje("mensaje", "Videojuego guardado correctamente", true);
    limpiarForm();
    cargarTabla();
  } catch (e) {
    mostrarMensaje("mensaje", e.message, false);
  }
});

document.getElementById("cancelar").onclick = limpiarForm;

document.getElementById("excel").prepend(icono("descargar"), " ");
document.getElementById("guardar").prepend(icono("check"), " ");

(async () => {
  const usuario = await cargarMenu();
  // Esto es solo comodidad visual: el servidor es quien realmente bloquea (401/403).
  if (!usuario || usuario.rol !== "ADMIN") { location.href = "login.html"; return; }
  try {
    const categorias = await api("/api/categorias");
    for (const c of categorias) {
      const opcion = el("option", c.nombre);
      opcion.value = c.id;
      campos.categoria.append(opcion);
    }
    await cargarTabla();
    dibujarPedidos(document.getElementById("pedidos"), await api("/api/pedidos"), true);
  } catch (e) {
    mostrarMensaje("mensaje", e.message, false);
  }
})();
