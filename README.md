 # Control de inventario de una tienda mixta

Aplicación de escritorio en **Java (Swing)** para llevar el catálogo de productos y los movimientos de inventario (entradas, ventas y ajustes) de una tienda mixta. Los datos se guardan en **PostgreSQL** mediante JDBC, y en memoria el catálogo se mantiene en una **lista enlazada propia**, sin usar las colecciones de `java.util`.

Proyecto de curso del **Equipo 3**, asignatura Ingeniería de Software II.

### Integrantes del equipo

- Ariela Ivón Corrales Rodríguez
- Mélany Fernández Díaz
- Miriam Elena Pérez Hernández
- Julio César León Gato
- Ronal Hernández Castillo

## Contenido

1. [Sobre el proyecto](#1-sobre-el-proyecto)
2. [Funcionalidades](#2-funcionalidades)
3. [Cómo comenzar](#3-cómo-comenzar)
4. [Uso de la aplicación](#4-uso-de-la-aplicación)
5. [Estructura del proyecto y capas](#5-estructura-del-proyecto-y-capas)
6. [Estructuras de datos](#6-estructuras-de-datos)
7. [Ingeniería de software: diagramas](#7-ingeniería-de-software-diagramas)
8. [Base de datos](#8-base-de-datos)
9. [Pruebas](#9-pruebas)
10. [Declaración sobre el uso de Inteligencia Artificial](#10-declaración-sobre-el-uso-de-inteligencia-artificial)
11. [Ayuda](#11-ayuda)

## 1. Sobre el proyecto

### Enunciado

Una tienda mixta de un trabajador por cuenta propia vende electrónica, ropa, artículos de aseo, artículos deportivos y alimentos. El dueño pide una aplicación de escritorio que mantenga el catálogo de productos y registre todos los movimientos de inventario en una base de datos PostgreSQL.

- **El dueño** administra el catálogo: registra productos, modifica sus precios y su stock mínimo, registra proveedores y revisa los reportes. El precio de venta siempre debe ser mayor que el de costo.
- **El almacenero** registra las entradas de mercancía. Cada entrada debe estar asociada a un proveedor registrado y aumenta la existencia del producto.
- **El dependiente** registra las ventas, que disminuyen la existencia, y consulta las existencias. No se puede vender más de lo que hay.
- Cada entrada, venta o ajuste queda guardado como un **movimiento de inventario**, así que se puede consultar el historial de cualquier producto.
- Un producto que deja de venderse se marca como **descontinuado** y sale de la lista en memoria. Si tiene movimientos, en la base de datos solo queda marcado, no se borra.
- **Reportes:** productos por debajo del stock mínimo, valor total del inventario (a precio de costo y de venta) y productos de una categoría.

Ejemplo del enunciado: se reciben 24 unidades de ASE-004 (jabón de baño) del proveedor «Mipyme La Vega» y su existencia pasa de 6 a 30. Después se venden 2 unidades de ELE-010 (audífonos), que tenía 3 y un mínimo de 5: queda en 1 y aparece en el listado de reposición.

### Requisitos del enunciado

- Java 17 o superior, con interfaz gráfica Swing completamente en español.
- La estructura de datos es propia (nodos y referencias), sin `ArrayList`, `LinkedList`, `Stack` ni otras colecciones de `java.util`.
- PostgreSQL accedido mediante JDBC desde una capa de acceso a datos independiente.
- El código está organizado en paquetes que separan el modelo, las estructuras de datos, el acceso a datos y la interfaz.
- Toda entrada del usuario se valida, y los errores se informan con mensajes claros.
- Las contraseñas se guardan cifradas con una función de resumen (SHA-256).

### Problemática

Sin un sistema, el dueño no sabe con certeza cuánto tiene de cada producto ni cuándo reponerlo. Las entradas y las ventas se anotan a mano o no se anotan, no queda historial de quién hizo cada movimiento y calcular el valor del inventario lleva mucho tiempo y es fácil equivocarse.

### Por qué es útil

- Muestra en todo momento la existencia de cada producto y **marca los que hay que reponer**.
- Impide errores comunes: vender más de lo que hay, registrar una entrada sin proveedor o poner un precio de venta menor que el de costo.
- Guarda **quién hizo cada movimiento y cuándo**, y permite ver el historial de un producto.
- Calcula al instante el valor del inventario y los listados que el dueño necesita.
- Cada usuario solo ve las acciones de su rol, y la interfaz está en español para personas sin conocimientos técnicos.

### Asignaturas involucradas

| Asignatura | Qué aporta al proyecto |
|---|---|
| Ingeniería de Software II | Proceso RUP con Enterprise Architect: casos de uso, diagramas de clases y de secuencia, y diseño y documentación de las pruebas |
| Estructuras de datos | Lista enlazada simple ordenada y pila, programadas con clases propias |
| Bases de datos | Modelo entidad-relación, modelo relacional en tercera forma normal, scripts SQL y consultas en PostgreSQL |
| Programación (Java) | Aplicación en Java 17 con Swing, JDBC y pruebas con JUnit 5 |

---

## 2. Funcionalidades

| Rol | Puede hacer |
|---|---|
| Dueño | Registrar y descontinuar productos, modificar precios y stock mínimo, registrar ajustes y proveedores, ver los reportes |
| Almacenero | Registrar entradas de mercancía, solo con proveedores que el dueño ya registró |
| Dependiente | Registrar ventas |
| Todos | Buscar productos por código, ver las existencias, deshacer el último cambio, guardar los cambios y cerrar sesión |

Además:

- La ventana dibuja la **lista enlazada**: cada nodo muestra el código y la existencia del producto. Los productos por debajo del stock mínimo aparecen en otro color y con un signo «!».
- Al **buscar**, la interfaz recorre los nodos uno a uno resaltándolos hasta encontrar el producto o saber que no existe.
- Al hacer clic en un nodo, su código se rellena solo en los formularios.
- Las ventas, entradas y ajustes quedan como **cambios sin guardar**, y la barra de estado muestra cuántos hay. «Deshacer último cambio» anula el más reciente y «Guardar cambios» los graba todos juntos en una sola transacción.
- Si se cierra la sesión o la ventana con cambios pendientes, el programa pregunta si guardarlos, descartarlos o cancelar.

---

## 3. Cómo comenzar

### Requisitos previos

- **JDK 17 o superior.** Compruébelo con `java -version` y `javac -version`.
- **PostgreSQL** (cualquier versión actual) y, para mayor comodidad, **pgAdmin**.
- Los dos JAR de la carpeta `lib/` ya vienen incluidos en el repositorio:
  - `postgresql-42.7.4.jar`: el driver JDBC.
  - `junit-platform-console-standalone-1.10.3.jar`: para ejecutar las pruebas.
- Opcional: **Visual Studio Code** con el *Extension Pack for Java*, para ejecutar con un clic.
- Opcional: **Enterprise Architect 15 o superior**, para abrir el modelo de diagramas.

### Paso 1. Descargar el proyecto

Use el botón verde **Code → Download ZIP** de GitHub y descomprímalo, o clone el repositorio:

```
git clone https://github.com/USUARIO/REPOSITORIO.git
cd REPOSITORIO
```

(Sustituya `USUARIO/REPOSITORIO` por la dirección de este repositorio.)

### Paso 2. Crear la base de datos

1. En pgAdmin, cree una base de datos llamada `tienda`.
2. Abra el Query Tool sobre `tienda` y ejecute, en este orden:
   1. `sql/01_crear_tablas.sql`. **Cuidado: borra y vuelve a crear las tablas**, así que borra todos los datos. Solo se ejecuta a mano.
   2. `sql/02_datos_prueba.sql`, que carga los datos de prueba del ejemplo del enunciado.
3. `sql/03_consultas.sql` contiene las consultas de los reportes. Se ejecutan de una en una, seleccionando cada consulta.

Para volver a los datos iniciales, repita los pasos 1 y 2.

Sin pgAdmin, también se puede hacer desde la terminal con `psql`:

```
createdb -U postgres tienda
psql -U postgres -d tienda -f sql/01_crear_tablas.sql
psql -U postgres -d tienda -f sql/02_datos_prueba.sql
```

### Paso 3. Configurar la conexión

El archivo con la contraseña **no se sube al repositorio**: cada persona crea el suyo a partir del ejemplo.

1. Copie `config/bd.config.ejemplo` con el nombre `config/bd.config`:
   - Windows (PowerShell): `Copy-Item config/bd.config.ejemplo config/bd.config`
   - Linux / macOS: `cp config/bd.config.ejemplo config/bd.config`
2. Edite `config/bd.config`:

   ```
   url=jdbc:postgresql://localhost:5432/tienda
   usuario=postgres
   clave=CAMBIAR_AQUI
   ```

   Cambie `CAMBIAR_AQUI` por la contraseña de su usuario de PostgreSQL. Si el usuario, el puerto o el nombre de la base son distintos, cámbielos también.

`config/bd.config` está en `.gitignore`, así que git no lo sube aunque se haga `git add .`.

### Paso 4. Compilar y ejecutar

Todos los comandos se ejecutan desde la **carpeta raíz del proyecto** (la que contiene `src`, `lib` y `config`), porque el programa busca `config/bd.config` con una ruta relativa.

**Windows (PowerShell o CMD):**

```
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java src/modelo/*.java src/estructuras/*.java src/datos/*.java src/servicio/*.java src/interfaz/*.java
java -cp "out;lib/postgresql-42.7.4.jar" Main
```

**Linux y macOS:**

```
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/postgresql-42.7.4.jar" Main
```

La única diferencia importante es el separador del classpath: `;` en Windows y `:` en Linux y macOS. `-encoding UTF-8` hace falta para que las tildes y la ñ de los mensajes se vean bien, porque en Windows `javac` usa por defecto otra codificación.

**Visual Studio Code:** abra la carpeta del proyecto, abra `src/Main.java` y pulse **Run**. El archivo `.vscode/settings.json` ya indica dónde están `src`, `test` y las librerías de `lib`.

---

## 4. Uso de la aplicación

En la pantalla inicial se elige el usuario y se escribe su contraseña. Estos usuarios de prueba los crea `sql/02_datos_prueba.sql`:

| Usuario | Contraseña | Rol |
|---|---|---|
| dueno | dueno123 | Dueño |
| almacenero | almacen123 | Almacenero |
| dependiente | venta123 | Dependiente |

Las contraseñas no se guardan tal cual: la columna `usuario.contrasenahash` guarda su resumen SHA-256 (64 caracteres hexadecimales). Al iniciar sesión se calcula el resumen de lo que se escribió y se compara con el guardado (clase `servicio.Seguridad`).

Para reproducir el ejemplo del enunciado:

1. Entre como **almacenero** y registre la entrada de 24 unidades de `ASE-004` del proveedor «Mipyme La Vega». La existencia pasa de 6 a 30.
2. Entre como **dependiente** y registre la venta de 2 unidades de `ELE-010`. La existencia queda en 1 y el nodo aparece marcado como bajo el mínimo.
3. Pulse **Guardar cambios** en cada sesión para escribir los movimientos en la base de datos.

---

## 5. Estructura del proyecto y capas

```
├─ src/
│   ├─ Main.java          punto de entrada
│   ├─ modelo/            entidades y enumeraciones (Producto, Proveedor, Usuario, MovimientoInvt, Estado, Rol...)
│   ├─ estructuras/       lista enlazada (Node, ListaProductos) y pila (IStack, LinkedStack) propias
│   ├─ datos/             acceso a datos con JDBC (ConexionBD y los DAO)
│   ├─ servicio/          InventarioService (reglas del negocio) y Seguridad (SHA-256)
│   └─ interfaz/          ventanas Swing
├─ test/                  pruebas JUnit 5 (estructuras/ y servicio/)
├─ sql/                   scripts de creación, datos de prueba y consultas
├─ config/
│   └─ bd.config.ejemplo  plantilla de la conexión (copiar como bd.config)
├─ docs/
│   ├─ diagramas/         modelo de Enterprise Architect, imágenes, informe de Ingeniería de Software y descripción del CU
│   ├─ presentacion/      archivo de la presentación del proyecto, Presentacion_Equipo3.pptx
│   └─ pruebas/           documento de casos de prueba de Registrar venta
├─ lib/                   driver de PostgreSQL y JUnit
└─ .vscode/               configuración del proyecto para VS Code
```

### Capas independientes

Cada capa es un paquete y solo conoce a las capas de abajo. Así se puede cambiar una sin tocar las demás: por ejemplo, la interfaz no sabe nada de SQL.

| Capa (paquete) | Responsabilidad |
|---|---|
| **Interfaz** (`interfaz`) | Ventanas Swing: inicio de sesión, ventana principal con el dibujo de la lista, formularios y reportes. Valida lo que escribe el usuario y muestra los mensajes. |
| **Servicio** (`servicio`) | `InventarioService` aplica las reglas del negocio: existencia suficiente, proveedor obligatorio en las entradas, precio de venta mayor que el de costo, etc. Coordina la lista en memoria, la pila de cambios y los DAO. |
| **Estructuras de datos** (`estructuras`) | Lista enlazada ordenada de productos y pila de cambios pendientes, sin `java.util`. |
| **Acceso a datos** (`datos`) | `ConexionBD` lee `config/bd.config` y abre la conexión. Los DAO (`ProductoDAO`, `ProveedorDAO`, `MovimientoDAO`, `UsuarioDAO`) son las únicas clases con SQL y usan `PreparedStatement`. |
| **Modelo** (`modelo`) | Entidades del dominio y enumeraciones, sin lógica de base de datos ni de interfaz. |

---

## 6. Estructuras de datos

Las dos estructuras están programadas con clases propias, a partir de nodos y referencias (`Node<E>`).

**Lista enlazada simple ordenada (`ListaProductos`):** guarda el catálogo en memoria, ordenado de forma ascendente por código. El orden se decide comparando los códigos lexicográficamente (`compareTo`).

| Operación | Cómo funciona |
|---|---|
| Insertar | Recorre la lista hasta la posición que corresponde al código y enlaza el nuevo nodo ahí. |
| Buscar | Es **recursiva** y aprovecha el orden: se detiene en cuanto encuentra un código mayor que el buscado. |
| Eliminar | Desenlaza el nodo del código indicado (al descontinuar un producto). |
| Actualizar existencia | Suma una cantidad positiva (entrada) o negativa (venta) e impide que la existencia quede negativa. |
| Bajo el mínimo / valor del inventario | Recorren la lista. El valor del inventario se calcula de forma recursiva, a precio de costo y de venta. |

**Pila de cambios pendientes (`LinkedStack`, interfaz `IStack`):** cada venta, entrada o ajuste se aplica en la lista y se apila como cambio sin guardar.

- **Deshacer** saca el último cambio, en orden LIFO (el último que entra es el primero que sale), y devuelve la existencia a su valor anterior.
- **Guardar** graba todos los cambios, del más antiguo al más reciente, en una sola transacción. Si algo falla se hace `rollback` y los cambios siguen pendientes.

Las operaciones del catálogo (registrar producto, precios, stock mínimo, descontinuar, proveedores) se guardan en la base de datos al momento. Para descontinuar hay que guardar o deshacer antes los cambios pendientes.

---

## 7. Ingeniería de software: diagramas

El análisis y el diseño se hicieron siguiendo el proceso **RUP**, con el CASE **Enterprise Architect**. Como caso de uso principal se eligió **Registrar venta**, y sus diagramas siguen el flujo a través de las capas de interfaz, servicio, estructuras de datos, acceso a datos y modelo.

- **Modelo completo:** `docs/diagramas/Inventario_Tienda.EAP`. Se abre con Enterprise Architect 15 o superior (*Open Project*).
- **Descripción expandida del caso de uso:** `docs/diagramas/CU Registrar venta descripcion.docx`.
- **Imágenes** (se ven sin Enterprise Architect), en `docs/diagramas/img/`:

| Diagrama | Imagen |
|---|---|
| Casos de uso del sistema | [01_diagrama_casos_de_uso.png](docs/diagramas/img/01_diagrama_casos_de_uso.png) |
| Clases del CU Registrar venta | [02_clases_registrar_venta.png](docs/diagramas/img/02_clases_registrar_venta.png) |
| Secuencia: Registrar venta | [03_secuencia_registrar_venta.png](docs/diagramas/img/03_secuencia_registrar_venta.png) |
| Secuencia: Deshacer último cambio | [04_secuencia_deshacer_ultimo_cambio.png](docs/diagramas/img/04_secuencia_deshacer_ultimo_cambio.png) |
| Secuencia: Guardar cambios | [05_secuencia_guardar_cambios.png](docs/diagramas/img/05_secuencia_guardar_cambios.png) |
| Entidad-relación | [06_entidad_relacion.png](docs/diagramas/img/06_entidad_relacion.png) |
| Modelo físico para PostgreSQL | [07_modelo_fisico_postgresql.png](docs/diagramas/img/07_modelo_fisico_postgresql.png) |

![Diagrama de casos de uso](docs/diagramas/img/01_diagrama_casos_de_uso.png)

---

## 8. Base de datos

La base `tienda` tiene cuatro tablas, normalizadas hasta la tercera forma normal: `producto`, `proveedor`, `usuario` y `movimiento`. Cada movimiento referencia al producto, al usuario que lo hizo y, si es una entrada, al proveedor. Las reglas del negocio que se pueden expresar en la base están como restricciones `CHECK`, claves primarias y claves foráneas: precio de venta mayor que el de costo, existencia no negativa, tipos válidos, proveedor obligatorio solo en las entradas, etc.

| Script | Contenido |
|---|---|
| `sql/01_crear_tablas.sql` | Creación de las tablas con sus restricciones de integridad |
| `sql/02_datos_prueba.sql` | Datos de prueba que reproducen el ejemplo del enunciado |
| `sql/03_consultas.sql` | 8 consultas con su resultado esperado: productos bajo el mínimo, valor del inventario, productos de una categoría, historial de un producto, entradas por proveedor, existencias, productos descontinuados y verificación del ejemplo |

---

## 9. Pruebas

### Ejecutar las pruebas

Desde la raíz del proyecto.

**Windows:**

```
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java src/modelo/*.java src/estructuras/*.java src/datos/*.java src/servicio/*.java src/interfaz/*.java test/estructuras/*.java test/servicio/*.java
java -jar lib/junit-platform-console-standalone-1.10.3.jar execute -cp "out;lib/postgresql-42.7.4.jar" --scan-classpath
```

**Linux y macOS:**

```
javac -encoding UTF-8 -cp "lib/*" -d out $(find src test -name "*.java")
java -jar lib/junit-platform-console-standalone-1.10.3.jar execute -cp "out:lib/postgresql-42.7.4.jar" --scan-classpath
```

Para ejecutar solo las pruebas que no usan la base de datos, añada al final `--exclude-classname ".*BDTest"`.

### Qué se prueba

Hay 111 pruebas JUnit 5. Incluyen los casos con la **estructura vacía** y con **un solo elemento** que pide la orientación.

| Clases | Qué prueban |
|---|---|
| `estructuras/ListaProductosTest`, `LinkedStackTest` | Todas las operaciones de la lista y de la pila: vacías, con un elemento y con varios |
| `estructuras/BuscarCajaBlancaTest`, `ActualizarExistenciaCajaBlancaTest`, `PopCajaBlancaTest` | Caja blanca: un caso por cada camino básico de esos métodos |
| `servicio/RegistrarVentaCajaBlancaTest`, `DeshacerCajaBlancaTest` | Caja blanca de los métodos del servicio |
| `servicio/CasosPruebaRegistrarVentaTest`, `CasosPruebaDeshacerCambioTest`, `CasosPruebaGuardarCambiosTest` | Caja negra: los casos de prueba del documento, uno por escenario del CU |
| `servicio/RegistrarVentaTest`, `PilaDeCambiosTest`, `SeguridadTest` | Validaciones de la venta, deshacer y descartar cambios, y el cifrado SHA-256 |
| `servicio/AutenticacionBDTest`, `RegistrarVentaBDTest`, `EntradaEjemploBDTest` | Pruebas con PostgreSQL. Usan productos temporales (`ZZZ-901`, `ZZZ-902`) que se borran al terminar, y si no hay conexión se omiten. |

### Documentación de las pruebas

`docs/pruebas/Casos de prueba Registrar venta.docx` documenta las pruebas de la funcionalidad Registrar venta.

---

## 10. Declaración sobre el uso de Inteligencia Artificial

Para este programa se utilizó Inteligencia Artificial para revisar el código, como apoyo en la realización de los casos de prueba y la construcción de la interfaz VentanaPrincipal y en la revisión y mejora de este README.

---

## 11. Ayuda

- **Problemas frecuentes:**
  - *«No se pudo conectar con la base de datos»*: compruebe que PostgreSQL está en marcha, que existe la base `tienda` y que los datos de `config/bd.config` son correctos.
  - *No encuentra `config/bd.config`*: ejecute los comandos desde la carpeta raíz del proyecto y compruebe que copió el archivo de ejemplo (paso 3).
  - *Tildes o «ñ» mal escritas en los mensajes*: compile con `-encoding UTF-8`.
  - *`ClassNotFoundException: org.postgresql.Driver`*: falta `lib/postgresql-42.7.4.jar` en el `-cp` al ejecutar.
- **Documentación:** la carpeta `docs/` tiene los diagramas, la descripción del caso de uso y los casos de prueba.
- **Presentación e informe:** consulta [la presentación del proyecto](docs/presentacion/Presentacion_Equipo3.pptx) para ver un resumen visual de sus objetivos, funcionalidades y resultados, y consulta [el informe de Ingeniería de Software](docs/diagramas/Informe_Ingenieria_Software_Equipo3.pdf) para revisar la documentación técnica del proyecto.

---
