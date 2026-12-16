function destino() {
  const volver = new URLSearchParams(location.search).get("volver");
  // solo se permiten páginas propias de la tienda
  if (volver === "carrito.html" || volver === "pedidos.html") return volver;
  return "index.html";
}

async function enviar(evento, url) {
  evento.preventDefault();
  const datos = Object.fromEntries(new FormData(evento.target));
  try {
    const usuario = await enviarForm(url, "POST", datos);
    if (usuario.rol === "ADMIN") location.href = "admin.html";
    else location.href = destino();
  } catch (e) {
    mostrarMensaje("mensaje", e.message, false);
  }
}

document.getElementById("form-login").addEventListener("submit", e => enviar(e, "/api/auth/login"));
document.getElementById("form-registro").addEventListener("submit", e => enviar(e, "/api/auth/registro"));
cargarMenu();
