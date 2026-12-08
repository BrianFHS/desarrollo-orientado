CREATE DATABASE IF NOT EXISTS luz_escena CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE luz_escena;

-- Tabla organizadores --
CREATE TABLE IF NOT EXISTS organizadores (
    codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE
    ) ENGINE=InnoDB;

-- Tabla reservas --
CREATE TABLE IF NOT EXISTS reservas_iluminacion (
    codigo VARCHAR(8) PRIMARY KEY,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_jornadas INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    codigo_organizador VARCHAR(8) NOT NULL,
    CONSTRAINT fk_reserva_organizador
    FOREIGN KEY (codigo_organizador)
    REFERENCES organizadores(codigo)
    ) ENGINE=InnoDB;

-- Tabla focos led --
CREATE TABLE IF NOT EXISTS focos_led (
    codigo_reserva VARCHAR(8) PRIMARY KEY,
    potencia_watts INT NOT NULL,
    montaje VARCHAR(20) NOT NULL,
    CONSTRAINT fk_foco_reserva
    FOREIGN KEY (codigo_reserva)
    REFERENCES reservas_iluminacion(codigo)
    ) ENGINE=InnoDB;

-- Tabla proyectores --
CREATE TABLE IF NOT EXISTS proyectores (
    codigo_reserva VARCHAR(8) PRIMARY KEY,
    resolucion VARCHAR(20) NOT NULL,
    soporte VARCHAR(20) NOT NULL,
    CONSTRAINT fk_proyector_reserva
    FOREIGN KEY (codigo_reserva)
    REFERENCES reservas_iluminacion(codigo)
    ) ENGINE=InnoDB;

-- Insertar datos en organizadores --
INSERT INTO organizadores(codigo, nombre, correo) VALUES ('ENT-0001', 'Eventos HB', 'contacto@eventoshb.cl') ON DUPLICATE KEY UPDATE nombre = VALUES(nombre),correo = VALUES(correo);
INSERT INTO organizadores(codigo, nombre, correo) VALUES ('ENT-0002', 'DR Producciones', 'contacto@drproducciones.cl') ON DUPLICATE KEY UPDATE nombre = VALUES(nombre),correo = VALUES(correo);

-- Insertar datos reservas --
INSERT INTO reservas_iluminacion (codigo, descripcion, cantidad_jornadas, estado, codigo_organizador) VALUES ('LUZ-0001', 'Iluminación zona de prensa y entrevistas', 2, 'PENDIENTE', 'ENT-0001') ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), cantidad_jornadas = VALUES(cantidad_jornadas), estado = VALUES(estado), codigo_organizador = VALUES(codigo_organizador);
INSERT INTO reservas_iluminacion (codigo, descripcion, cantidad_jornadas, estado, codigo_organizador) VALUES ('LUZ-0002', 'Proyección presentación corporativa', 3, 'EN PROCESO', 'ENT-0001') ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), cantidad_jornadas = VALUES(cantidad_jornadas), estado = VALUES(estado), codigo_organizador = VALUES(codigo_organizador);
INSERT INTO reservas_iluminacion (codigo, descripcion, cantidad_jornadas, estado, codigo_organizador) VALUES ('LUZ-0003', 'Iluminación pasillo principal y acceso', 2, 'PENDIENTE', 'ENT-0002') ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), cantidad_jornadas = VALUES(cantidad_jornadas), estado = VALUES(estado), codigo_organizador = VALUES(codigo_organizador);
INSERT INTO reservas_iluminacion (codigo, descripcion, cantidad_jornadas, estado, codigo_organizador) VALUES ('LUZ-0004', 'Proyección material audiovisual', 1, 'FINALIZADO', 'ENT-0002') ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), cantidad_jornadas = VALUES(cantidad_jornadas), estado = VALUES(estado), codigo_organizador = VALUES(codigo_organizador);

-- Insertar datos especificos focos led --
INSERT INTO focos_led (codigo_reserva, potencia_watts, montaje) VALUES ('LUZ-0001', 10, 'Reforzado') ON DUPLICATE KEY UPDATE potencia_watts = VALUES(potencia_watts), montaje = VALUES(montaje);
INSERT INTO focos_led (codigo_reserva, potencia_watts, montaje) VALUES ('LUZ-0003', 50, 'Básico') ON DUPLICATE KEY UPDATE potencia_watts = VALUES(potencia_watts), montaje = VALUES(montaje);

-- Insertar datos especificos proyectores --
INSERT INTO proyectores (codigo_reserva, resolucion, soporte) VALUES ('LUZ-0002', 'Full HD', 'Tripode') ON DUPLICATE KEY UPDATE resolucion = VALUES(resolucion), soporte = VALUES(soporte);
INSERT INTO proyectores (codigo_reserva, resolucion, soporte) VALUES ('LUZ-0004', 'HD', 'Mesa') ON DUPLICATE KEY UPDATE resolucion = VALUES(resolucion), soporte = VALUES(soporte);

-- SELECT --
SELECT * FROM organizadores;
SELECT * FROM reservas_iluminacion;
SELECT * FROM focos_led;
SELECT * FROM proyectores;