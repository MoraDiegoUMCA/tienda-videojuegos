# GameStore: Tienda Web de Videojuegos

Proyecto final de Programación de Computadoras II (Universidad Castro Carazo, III cuatrimestre 2026).
Autor: Juan Diego Vasquez Mora.

Tienda web de videojuegos con catálogo, carrito, pedidos, login con roles (ADMIN y CLIENTE), panel de
administración con CRUD, subida de imágenes, reporte Excel y un sistema de recomendaciones basado en grafos.

## Funcionalidades
- **Catálogo:** búsqueda por texto, filtro por categoría y por plataforma, valoración con estrellas.
- **Ficha del juego:** al hacer clic en una tarjeta se abre una ventana con más información y
  "Si te gusta X, te recomendamos:" con 2 juegos sugeridos (se pueden abrir también).
- **Carrito:** se guarda en el navegador (localStorage, solo ids y cantidades; los precios los pone el servidor).
- **Pedidos:** el cliente confirma su carrito y ve "Mis pedidos". El admin ve los de todos.
- **Panel admin:** crear, editar y eliminar videojuegos, subir imagen y descargar el reporte `.xlsx`.
- **Sesiones y roles:** registro e inicio de sesión; el rol se valida en el servidor.

## Arquitectura
```
Navegador (HTML/CSS/JS, fetch)  ->  Controlador  ->  Servicio  ->  Repositorio (JDBC)  ->  MySQL
```
| Capa | Paquete | Responsabilidad |
|---|---|---|
| Controlador | `tienda.controlador` | Rutas HTTP, permisos por rol, respuestas JSON |
| Servicio | `tienda.servicio` | Validaciones, reglas de negocio, grafo, Excel, imágenes |
| Repositorio | `tienda.repositorio` | Consultas SQL con `PreparedStatement` |
| Modelo / DTO / Mapper | `tienda.modelo`, `tienda.dto`, `tienda.mapper` | Datos internos, datos enviados al navegador y conversión |
| Utilidades | `tienda.util`, `tienda.config`, `tienda.db` | JSON, sesiones, seguridad, configuración y conexión |

Backend en Java con `com.sun.net.httpserver.HttpServer` y JDBC (sin Tomcat, Maven ni JPA).

## Sistema de recomendaciones (grafo)
Clase `GrafoRecomendaciones`: grafo no dirigido donde cada vértice es un videojuego, guardado con
matriz y lista de adyacencia, inspirado en el proyecto final de GameStore Data System. Las aristas son:
1. Juegos de la **misma categoría** (automáticas).
2. Pares manuales de la tabla `recomendaciones`.

Para recomendar se recorre el grafo con **BFS** desde el juego elegido: primero los vecinos
directos y luego los de segundo nivel. Dentro de cada nivel se prefiere la **mejor valoración**.
Si un juego tiene pocas conexiones, se completa con los mejor valorados.
Endpoint: `GET /api/videojuegos/{id}/recomendaciones`.

## Cómo ejecutar
1. Instalar JDK 17 o superior y MySQL.
2. En MySQL Workbench ejecutar `sql/tienda_web.sql` (crea la base `tienda_web`, las tablas y los datos).
3. Copiar `config.example.properties` como `config.properties` y escribir la clave real de MySQL.
4. Descargar los `.jar` listados en `lib/LEEME_JARS.txt` y guardarlos en `lib/`.
5. Ejecutar `compilar.bat` y luego `ejecutar.bat`.
6. Abrir http://localhost:8080

Usuarios de prueba (los crea la aplicación al iniciar):

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@tienda.com | Admin123 |
| CLIENTE | cliente@tienda.com | Cliente123 |

## Portadas de los juegos
Las imágenes no se guardan en MySQL ni en Git. Se colocan en la carpeta `uploads/` (o en la carpeta indicada
en `imagenes.carpeta` de `config.properties`) y el servidor las asigna automáticamente: el nombre del archivo
debe ser el nombre del juego (ejemplos: `Astro Bot.jpg`, `Fable.png`). Se ignoran las mayúsculas, tildes y signos.
Una imagen subida desde el panel admin tiene prioridad.

## API
| Método | Ruta | Acceso |
|---|---|---|
| GET | `/api/categorias` | Público |
| GET | `/api/videojuegos?q=&categoria=&plataforma=` | Público |
| GET | `/api/videojuegos/{id}` | Público |
| GET | `/api/videojuegos/{id}/recomendaciones` | Público |
| POST | `/api/videojuegos` | ADMIN |
| PUT | `/api/videojuegos/{id}` | ADMIN |
| DELETE | `/api/videojuegos/{id}` | ADMIN |
| POST | `/api/videojuegos/{id}/imagen` | ADMIN |
| POST | `/api/auth/registro`, `/api/auth/login`, `/api/auth/logout` | Público |
| GET | `/api/auth/yo` | Sesión iniciada |
| POST, GET | `/api/pedidos` | Sesión (el cliente ve los suyos, el admin todos) |
| GET | `/api/admin/excel` | ADMIN |

## Base de datos
Tablas: `categorias`, `videojuegos` (con `plataforma` y `valoracion`), `clientes` (con `rol`),
`pedidos`, `detalle_pedido` y `recomendaciones`. El script SQL está en `sql/tienda_web.sql`.

## Seguridad aplicada
- Contraseñas con PBKDF2 + sal; nunca en texto plano.
- Sesión con cookie `HttpOnly` y `SameSite=Strict`; vence a los 30 minutos de inactividad.
- Rol (ADMIN/CLIENTE) validado en el servidor, no solo en la interfaz.
- `PreparedStatement` en todas las consultas (evita inyección SQL).
- El pedido se guarda en una transacción (commit/rollback) y los precios se leen de la base de datos.
- Validación de imágenes: tipo, tamaño máximo (2 MB) y bytes iniciales del archivo.
- Protección contra rutas `../` al servir archivos estáticos.
- Textos del usuario escritos con `textContent` (evita XSS).
- `config.properties` y las imágenes quedan fuera de Git (`.gitignore`).
