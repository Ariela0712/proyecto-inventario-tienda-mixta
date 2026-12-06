DROP SEQUENCE IF EXISTS movimiento_nummov_seq
;

DROP SEQUENCE IF EXISTS usuario_idusuario_seq
;

DROP TABLE IF EXISTS Movimiento CASCADE
;

DROP TABLE IF EXISTS Producto CASCADE
;

DROP TABLE IF EXISTS Proveedor CASCADE
;

DROP TABLE IF EXISTS Usuario CASCADE
;

CREATE TABLE Movimiento
(
	nummov integer NOT NULL   DEFAULT NEXTVAL(('movimiento_nummov_seq'::text)::regclass),
	tipomov varchar(10) NOT NULL,
	cantidad integer NOT NULL,
	fecha timestamp without time zone NOT NULL   DEFAULT CURRENT_TIMESTAMP,
	observacion varchar(200) NULL,
	codigo varchar(10) NOT NULL,
	codprov varchar(10) NULL,
	idusuario integer NOT NULL
)
;

CREATE TABLE Producto
(
	codigo varchar(10) NOT NULL,
	nombre varchar(80) NOT NULL,
	categoria varchar(20) NOT NULL,
	unidad varchar(20) NOT NULL,
	preciocosto numeric(12,2) NOT NULL,
	precioventa numeric(12,2) NOT NULL,
	existencia integer NOT NULL   DEFAULT 0,
	stockmin integer NOT NULL   DEFAULT 0,
	estado varchar(15) NOT NULL   DEFAULT 'ACTIVO'
)
;

CREATE TABLE Proveedor
(
	codprov varchar(10) NOT NULL,
	nomprov varchar(80) NOT NULL,
	tipo varchar(30) NOT NULL,
	telefono varchar(20) NULL,
	direccion varchar(120) NULL
)
;

CREATE TABLE Usuario
(
	idusuario integer NOT NULL   DEFAULT NEXTVAL(('usuario_idusuario_seq'::text)::regclass),
	nombre varchar(50) NOT NULL,
	contrasenahash varchar(64) NOT NULL,
	rol varchar(15) NOT NULL
)
;

ALTER TABLE Movimiento ADD CONSTRAINT PK_Movimiento
	PRIMARY KEY (nummov)
;

ALTER TABLE Movimiento ADD CONSTRAINT CK_Movimiento_tipomov CHECK (tipomov IN ('ENTRADA','SALIDA','AJUSTE'))
;

ALTER TABLE Movimiento ADD CONSTRAINT CK_Movimiento_cantidad CHECK (cantidad <> 0)
;

ALTER TABLE Movimiento ADD CONSTRAINT CK_Movimiento_signo CHECK (tipomov = 'AJUSTE' OR cantidad > 0)
;

ALTER TABLE Movimiento ADD CONSTRAINT CK_Movimiento_proveedor CHECK ((tipomov = 'ENTRADA' AND codprov IS NOT NULL) OR (tipomov <> 'ENTRADA' AND codprov IS NULL))
;

CREATE INDEX IXFK_Movimiento_Proveedor ON Movimiento (codprov ASC)
;

CREATE INDEX IXFK_Movimiento_Usuario ON Movimiento (idusuario ASC)
;

CREATE INDEX IXFK_Producto_Movimiento ON Movimiento (codigo ASC)
;

ALTER TABLE Producto ADD CONSTRAINT PK_Producto
	PRIMARY KEY (codigo)
;

ALTER TABLE Producto ADD CONSTRAINT CK_Producto_categoria CHECK (categoria IN ('ELECTRONICA','ROPA','ASEO','DEPORTIVOS','ALIMENTOS'))
;

ALTER TABLE Producto ADD CONSTRAINT CK_Producto_preciocosto CHECK (preciocosto > 0)
;

ALTER TABLE Producto ADD CONSTRAINT CK_Producto_precios CHECK (precioventa > preciocosto)
;

ALTER TABLE Producto ADD CONSTRAINT CK_Producto_existencia CHECK (existencia >= 0)
;

ALTER TABLE Producto ADD CONSTRAINT CK_Producto_stockmin CHECK (stockmin >= 0)
;

ALTER TABLE Producto ADD CONSTRAINT CK_Producto_estado CHECK (estado IN ('ACTIVO','DESCONTINUADO'))
;

ALTER TABLE Proveedor ADD CONSTRAINT PK_Proveedor
	PRIMARY KEY (codprov)
;

ALTER TABLE Proveedor ADD CONSTRAINT CK_Proveedor_tipo CHECK (tipo IN ('MIPYME','TRABAJADOR_CUENTA_PROPIA','ENTIDAD_ESTATAL'))
;

ALTER TABLE Usuario ADD CONSTRAINT PK_Usuario
	PRIMARY KEY (idusuario)
;

ALTER TABLE Usuario 
  ADD CONSTRAINT UQ_Usuario_nombre UNIQUE (nombre)
;

ALTER TABLE Usuario ADD CONSTRAINT CK_Usuario_rol CHECK (rol IN ('DUENO', 'ALMACENERO', 'DEPENDIENTE'))
;

ALTER TABLE Usuario ADD CONSTRAINT CK_Usuario_contrasenahash CHECK (char_length(contrasenahash) = 64)
;

ALTER TABLE Movimiento ADD CONSTRAINT FK_Producto_Movimiento
	FOREIGN KEY (codigo) REFERENCES Producto (codigo) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE Movimiento ADD CONSTRAINT FK_Movimiento_Proveedor
	FOREIGN KEY (codprov) REFERENCES Proveedor (codprov) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE Movimiento ADD CONSTRAINT FK_Movimiento_Usuario
	FOREIGN KEY (idusuario) REFERENCES Usuario (idusuario) ON DELETE Restrict ON UPDATE No Action
;

CREATE SEQUENCE movimiento_nummov_seq INCREMENT 1 START 1
;

CREATE SEQUENCE usuario_idusuario_seq INCREMENT 1 START 1
;
