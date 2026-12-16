CREATE DATABASE IF NOT EXISTS rentacar_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE rentacar_db;

DROP TABLE IF EXISTS vehiculo;
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
    rut VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    licencia VARCHAR(20) NOT NULL
);

CREATE TABLE vehiculo (
    patente VARCHAR(10) PRIMARY KEY,
    tipo_vehiculo VARCHAR(20) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    precio_dia INT NOT NULL,
    dato_extra INT NOT NULL,
    rut_cliente VARCHAR(15) NULL,
    CONSTRAINT fk_vehiculo_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente(rut)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);

INSERT INTO cliente (rut, nombre, licencia) VALUES
('18.456.789-2', 'Camila Soto', 'Clase B'),
('19.876.543-K', 'Matías Rojas', 'Clase C');

INSERT INTO vehiculo (patente, tipo_vehiculo, marca, modelo, precio_dia, dato_extra, rut_cliente) VALUES
('BBCL-21', 'AUTO', 'Toyota', 'Yaris', 35000, 4, NULL),
('KLPW-88', 'AUTO', 'Hyundai', 'Tucson', 55000, 5, '18.456.789-2'),
('MT-4021', 'MOTO', 'Yamaha', 'MT-03', 28000, 321, NULL),
('MT-9055', 'MOTO', 'Honda', 'CB500F', 34000, 471, '19.876.543-K');