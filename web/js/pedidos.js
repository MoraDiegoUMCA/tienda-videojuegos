// Dibuja los pedidos en UNA tabla compacta (también la usa el panel admin)
function dibujarPedidos(contenedor, pedidos, mostrarCliente) {
  contenedor.textContent = "";
  if (pedidos.length === 0) {
    contenedor.append(el("p", "No hay pedidos todavía.", "vacio"));
    return;
  }
  const tabla = document.createElement("table");
  const cabecera = document.createElement("tr");
  const titulos = ["#", "Fecha"];
  if (mostrarCliente) titulos.push("Cliente");
  titulos.push("Productos", "Total", "Estado");
  for (const t of titulos) cabecera.append(el("th", t));
  tabla.append(cabecera);

  for (const p of pedidos) {
    // "Apex Legends x2, Minecraft x1"
    const partes = [];
    for (const l of p.lineas) partes.push(l.videojuego + " x" + l.cantidad);

    const fila = document.createElement("tr");
    fila.append(el("td", p.id), el("td", p.fecha));
    if (mostrarCliente) fila.append(el("td", p.cliente));
    fila.append(el("td", partes.join(", ")), el("td", colones(p.total)));
    const celdaEstado = document.createElement("td");
    celdaEstado.append(el("span", p.estado, "etiqueta"));
    fila.append(celdaEstado);
    tabla.append(fila);
  }
  const caja = el("div", null, "tabla-scroll");
  caja.append(tabla);
  contenedor.append(caja);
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
