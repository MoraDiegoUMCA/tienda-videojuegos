// Funciones compartidas por todas las páginas: llamadas al servidor, menú, tema y carrito.

// ---------- Llamadas al servidor (fetch) ----------
// Devuelve el JSON de la respuesta. Si el servidor responde con error, lanza un Error con su mensaje.
async function api(url, opciones) {
  const respuesta = await fetch(url, opciones);
  let datos = null;
  try {
    datos = await respuesta.json();
  } catch (e) {
    datos = null;
  }
  if (!respuesta.ok) {
    const error = new Error(datos && datos.error ? datos.error : "Error " + respuesta.status);
    error.estado = respuesta.status;
    throw error;
  }
  return datos;
}

// Convierte un objeto en texto de formulario: nombre=Juan&edad=20 (con codificación segura)
function formulario(objeto) {
  return new URLSearchParams(objeto).toString();
}

function enviarForm(url, metodo, objeto) {
  return api(url, {
    method: metodo,
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: formulario(objeto)
  });
}

// ---------- Íconos SVG (texto fijo del programa, no viene del usuario) ----------
const ICONOS = {
  juego: '<line x1="6" y1="11" x2="10" y2="11"/><line x1="8" y1="9" x2="8" y2="13"/><line x1="15" y1="12" x2="15.01" y2="12"/><line x1="18" y1="10" x2="18.01" y2="10"/><path d="M17.32 5H6.68a4 4 0 0 0-3.978 3.59C2.604 9.416 2 14.456 2 16a3 3 0 0 0 3 3c1 0 1.5-.5 2-1l1.414-1.414A2 2 0 0 1 9.828 16h4.344a2 2 0 0 1 1.414.586L17 18c.5.5 1 1 2 1a3 3 0 0 0 3-3c0-1.545-.604-6.584-.685-7.258A4 4 0 0 0 17.32 5z"/>',
  carrito: '<circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/><path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/>',
  usuario: '<path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>',
  salir: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/>',
  luna: '<path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"/>',
  lista: '<line x1="8" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="8" y1="18" x2="21" y2="18"/><line x1="3" y1="6" x2="3.01" y2="6"/><line x1="3" y1="12" x2="3.01" y2="12"/><line x1="3" y1="18" x2="3.01" y2="18"/>',
  escudo: '<path d="M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z"/>',
  lapiz: '<path d="M17 3a2.85 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z"/>',
  basura: '<path d="M3 6h18"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>',
  descargar: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>',
  mas: '<path d="M5 12h14"/><path d="M12 5v14"/>',
  check: '<polyline points="20 6 9 17 4 12"/>',
  estrella: '<polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>',
  cerrar: '<path d="M18 6 6 18"/><path d="m6 6 12 12"/>'
};

// Devuelve un <svg> con el ícono pedido. Uso: boton.prepend(icono("carrito"))
function icono(nombre) {
  const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("class", "icono");
  svg.innerHTML = ICONOS[nombre];
  return svg;
}

// Crea un enlace o botón con ícono y texto (el texto se oculta en pantallas pequeñas)
function conIcono(etiqueta, nombre, texto) {
  const nodo = document.createElement(etiqueta);
  nodo.append(icono(nombre), el("span", texto, "texto"));
  nodo.title = texto;
  return nodo;
}

// ---------- Utilidades ----------
function colones(numero) {
  return "₡" + Number(numero).toLocaleString("es-CR", { maximumFractionDigits: 2 });
}

// Crea un elemento y escribe texto con textContent (nunca innerHTML), así no hay XSS.
function el(etiqueta, texto, clase) {
  const nodo = document.createElement(etiqueta);
  if (texto !== undefined && texto !== null) nodo.textContent = texto;
  if (clase) nodo.className = clase;
  return nodo;
}

function mostrarMensaje(id, texto, ok) {
  const caja = document.getElementById(id);
  caja.textContent = texto;
  caja.className = "mensaje " + (ok ? "ok" : "mal");
}

// ---------- Tema claro/oscuro (localStorage: dato NO sensible) ----------
function aplicarTema() {
  let tema = "oscuro";
  try { tema = localStorage.getItem("tema") || "oscuro"; } catch (e) { }
  document.documentElement.setAttribute("data-tema", tema);
}
function cambiarTema() {
  const actual = document.documentElement.getAttribute("data-tema");
  const nuevo = actual === "claro" ? "oscuro" : "claro";
  try { localStorage.setItem("tema", nuevo); } catch (e) { }
  aplicarTema();
}
aplicarTema();

// ---------- Carrito (localStorage guarda solo id y cantidad, nunca precios) ----------
function leerCarrito() {
  try {
    return JSON.parse(localStorage.getItem("carrito")) || {};
  } catch (e) {
    return {};
  }
}
function guardarCarrito(carrito) {
  try { localStorage.setItem("carrito", JSON.stringify(carrito)); } catch (e) { }
}
function agregarAlCarrito(id) {
  const carrito = leerCarrito();
  carrito[id] = (carrito[id] || 0) + 1;
  guardarCarrito(carrito);
  actualizarContador();
}
function contarCarrito() {
  const carrito = leerCarrito();
  let total = 0;
  for (const id in carrito) total += carrito[id];
  return total;
}
function actualizarContador() {
  const e = document.getElementById("contador-carrito");
  if (e) e.textContent = contarCarrito();
}

// ---------- Menú superior ----------
async function cargarMenu() {
  const nav = document.getElementById("nav");
  nav.textContent = "";

  const catalogo = conIcono("a", "juego", "Catálogo"); catalogo.href = "index.html";
  const carrito = conIcono("a", "carrito", "Carrito"); carrito.href = "carrito.html";
  carrito.append(el("span", "0", null));
  carrito.lastChild.id = "contador-carrito";
  nav.append(catalogo, carrito);

  let usuario = null;
  try {
    usuario = await api("/api/auth/yo");
  } catch (e) {
    usuario = null;
  }

  if (usuario) {
    nav.append(el("span", usuario.nombre + " (" + usuario.rol + ")", "usuario"));
    const pedidos = conIcono("a", "lista", "Mis pedidos"); pedidos.href = "pedidos.html"; nav.append(pedidos);
    if (usuario.rol === "ADMIN") {
      const admin = conIcono("a", "escudo", "Panel admin"); admin.href = "admin.html"; nav.append(admin);
    }
    const salir = conIcono("button", "salir", "Salir");
    salir.onclick = async () => {
      await api("/api/auth/logout", { method: "POST" });
      location.href = "index.html";
    };
    nav.append(salir);
  } else {
    const entrar = conIcono("a", "usuario", "Iniciar sesión"); entrar.href = "login.html"; nav.append(entrar);
  }
  const tema = conIcono("button", "luna", "Tema"); tema.onclick = cambiarTema; nav.append(tema);
  actualizarContador();
  return usuario;
}
