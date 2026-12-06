/* ---------------------------------------------------------------- */
/*  03_consultas.sql                                                */
/*  Consultas de los reportes de la tienda mixta (PostgreSQL)       */
/*                                                                  */
/*  Ejecutar DESPUÉS de 01_crear_tablas.sql y 02_datos_prueba.sql.  */
/*  Ejecutar cada consulta por separado (selecciónala y ejecútala). */
/*                                                                  */
/*  Los "resultados esperados" corresponden a los datos de prueba   */
/*  tal como los deja 02_datos_prueba.sql, antes de usar el         */
/*  programa. En el programa Java los valores fijos (por ejemplo    */
/*  'ASEO' o 'ELE-010') serán parámetros (?) del PreparedStatement. */
/* ---------------------------------------------------------------- */


/* ================================================================ */
/* 1. Productos por debajo del stock mínimo (reposición)            */
/*    Reporte: "listado de los productos que están por debajo del   */
/*    stock mínimo". Solo productos activos.                        */
/* ================================================================ */
SELECT codigo, nombre, categoria, existencia, stockmin, (stockmin - existencia) AS faltante
FROM producto WHERE estado = 'ACTIVO' AND existencia < stockmin ORDER BY faltante DESC, codigo;

/* Resultado esperado (4 filas):
   ALI-006  Aceite de cocina       existencia 0   stockmin 10  faltante 10
   ASE-004  Jabón de baño          existencia 6   stockmin 10  faltante 4
   ROP-007  Pantalón de mezclilla  existencia 2   stockmin 5   faltante 3
   ELE-010  Audífonos              existencia 3   stockmin 5   faltante 2
   (DEP-005 tiene existencia 4 y mínimo 4: NO está por debajo, es igual.) */


/* ================================================================ */
/* 2. Valor total del inventario a precio de costo y de venta       */
/*    Reporte: "calcular el valor total del inventario tanto a      */
/*    precio de costo como a precio de venta". Solo activos.        */
/* ================================================================ */
SELECT SUM(existencia * preciocosto) AS valor_a_costo, SUM(existencia * precioventa) AS valor_a_venta
FROM producto WHERE estado = 'ACTIVO';

/* Resultado esperado (1 fila):
   valor_a_costo = 38500.00     valor_a_venta = 60100.00 */


/* ================================================================ */
/* 3. Productos de una categoría determinada                        */
/*    Reporte: "listar los productos de una categoría determinada". */
/*    Aquí la categoría es 'ASEO'; en Java será un parámetro (?).   */
/* ================================================================ */
SELECT codigo, nombre, unidad, preciocosto, precioventa, existencia, stockmin FROM producto
WHERE categoria = 'ASEO' AND estado = 'ACTIVO' ORDER BY codigo;

/* Resultado esperado (2 filas):
   ASE-002  Detergente en polvo  paquete  150  230  26  10
   ASE-004  Jabón de baño        unidad    40   60   6  10 */


/* ================================================================ */
/* 4. Historial de movimientos de un producto                       */
/*    Reporte: "consultar el historial de movimientos de cualquier  */
/*    producto". Aquí el producto es 'ELE-010'.                     */
/*    LEFT JOIN con proveedor porque solo las entradas lo tienen.   */
/* ================================================================ */
SELECT m.nummov, m.fecha, m.tipomov, m.cantidad, u.nombre  AS usuario, pr.nomprov AS proveedor, m.observacion
FROM movimiento m JOIN usuario u ON u.idusuario = m.idusuario LEFT JOIN proveedor pr ON pr.codprov = m.codprov
WHERE m.codigo = 'ELE-010' ORDER BY m.fecha, m.nummov;

/* Resultado esperado (4 filas, de la más antigua a la más reciente):
   2026-11-02 09:10  ENTRADA  10  almacenero  Empresa Comercializadora Occidente  Compra inicial
   2026-11-05 11:20  SALIDA    3  dependiente (sin proveedor)                      Venta
   2026-11-12 16:05  SALIDA    2  dependiente (sin proveedor)                      Venta
   2026-11-18 10:40  SALIDA    2  dependiente (sin proveedor)                      Venta
   (10 - 3 - 2 - 2 = 3, la existencia actual de ELE-010) */


/* ================================================================ */
/* 5. Entradas de mercancía por proveedor                           */
/*    Cuántas entradas y cuántas unidades ha aportado cada          */
/*    proveedor.                                                    */
/* ================================================================ */
SELECT pr.codprov, pr.nomprov, pr.tipo, COUNT(*)   AS num_entradas, SUM(m.cantidad) AS unidades_recibidas
FROM movimiento m JOIN proveedor pr ON pr.codprov = m.codprov
WHERE m.tipomov = 'ENTRADA' GROUP BY pr.codprov, pr.nomprov, pr.tipo ORDER BY unidades_recibidas DESC;

/* Resultado esperado (3 filas):
   PRV-002  Juan Pérez Rodríguez                  TRABAJADOR_CUENTA_PROPIA  5 entradas  255 unidades
   PRV-001  Mipyme La Vega                        MIPYME                    2 entradas   70 unidades
   PRV-003  Empresa Comercializadora Occidente    ENTIDAD_ESTATAL           4 entradas   46 unidades */


/* ================================================================ */
/* 6. Existencias de los productos activos                          */
/*    Consulta del dependiente ("consulta las existencias").        */
/*    Es también la consulta con la que el programa carga la lista  */
/*    enlazada en memoria al arrancar.                              */
/* ================================================================ */
SELECT codigo, nombre, categoria, unidad, preciocosto, precioventa,existencia, stockmin FROM producto
WHERE estado = 'ACTIVO' ORDER BY codigo;

/* Resultado esperado: 10 filas (todos los productos menos ROP-009,
   que está descontinuado). */


/* ================================================================ */
/* 7. Productos descontinuados                                      */
/*    Siguen en la base de datos porque tienen movimientos, pero    */
/*    no se cargan en la lista en memoria.                          */
/* ================================================================ */
SELECT p.codigo, p.nombre, p.estado, COUNT(m.nummov) AS cantidad_movimientos FROM producto p 
LEFT JOIN movimiento m ON m.codigo = p.codigo
WHERE p.estado = 'DESCONTINUADO' GROUP BY p.codigo, p.nombre, p.estado ORDER BY p.codigo;

/* Resultado esperado (1 fila):
   ROP-009  Gorra deportiva  DESCONTINUADO  2 movimientos */


/* ================================================================ */
/* 8. Verificación del ejemplo del enunciado                        */
/*    Ejecutar antes y después de hacer las dos operaciones en el   */
/*    programa:                                                     */
/*      - entrada de 24 unidades de ASE-004 («Mipyme La Vega»)      */
/*      - venta de 2 unidades de ELE-010                            */
/* ================================================================ */
SELECT codigo, nombre, existencia, stockmin,(existencia < stockmin) AS bajo_minimo FROM producto 
WHERE codigo IN ('ASE-004', 'ELE-010') ORDER BY codigo;

/* Antes:   ASE-004 existencia 6   bajo_minimo = true
            ELE-010 existencia 3   bajo_minimo = true
   Después: ASE-004 existencia 30  bajo_minimo = false
            ELE-010 existencia 1   bajo_minimo = true (en reposición) */
