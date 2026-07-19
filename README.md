# Instituto Tecnológico Nacional de México - Instituto Tecnológico de Oaxaca

**Carrera:** Ingeniería en Sistemas Computacionales
**Materia:** Programación Web
**Unidad:** Unidad 4
**Docente:** Martínez Nieto Adelina
**Alumna:** Gandarillas Melissa
**Horario:** 10:00 - 13:00 hrs.

## Descripción del proyecto

CRUD completo construido con Spring Boot, Spring Data JPA y MySQL. El proyecto maneja dos entidades relacionadas entre sí: **Proveedor** y **Articulo**, con una relación muchos a uno (`@ManyToOne`) desde Articulo hacia Proveedor, ya que muchos artículos pueden pertenecer al mismo proveedor.

El proyecto se desarrolló y probó primero en local, y después se desplegó en el VPS del equipo en el puerto 8085, sin afectar a las Actividades 1 y 2 que siguen corriendo en sus propios puertos. La base de datos también corre en el VPS (MySQL), por lo que los datos persisten de verdad en el servidor.

## Entidades y relación

- **Proveedor**: id, nombre, ciudad, telefono.
- **Articulo**: id, nombre, precio, stock y su proveedor.

La relación se implementó con las anotaciones de JPA:

```java
@ManyToOne
@JoinColumn(name = "proveedor_id", nullable = false)
private Proveedor proveedor;
```

Con esto, Hibernate genera en la tabla `articulos` la columna `proveedor_id` como llave foránea hacia `proveedores(id)`. Aquí se ve la creación de las tablas con su foreign key al arrancar la aplicación:

![Creación de tablas con foreign key](capturas/foreign_key.jpeg)

Y así se ven las columnas de ambas tablas en MySQL Workbench, incluida la llave foránea `proveedor_id`:

![Columnas de las tablas](capturas/columnas_tablas.jpeg)

## Estructura del proyecto

El proyecto está separado en capas:

- `entities/` — Proveedor y Articulo (clases con las anotaciones de JPA).
- `repositories/` — ArticuloRepository y ProveedorRepository, extendiendo `JpaRepository`.
- `services/` — ArticuloService, donde está la lógica de negocio (valida que el proveedor exista antes de guardar y lanza excepción 404 si no se encuentra un id).
- `controllers/` — ArticuloController con los endpoints del CRUD y ProveedorController para crear y listar proveedores.

## Endpoints del CRUD

| Operación | Método | URL |
|-----------|--------|-----|
| Crear | POST | `/articulos` |
| Leer (todos) | GET | `/articulos` |
| Leer (uno) | GET | `/articulos/{id}` |
| Actualizar | PUT | `/articulos/{id}` |
| Eliminar | DELETE | `/articulos/{id}` |

También existen `POST /proveedores` y `GET /proveedores` para poder registrar proveedores antes de crear artículos.

## Pruebas en local (Postman)

**Crear** — primero el proveedor y después el artículo, mandando solo el id del proveedor:

![Crear proveedor](capturas/crear_crud_postman_proveedores.jpeg)

![Crear artículo](capturas/crear_crud_postman_articulos.jpeg)

**Leer** — al consultar los artículos, la respuesta incluye el objeto proveedor completo (nombre, ciudad y teléfono), no solo su id. Así se comprueba que la relación se refleja correctamente:

![Leer artículos con la relación](capturas/leer_articulo_postman.jpeg)

**Actualizar** — se modificó el precio y el stock del artículo con PUT:

![Actualizar artículo](capturas/actualizar_articulo_postman.jpeg)

**Eliminar** — se eliminó el artículo con DELETE y se verificó con un GET posterior:

![Eliminar artículo](capturas/eliminar_articulo_postman.jpeg)

![GET después de eliminar](capturas/leer_articulo_despues_postman.jpeg)

## Despliegue en el VPS

El proyecto se compiló en un `.jar` con Maven y se subió al VPS, donde corre en el puerto 8085 junto con las Actividades 1 y 2 (puertos 8081 y 8083). Las credenciales de la base de datos de producción no van en el `application.properties` del repositorio: se pasan como argumentos al ejecutar el jar en el servidor.

El proyecto está corriendo actualmente en el VPS y se puede probar desde cualquier navegador o cliente HTTP en los siguientes enlaces:

- **Artículos (con su proveedor incluido):** http://54.83.75.25:8085/articulos
- **Proveedores:** http://54.83.75.25:8085/proveedores

Al abrir el primer enlace se puede ver la relación funcionando: cada artículo trae el objeto completo de su proveedor (nombre, ciudad y teléfono), no solo su id.

### Verificación desde el exterior

Las siguientes capturas muestran las peticiones hechas desde Postman en mi máquina hacia la IP pública del VPS (puerto 8085), es decir, el CRUD funcionando desde fuera del servidor:

![Crear proveedor en el VPS](capturas/crear_proveedores_vps.jpeg)

![Crear artículo en el VPS](capturas/crear_articulo_vps.jpeg)

![Leer artículos en el VPS con la relación](capturas/leer_articulo_vps.jpeg)

Para comprobar que los datos persisten realmente en la base de datos del VPS, ejecuté una consulta SQL directamente en el servidor con un JOIN entre `articulos` y `proveedores`. El resultado muestra el artículo registrado desde Postman junto con el nombre de su proveedor, gracias a la llave foránea:

![Consulta SQL con JOIN en el VPS](capturas/select_join_vps.jpeg)

## Colección de Postman

La colección con todos los requests del CRUD (local y VPS) está incluida en este repositorio, en la carpeta [`postman/`](postman/A3_U4_CRUD_springboot.postman_collection.json). Se puede importar directamente en Postman para probar los endpoints.

## Cómo correr el proyecto en local

1. Clonar el repositorio.
2. Crear la base de datos en MySQL: `CREATE DATABASE crud_articulos;`
3. Poner el usuario y contraseña de MySQL local en `src/main/resources/application.properties`.
4. Correr la clase principal desde el IDE, o desde terminal:
   ```
   ./mvnw spring-boot:run
   ```
5. La aplicación queda en `http://localhost:8085` y Hibernate crea las tablas automáticamente en el primer arranque.