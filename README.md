# Tienda Web de Videojuegos (GameStore)
Proyecto final - Programación de Computadoras II - Juan Diego Vasquez Mora.

## Qué es
Tienda web: catálogo con búsqueda y filtros, carrito, registro/login con roles (ADMIN y CLIENTE),
pedidos, subida de imágenes y reporte Excel. Backend en Java (HttpServer + JDBC) y MySQL.

## Arquitectura
Navegador (HTML/CSS/JS con fetch) -> controlador -> servicio -> repositorio (JDBC) -> MySQL
- `controlador`: rutas HTTP y permisos por rol
- `servicio`: validaciones y reglas de negocio
- `repositorio`: consultas SQL con PreparedStatement
- `modelo`, `dto`, `mapper`: datos internos, datos enviados al navegador y conversión
- `util`, `config`, `db`: JSON, sesiones, seguridad, configuración, conexión

## Cómo ejecutar
1. Instalar JDK 17+ y MySQL.
2. En MySQL Workbench ejecutar `sql/tienda_web.sql`.
3. Copiar `config.example.properties` a `config.properties` y poner su clave de MySQL.
4. Poner los .jar listados en `lib/LEEME_JARS.txt` dentro de `lib/`.
5. Doble clic en `compilar.bat` y luego `ejecutar.bat`.
6. Abrir http://localhost:8080

Usuarios de prueba (los crea la app al iniciar): admin@tienda.com / Admin123 y cliente@tienda.com / Cliente123.

## API
| Método | Ruta | Acceso |
|---|---|---|
| GET | /api/categorias | público |
| GET | /api/videojuegos?q=&categoria= | público |
| GET | /api/videojuegos/{id} | público |
| POST | /api/videojuegos | ADMIN |
| PUT | /api/videojuegos/{id} | ADMIN |
| DELETE | /api/videojuegos/{id} | ADMIN |
| POST | /api/videojuegos/{id}/imagen | ADMIN |
| POST | /api/auth/registro, /login, /logout | público |
| GET | /api/auth/yo | sesión |
| POST/GET | /api/pedidos | sesión (cliente ve los suyos, admin todos) |
| GET | /api/admin/excel | ADMIN |

## Seguridad aplicada
Contraseñas con PBKDF2 + sal, sesión con cookie HttpOnly y SameSite, rol validado en el servidor,
PreparedStatement, precios recalculados en el servidor, validación de imágenes (tipo, tamaño, firma),
protección contra rutas `../`, textos del navegador escritos con textContent (sin XSS), config sin credenciales en Git.
