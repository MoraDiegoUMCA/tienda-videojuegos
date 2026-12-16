let usuario = null;
let juegos = {}; // id -> videojuego traído del servidor (precio y stock reales)

async function dibujar() {
  const carrito = leerCarrito();
  const filas = document.getElementById("filas");
  filas.textContent = "";
  let total = 0;
  let hayItems = false;

  for (const id in carrito) {
    let v = juegos[id];
    if (!v) {
      try {
        v = await api("/api/videojuegos/" + encodeURIComponent(id));
        juegos[id] = v;
      } catch (e) {
        // el videojuego ya no existe: se quita del carrito
        delete carrito[id];
        guardarCarrito(carrito);
        continue;
      }
    }
    hayItems = true;
    const subtotal = v.precio * carrito[id];
    total += subtotal;

    const fila = document.createElement("tr");
    const entrada = document.createElement("input");
    entrada.type = "number"; entrada.min = 1; entrada.max = Math.max(1, v.stock);
    entrada.value = carrito[id]; entrada.className = "cantidad";
    entrada.onchange = () => {
      let n = parseInt(entrada.value, 10);
      if (isNaN(n) || n < 1) n = 1;
      if (n > v.stock) n = v.stock;
      carrito[id] = n;
      guardarCarrito(carrito);
      actualizarContador();
      dibujar();
    };
    const celdaCantidad = document.createElement("td"); celdaCantidad.append(entrada);
    const quitar = el("button", null, "btn rojo chico"); quitar.append(icono("basura")); quitar.title = "Quitar";
    quitar.onclick = () => { delete carrito[id]; guardarCarrito(carrito); actualizarContador(); dibujar(); };
    const celdaQuitar = document.createElement("td"); celdaQuitar.append(quitar);

    const celdaNombre = el("td", v.nombre);
    const celdaPrecio = el("td", colones(v.precio));
    const celdaSub = el("td", colones(subtotal));
    fila.append(celdaNombre, celdaPrecio, celdaCantidad, celdaSub, celdaQuitar);
    filas.append(fila);
  }
  document.getElementById("total").textContent = hayItems ? "Total: " + colones(total) : "";
  document.getElementById("tabla").style.display = hayItems ? "table" : "none";
  if (!hayItems) {
    filas.parentElement.parentElement.append(el("p", "Su carrito está vacío.", "vacio"));
  }
  document.getElementById("confirmar").disabled = !hayItems;
  actualizarContador();
}

document.getElementById("vaciar").onclick = () => {
  guardarCarrito({});
  location.reload();
};

document.getElementById("confirmar").onclick = async () => {
  if (!usuario) {
    location.href = "login.html?volver=carrito.html";
    return;
  }
  const carrito = leerCarrito();
  const partes = [];
  for (const id in carrito) partes.push(id + ":" + carrito[id]);
  try {
    const r = await enviarForm("/api/pedidos", "POST", { items: partes.join(",") });
    guardarCarrito({});
    mostrarMensaje("mensaje", "¡Pedido #" + r.idPedido + " confirmado! Puede verlo en \"Mis pedidos\".", true);
    document.getElementById("filas").textContent = "";
    document.getElementById("total").textContent = "";
    document.getElementById("confirmar").disabled = true;
    actualizarContador();
  } catch (e) {
    mostrarMensaje("mensaje", e.message, false);
  }
};

(async () => {
  usuario = await cargarMenu();
  dibujar();
})();
