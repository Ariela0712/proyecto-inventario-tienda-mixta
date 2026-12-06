INSERT INTO usuario (nombre, contrasenahash, rol) VALUES
	('dueno', '4b836c08c06bfbde770ff24fb83ad54a0214c79c7d834a3da9d3481778c1eb5c', 'DUENO'),
	('almacenero', '7439033334ff7f5d2d164c47fe54b5819c0f7cd1225ecbc3bbac5bc80206b01f', 'ALMACENERO'),
	('dependiente', 'bc431c22f966ff587d08bec8f58b97425d05c402e54c9052888b3a3ab1b7f7a3', 'DEPENDIENTE')
;

INSERT INTO proveedor (codprov, nomprov, tipo, telefono, direccion) VALUES
	('PRV-001', 'Mipyme La Vega', 'MIPYME', '52000001', 'Calle Martí #120, Pinar del Río'),
	('PRV-002', 'Juan Pérez Rodríguez', 'TRABAJADOR_CUENTA_PROPIA', '52000002', 'Calle Isabel Rubio #45, Pinar del Río'),
	('PRV-003', 'Empresa Comercializadora Occidente', 'ENTIDAD_ESTATAL', '48750003', 'Carretera Central km 3, Pinar del Río')
;

INSERT INTO producto (codigo, nombre, categoria, unidad, preciocosto, precioventa, existencia, stockmin, estado) VALUES
	('ELE-010', 'Audífonos', 'ELECTRONICA', 'unidad', 800, 1200, 3, 5, 'ACTIVO'),
	('ELE-003', 'Cargador USB', 'ELECTRONICA', 'unidad', 350, 550, 12, 4, 'ACTIVO'),
	('ROP-001', 'Camiseta de algodón', 'ROPA', 'unidad', 400, 650, 20, 8, 'ACTIVO'),
	('ROP-007', 'Pantalón de mezclilla', 'ROPA', 'unidad', 1200, 1800, 2, 5, 'ACTIVO'),
	('ROP-009', 'Gorra deportiva', 'ROPA', 'unidad', 250, 400, 0, 0, 'DESCONTINUADO'),
	('ASE-004', 'Jabón de baño', 'ASEO', 'unidad', 40, 60, 6, 10, 'ACTIVO'),
	('ASE-002', 'Detergente en polvo', 'ASEO', 'paquete', 150, 230, 26, 10, 'ACTIVO'),
	('DEP-001', 'Pelota de fútbol', 'DEPORTIVOS', 'unidad', 900, 1400, 7, 3, 'ACTIVO'),
	('DEP-005', 'Colchoneta de yoga', 'DEPORTIVOS', 'unidad', 1100, 1700, 4, 4, 'ACTIVO'),
	('ALI-001', 'Arroz', 'ALIMENTOS', 'libra', 45, 70, 148, 50, 'ACTIVO'),
	('ALI-006', 'Aceite de cocina', 'ALIMENTOS', 'litro', 300, 450, 0, 10, 'ACTIVO')
;

INSERT INTO movimiento (tipomov, cantidad, fecha, observacion, codigo, codprov, idusuario)
SELECT v.tipomov, v.cantidad, CAST(v.fecha AS timestamp), v.observacion, v.codigo, v.codprov, u.idusuario
FROM (VALUES
	('ENTRADA', 10, '2026-11-02 09:10:00', 'Compra inicial', 'ELE-010', 'PRV-003', 'almacenero'),
	('ENTRADA', 20, '2026-11-02 09:25:00', 'Compra inicial', 'ELE-003', 'PRV-003', 'almacenero'),
	('ENTRADA', 30, '2026-11-02 09:40:00', 'Compra inicial', 'ASE-004', 'PRV-001', 'almacenero'),
	('ENTRADA', 40, '2026-11-02 09:55:00', 'Compra inicial', 'ASE-002', 'PRV-001', 'almacenero'),
	('ENTRADA', 30, '2026-11-03 08:50:00', 'Compra inicial', 'ROP-001', 'PRV-002', 'almacenero'),
	('ENTRADA', 8, '2026-11-03 09:05:00', 'Compra inicial', 'ROP-007', 'PRV-002', 'almacenero'),
	('ENTRADA', 5, '2026-11-03 09:20:00', 'Compra inicial', 'ROP-009', 'PRV-002', 'almacenero'),
	('ENTRADA', 10, '2026-11-04 10:15:00', 'Compra inicial', 'DEP-001', 'PRV-003', 'almacenero'),
	('ENTRADA', 6, '2026-11-04 10:30:00', 'Compra inicial', 'DEP-005', 'PRV-003', 'almacenero'),
	('ENTRADA', 200, '2026-11-04 10:45:00', 'Compra inicial', 'ALI-001', 'PRV-002', 'almacenero'),
	('ENTRADA', 12, '2026-11-04 11:00:00', 'Compra inicial', 'ALI-006', 'PRV-002', 'almacenero'),
	('SALIDA', 3, '2026-11-05 11:20:00', 'Venta', 'ELE-010', NULL, 'dependiente'),
	('SALIDA', 5, '2026-11-06 15:30:00', 'Venta', 'ELE-003', NULL, 'dependiente'),
	('SALIDA', 12, '2026-11-06 10:00:00', 'Venta', 'ASE-004', NULL, 'dependiente'),
	('SALIDA', 6, '2026-11-07 10:10:00', 'Venta', 'ROP-001', NULL, 'dependiente'),
	('SALIDA', 5, '2026-11-08 13:45:00', 'Venta', 'ROP-007', NULL, 'dependiente'),
	('SALIDA', 30, '2026-11-08 09:30:00', 'Venta', 'ALI-001', NULL, 'dependiente'),
	('SALIDA', 10, '2026-11-09 11:10:00', 'Venta', 'ASE-002', NULL, 'dependiente'),
	('SALIDA', 5, '2026-11-10 14:00:00', 'Venta', 'ROP-009', NULL, 'dependiente'),
	('SALIDA', 3, '2026-11-11 17:20:00', 'Venta', 'DEP-001', NULL, 'dependiente'),
	('SALIDA', 2, '2026-11-12 16:05:00', 'Venta', 'ELE-010', NULL, 'dependiente'),
	('SALIDA', 8, '2026-11-12 10:25:00', 'Venta', 'ALI-006', NULL, 'dependiente'),
	('SALIDA', 8, '2026-11-13 16:20:00', 'Venta', 'ASE-004', NULL, 'dependiente'),
	('SALIDA', 3, '2026-11-14 12:15:00', 'Venta', 'ELE-003', NULL, 'dependiente'),
	('SALIDA', 4, '2026-11-15 17:00:00', 'Venta', 'ROP-001', NULL, 'dependiente'),
	('SALIDA', 5, '2026-11-16 15:50:00', 'Venta', 'ASE-002', NULL, 'dependiente'),
	('SALIDA', 20, '2026-11-16 09:45:00', 'Venta', 'ALI-001', NULL, 'dependiente'),
	('SALIDA', 2, '2026-11-17 13:10:00', 'Venta', 'DEP-005', NULL, 'dependiente'),
	('SALIDA', 2, '2026-11-18 10:40:00', 'Venta', 'ELE-010', NULL, 'dependiente'),
	('SALIDA', 1, '2026-11-19 11:30:00', 'Venta', 'ROP-007', NULL, 'dependiente'),
	('SALIDA', 4, '2026-11-20 12:00:00', 'Venta', 'ASE-004', NULL, 'dependiente'),
	('SALIDA', 4, '2026-11-21 16:40:00', 'Venta', 'ALI-006', NULL, 'dependiente'),
	('AJUSTE', 1, '2026-11-21 09:00:00', 'Corrección de inventario: unidad hallada en el almacén', 'ASE-002', NULL, 'dueno'),
	('AJUSTE', -2, '2026-11-22 08:30:00', 'Merma por humedad', 'ALI-001', NULL, 'dueno')
) AS v(tipomov, cantidad, fecha, observacion, codigo, codprov, usuario)
JOIN usuario u ON u.nombre = v.usuario
ORDER BY v.fecha
;
