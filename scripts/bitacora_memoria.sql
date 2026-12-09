DROP DATABASE IF EXISTS bitacora_memoria;
CREATE DATABASE bitacora_memoria CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE bitacora_memoria;

CREATE TABLE tipo_producto (
                               id_tipo      INT          NOT NULL,
                               descripcion  VARCHAR(30)  NOT NULL,
                               CONSTRAINT pk_tipo_producto PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_producto_descripcion UNIQUE (descripcion)
);

INSERT INTO tipo_producto (id_tipo, descripcion) VALUES
                                                     (1, 'Libro'),
                                                     (2, 'Comic'),
                                                     (3, 'Periódico');

CREATE TABLE producto (
                          id                 INT           NOT NULL AUTO_INCREMENT,
                          id_tipo            INT           NOT NULL,
                          titulo             VARCHAR(150)  NOT NULL,
                          anio               INT           NOT NULL,
                          precio_base        DECIMAL(10,2) NOT NULL,
                          stock              INT           NOT NULL,
                          autor              VARCHAR(100)  NULL,
                          serie              VARCHAR(100)  NULL,
                          numero_edicion     INT           NULL,
                          nombre_diario      VARCHAR(100)  NULL,
                          edicion_rescatada  BOOLEAN       NULL,
                          CONSTRAINT pk_producto PRIMARY KEY (id),
                          CONSTRAINT fk_producto_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_producto (id_tipo),
                          CONSTRAINT ck_producto_precio_base CHECK (precio_base > 0),
                          CONSTRAINT ck_producto_stock CHECK (stock >= 0)
);

CREATE TABLE cliente (
                         id      INT          NOT NULL AUTO_INCREMENT,
                         nombre  VARCHAR(100) NOT NULL,
                         correo  VARCHAR(120) NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (id),
                         CONSTRAINT uq_cliente_correo UNIQUE (correo)
);

CREATE TABLE venta (
                       id               INT           NOT NULL AUTO_INCREMENT,
                       id_cliente       INT           NOT NULL,
                       id_producto      INT           NOT NULL,
                       cantidad         INT           NOT NULL,
                       precio_unitario  DECIMAL(10,2) NOT NULL,
                       fecha            DATETIME      NOT NULL,
                       CONSTRAINT pk_venta PRIMARY KEY (id),
                       CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
                       CONSTRAINT fk_venta_producto FOREIGN KEY (id_producto) REFERENCES producto (id),
                       CONSTRAINT ck_venta_cantidad CHECK (cantidad > 0),
                       CONSTRAINT ck_venta_precio_unitario CHECK (precio_unitario > 0)
);