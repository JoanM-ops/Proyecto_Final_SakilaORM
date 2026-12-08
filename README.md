# SakilaORM — ORM / CRUD en Java (JDBC + MVC) sobre la base de datos Sakila

- **Estudiante:** Joan Manuel Pérez Tejeda | 100228758
- **Asignatura:** INF-514 Programación II Java (UASD) — Proyecto Final
- **Profesor:** Silverio Del Orbe Abad
- **Video:** https://drive.google.com/file/d/1tMO6WgeMVwXJUm2Sh7hlin7vJ92369Ch/view?usp=sharing

Aplicación de consola que modela **las 16 tablas** de `mysql.sakila` con un ORM propio: una entidad por tabla
(padre abstracto `Entity`), un gestor de datos por tabla (hijo concreto y final de `DataContext`), controladores MVC,
vistas de consola, reportes y exportación CSV/JSON.

## Requisitos
- JDK 17 o superior
- MySQL con la base `sakila` instalada (viene con MySQL Installer / Workbench)
- Driver JDBC (incluido en `lib/`: `mysql-connector-j`)

## Cómo ejecutar
```bash
cp config.properties.example config.properties   # edite usuario/clave (este archivo NO se sube a GitHub)
./build.sh                                        # compila, crea dist/SakilaORM.jar y el javadoc en docs/api
java -jar dist/SakilaORM.jar                      # ejecutar (config.properties en la carpeta actual)
```
Prueba automática del ORM contra su BD (crea registros de prueba): 
`java -cp "out:lib/*" com.sakila.TestCRUD`

## Estructura de paquetes (`com.sakila`)
| Paquete | Contenido |
|---|---|
| `models` | `Entity` (abstracta) y las 16 entidades: Actor, Address, Category, City, Country, Customer, Film, FilmActor, FilmCategory, FilmText, Inventory, Language, Payment, Rental, Staff, Store. Las **llaves foráneas son agregaciones** (`City` tiene un `Country`, `Rental` tiene `Inventory`, `Customer` y `Staff`...). |
| `data` | `ConexionDB` (conexión JDBC general), `iDatapost<T>` (interface CRUD estándar), `DataContext<T>` (padre abstracto híbrido), 16 gestores `XxxData`, `Managers` (registro/caché), `SchemaInfo`, `SchemaPatch` |
| `controllers` | `iDataRouter`, `Controller<T>` y un controlador por entidad; de negocio: `InventoryController`, `RentalController`, `FilmController`; `MenuControl` (menú principal) |
| `views` | `View<T>` (menú CRUD común), una vista por entidad, `Catalog`, `Prompt` (captura validada) |
| `reports` | `ReportService` (consultas y estadísticas), `ReportResult`, `Exporter` (CSV/JSON) |
| `util` | `Config` (lee `config.properties`), `Validator` (expresiones regulares), `Json` |

Diagramas UML: `docs/UML.md` y `docs/uml_1.png` (entidades), `docs/uml_2.png` (datos/ORM), `docs/uml_3.png` (MVC). Javadoc: `docs/api/index.html`.

## Cumplimiento de los requerimientos
1. **`iDatapost`** — interface CRUD: `post`, `put`, `delete`, y `get` con sobrecargas: `get()`, `get(offset, limit)`, `get(id)`, `get(texto)`, `get(texto, fk)`, `get(desde, hasta)`, `getBy(columna, valor)`.
2. **`DataContext`** — padre abstracto híbrido: `post/put/delete/get...` son **`final`** (los hijos no pueden sobreescribirlos); los hijos solo implementan `map`, `values` y `assignKey`.
   Respeta la llave primaria (autoincremental o compuesta) y las llaves foráneas (valida que existan y estén activas; rechaza borrar un registro con dependientes activos).
   **DELETE = marcar como inactivo** (`active = 0`). Sakila solo trae `active` en `customer` y `staff`; para el resto use *Utilidades → Preparar borrado lógico* (o `sql/soft_delete_patch.sql`). Sin el parche, esas tablas hacen DELETE físico respetando las FK.
3. **Controladores MVC** de todos los objetos; gestión de inventario, de rentas (rentar, devolver, cobrar con mora) y de films (reparto y categorías).
4. **Interfaz de consola** con CRUD por cada objeto y sus enlaces compuestos (se puede escribir texto para buscar el registro al que apunta una FK).
5. **Reportes** (menú 5): películas en inventario, actores y películas, rentas y pagos por tienda/ciudad/país/cliente, **aging de cuentas por cobrar**, top películas, ingresos por categoría, cobranza mensual, top clientes. Exportación CSV y JSON de reportes y de cada tabla (menú 6).
6. **Normas:** paquete `com.sakila`; javadoc con autor en cada clase y método; `HashMap`/`ArrayList`/streams y comodines `<?>` (`Managers.all()`, `showList`); expresiones regulares en `Validator` (fecha, correo, teléfono, cédula RD con dígito verificador, SSN, código postal, usuario).

## Notas y decisiones
- **Aging:** saldo de una renta = tarifa sin pagar + mora de copias sin devolver vencidas (`late.fee.per.day`, por defecto 1.00; es una política configurable, Sakila no define mora). Corte por defecto: fecha de la última renta registrada. Tramos: corriente, 1-30, 31-60, 61-90, más de 90 días.
- **Rentas y pagos por ciudad/país** usan la ubicación del cliente; por tienda usan la tienda de la copia (rentas) o del inventario/empleado (pagos).
- `film_text` es de **solo lectura**: la mantienen triggers de `film`.
- La columna `picture` (BLOB) de `staff` no se gestiona. Las contraseñas de `staff` se guardan como SHA-1 hexadecimal (convención de Sakila, 40 caracteres).
- Compatible con el esquema oficial de MySQL (incluye la columna `location` de `address`, que se llena con `POINT(0 0)`).
- Probado con 110 verificaciones automáticas (`TestCRUD`) sobre MariaDB 10.11 + Connector/J, con y sin el parche de borrado lógico.
