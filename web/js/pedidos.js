// Dibuja una lista de pedidos dentro de un contenedor (también la usa el panel admin)
function dibujarPedidos(contenedor, pedidos, mostrarCliente) {
  contenedor.textContent = "";
  if (pedidos.length === 0) {
    contenedor.append(el("p", "No hay pedidos todavía.", "vacio"));
    return;
  }
  for (const p of pedidos) {
    const caja = el("div", null, "panel");
    let titulo = "Pedido #" + p.id + " · " + p.fecha + " · " + p.estado;
    if (mostrarCliente) titulo += " · " + p.cliente;
    caja.append(el("strong", titulo));
    const tabla = document.createElement("table");
    const cabecera = document.createElement("tr");
    for (const t of ["Videojuego", "Cantidad", "Precio", "Subtotal"]) cabecera.append(el("th", t));
    tabla.append(cabecera);
    for (const l of p.lineas) {
      const fila = document.createElement("tr");
      fila.append(el("td", l.videojuego), el("td", l.cantidad), el("td", colones(l.precioUnitario)), el("td", colones(l.subtotal)));
      tabla.append(fila);
    }
    caja.append(tabla, el("div", "Total: " + colones(p.total), "total"));
    contenedor.append(caja);
  }
}

if (document.getElementById("lista")) {
  (async () => {
    const usuario = await cargarMenu();
    if (!usuario) { location.href = "login.html?volver=pedidos.html"; return; }
    try {
      dibujarPedidos(document.getElementById("lista"), await api("/api/pedidos"), usuario.rol === "ADMIN");
    } catch (e) {
      mostrarMensaje("mensaje", e.message, false);
    }
  })();
}
