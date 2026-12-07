-- Ejecutar una sola vez para crear la base de datos
CREATE DATABASE IF NOT EXISTS incondo
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE incondo;

-- Usuario de la aplicacion
CREATE USER IF NOT EXISTS 'usuario_incondo'@'localhost' IDENTIFIED BY 'la_Clave';
GRANT SELECT, INSERT, UPDATE, DELETE ON incondo.* TO 'usuario_incondo'@'localhost';

CREATE TABLE tipo_condominio (
  id_tipo_condominio INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  nombre_en VARCHAR(80) NOT NULL,
  PRIMARY KEY (id_tipo_condominio), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE condominio (
  id_condominio INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  id_tipo_condominio INT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1)),
  PRIMARY KEY (id_condominio), UNIQUE (nombre),
  FOREIGN KEY (id_tipo_condominio) REFERENCES tipo_condominio(id_tipo_condominio),
  CHECK (CHAR_LENGTH(TRIM(nombre)) > 0)
) ENGINE=InnoDB;

CREATE TABLE cuenta (
  id_cuenta INT NOT NULL AUTO_INCREMENT,
  correo VARCHAR(150) NOT NULL,
  contrasena VARCHAR(255) NOT NULL,
  cedula VARCHAR(30) NULL,
  nombre VARCHAR(150) NULL,
  super_admin BOOLEAN NOT NULL DEFAULT FALSE CHECK (super_admin IN (0,1)),
  PRIMARY KEY (id_cuenta), UNIQUE (correo),
  CHECK ((super_admin AND nombre IS NOT NULL) OR (NOT super_admin AND cedula IS NOT NULL))
) ENGINE=InnoDB;

CREATE TABLE persona (
  id_condominio INT NOT NULL,
  id_persona INT NOT NULL AUTO_INCREMENT,
  cedula VARCHAR(30) NOT NULL,
  nombre_completo VARCHAR(150) NOT NULL,
  telefono VARCHAR(30) NULL,
  correo VARCHAR(150) NULL,
  PRIMARY KEY (id_persona), UNIQUE (id_condominio,id_persona), UNIQUE (id_condominio,cedula),
  FOREIGN KEY (id_condominio) REFERENCES condominio(id_condominio),
  CHECK (CHAR_LENGTH(TRIM(cedula)) > 0),
  CHECK (cedula = REPLACE(REPLACE(cedula,'-',''),' ','')),
  CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0)
) ENGINE=InnoDB;

CREATE TABLE rol (
  id_rol INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(40) NOT NULL,
  PRIMARY KEY (id_rol), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  id_persona INT NOT NULL,
  id_cuenta INT NOT NULL,
  id_condominio INT NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1)),
  PRIMARY KEY (id_usuario), UNIQUE (id_persona), UNIQUE (id_cuenta,id_condominio),
  FOREIGN KEY (id_condominio,id_persona) REFERENCES persona(id_condominio,id_persona),
  FOREIGN KEY (id_cuenta) REFERENCES cuenta(id_cuenta)
) ENGINE=InnoDB;

CREATE TABLE usuario_rol (
  id_usuario_rol INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL, id_rol INT NOT NULL,
  PRIMARY KEY (id_usuario_rol), UNIQUE (id_usuario,id_rol),
  FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
  FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
) ENGINE=InnoDB;

CREATE TABLE puesto (
  id_puesto INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(60) NOT NULL,
  PRIMARY KEY (id_puesto), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE turno (
  id_turno INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(60) NOT NULL,
  hora_inicio TIME NOT NULL, hora_fin TIME NOT NULL,
  PRIMARY KEY (id_turno), UNIQUE (nombre), CHECK (hora_inicio <> hora_fin)
) ENGINE=InnoDB;

CREATE TABLE empleado (
  id_empleado INT NOT NULL AUTO_INCREMENT, id_persona INT NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1)),
  PRIMARY KEY (id_empleado), UNIQUE (id_persona),
  FOREIGN KEY (id_persona) REFERENCES persona(id_persona)
) ENGINE=InnoDB;

CREATE TABLE empleado_puesto (
  id_empleado_puesto INT NOT NULL AUTO_INCREMENT,
  id_empleado INT NOT NULL, id_puesto INT NOT NULL, id_turno INT NOT NULL,
  PRIMARY KEY (id_empleado_puesto), UNIQUE (id_empleado,id_puesto,id_turno),
  FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado),
  FOREIGN KEY (id_puesto) REFERENCES puesto(id_puesto),
  FOREIGN KEY (id_turno) REFERENCES turno(id_turno)
) ENGINE=InnoDB;

CREATE TABLE torre (
  id_condominio INT NOT NULL,
  id_torre INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(60) NOT NULL,
  PRIMARY KEY (id_torre), UNIQUE (id_condominio,id_torre), UNIQUE (id_condominio,nombre),
  FOREIGN KEY (id_condominio) REFERENCES condominio(id_condominio)
) ENGINE=InnoDB;

CREATE TABLE tipo_filial (
  id_tipo_filial INT NOT NULL AUTO_INCREMENT,
  id_condominio INT NOT NULL,
  nombre VARCHAR(80) NOT NULL,
  nombre_en VARCHAR(80) NULL,
  PRIMARY KEY (id_tipo_filial),
  UNIQUE (id_condominio,id_tipo_filial),
  UNIQUE (id_condominio,nombre),
  FOREIGN KEY (id_condominio) REFERENCES condominio(id_condominio),
  CHECK (CHAR_LENGTH(TRIM(nombre)) > 0)
) ENGINE=InnoDB;

CREATE TABLE filial (
  id_condominio INT NOT NULL,
  id_filial INT NOT NULL AUTO_INCREMENT, numero VARCHAR(30) NOT NULL,
  id_torre INT NOT NULL, id_tipo_filial INT NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1)),
  PRIMARY KEY (id_filial), UNIQUE (id_condominio,numero),
  FOREIGN KEY (id_condominio) REFERENCES condominio(id_condominio),
  FOREIGN KEY (id_condominio,id_torre) REFERENCES torre(id_condominio,id_torre),
  FOREIGN KEY (id_condominio,id_tipo_filial) REFERENCES tipo_filial(id_condominio,id_tipo_filial),
  CHECK (CHAR_LENGTH(TRIM(numero)) > 0)
) ENGINE=InnoDB;

CREATE TABLE tipo_relacion (
  id_tipo_relacion INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(40) NOT NULL,
  PRIMARY KEY (id_tipo_relacion), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE persona_filial (
  id_persona_filial INT NOT NULL AUTO_INCREMENT,
  id_persona INT NOT NULL, id_filial INT NOT NULL,
  id_tipo_relacion INT NOT NULL, vive_en_filial BOOLEAN NOT NULL DEFAULT FALSE CHECK (vive_en_filial IN (0,1)),
  PRIMARY KEY (id_persona_filial), UNIQUE (id_persona,id_filial),
  FOREIGN KEY (id_persona) REFERENCES persona(id_persona),
  FOREIGN KEY (id_filial) REFERENCES filial(id_filial),
  FOREIGN KEY (id_tipo_relacion) REFERENCES tipo_relacion(id_tipo_relacion)
) ENGINE=InnoDB;

CREATE TABLE alquiler (
  id_alquiler INT NOT NULL AUTO_INCREMENT, id_filial INT NOT NULL,
  fecha_inicio DATE NOT NULL, fecha_fin DATE NOT NULL,
  fecha_salida DATE NULL, monto_mensual DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id_alquiler), UNIQUE (id_filial,fecha_inicio),
  FOREIGN KEY (id_filial) REFERENCES filial(id_filial),
  CHECK (fecha_fin > fecha_inicio),
  CHECK (fecha_salida IS NULL OR fecha_salida >= fecha_inicio),
  CHECK (monto_mensual > 0)
) ENGINE=InnoDB;

CREATE TABLE alquiler_inquilino (
  id_alquiler_inquilino INT NOT NULL AUTO_INCREMENT,
  id_alquiler INT NOT NULL, id_persona INT NOT NULL,
  PRIMARY KEY (id_alquiler_inquilino), UNIQUE (id_alquiler,id_persona),
  FOREIGN KEY (id_alquiler) REFERENCES alquiler(id_alquiler),
  FOREIGN KEY (id_persona) REFERENCES persona(id_persona)
) ENGINE=InnoDB;

CREATE TABLE vehiculo (
  id_condominio INT NOT NULL,
  id_vehiculo INT NOT NULL AUTO_INCREMENT, placa VARCHAR(20) NOT NULL,
  marca VARCHAR(60) NULL, modelo VARCHAR(60) NULL, color VARCHAR(40) NULL,
  PRIMARY KEY (id_vehiculo), UNIQUE (id_condominio,placa),
  FOREIGN KEY (id_condominio) REFERENCES condominio(id_condominio),
  CHECK (CHAR_LENGTH(TRIM(placa)) > 0)
) ENGINE=InnoDB;

CREATE TABLE vehiculo_filial (
  id_vehiculo_filial INT NOT NULL AUTO_INCREMENT,
  id_vehiculo INT NOT NULL, id_persona INT NOT NULL, id_filial INT NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1)),
  PRIMARY KEY (id_vehiculo_filial), UNIQUE (id_vehiculo),
  FOREIGN KEY (id_vehiculo) REFERENCES vehiculo(id_vehiculo),
  FOREIGN KEY (id_persona) REFERENCES persona(id_persona),
  FOREIGN KEY (id_filial) REFERENCES filial(id_filial)
) ENGINE=InnoDB;

CREATE TABLE visitante (
  id_visitante INT NOT NULL AUTO_INCREMENT, id_persona INT NOT NULL,
  PRIMARY KEY (id_visitante), UNIQUE (id_persona),
  FOREIGN KEY (id_persona) REFERENCES persona(id_persona)
) ENGINE=InnoDB;

CREATE TABLE visita (
  id_visita INT NOT NULL AUTO_INCREMENT, id_visitante INT NOT NULL,
  id_filial INT NOT NULL, id_empleado_puesto INT NOT NULL,
  id_vehiculo INT NULL,
  fecha_ingreso DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_salida DATETIME NULL,
  PRIMARY KEY (id_visita), UNIQUE (id_visitante,fecha_ingreso),
  FOREIGN KEY (id_visitante) REFERENCES visitante(id_visitante),
  FOREIGN KEY (id_filial) REFERENCES filial(id_filial),
  FOREIGN KEY (id_empleado_puesto) REFERENCES empleado_puesto(id_empleado_puesto),
  FOREIGN KEY (id_vehiculo) REFERENCES vehiculo(id_vehiculo),
  CHECK (fecha_salida IS NULL OR fecha_salida >= fecha_ingreso)
) ENGINE=InnoDB;

CREATE TABLE tipo_parqueo (
  id_tipo_parqueo INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(30) NOT NULL,
  PRIMARY KEY (id_tipo_parqueo), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE parqueo (
  id_condominio INT NOT NULL,
  id_parqueo INT NOT NULL AUTO_INCREMENT, codigo VARCHAR(30) NOT NULL,
  id_tipo_parqueo INT NOT NULL, activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1)),
  PRIMARY KEY (id_parqueo), UNIQUE (id_condominio,codigo),
  FOREIGN KEY (id_condominio) REFERENCES condominio(id_condominio),
  FOREIGN KEY (id_tipo_parqueo) REFERENCES tipo_parqueo(id_tipo_parqueo)
) ENGINE=InnoDB;

CREATE TABLE parqueo_filial (
  id_parqueo_filial INT NOT NULL AUTO_INCREMENT,
  id_parqueo INT NOT NULL, id_filial INT NOT NULL,
  PRIMARY KEY (id_parqueo_filial), UNIQUE (id_parqueo),
  FOREIGN KEY (id_parqueo) REFERENCES parqueo(id_parqueo),
  FOREIGN KEY (id_filial) REFERENCES filial(id_filial)
) ENGINE=InnoDB;

CREATE TABLE visita_parqueo (
  id_visita_parqueo INT NOT NULL AUTO_INCREMENT,
  id_visita INT NOT NULL, id_parqueo INT NOT NULL,
  PRIMARY KEY (id_visita_parqueo), UNIQUE (id_visita),
  FOREIGN KEY (id_visita) REFERENCES visita(id_visita),
  FOREIGN KEY (id_parqueo) REFERENCES parqueo(id_parqueo)
) ENGINE=InnoDB;

CREATE TABLE area_comun (
  id_condominio INT NOT NULL,
  id_area_comun INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(100) NOT NULL,
  descripcion TEXT NOT NULL, capacidad INT NOT NULL,
  hora_apertura TIME NOT NULL, hora_cierre TIME NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1)),
  PRIMARY KEY (id_area_comun), UNIQUE (id_condominio,nombre),
  FOREIGN KEY (id_condominio) REFERENCES condominio(id_condominio),
  CHECK (capacidad > 0),
  CHECK (hora_cierre > hora_apertura)
) ENGINE=InnoDB;

CREATE TABLE estado_reporte (
  id_estado_reporte INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(30) NOT NULL,
  PRIMARY KEY (id_estado_reporte), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE reporte_mantenimiento (
  id_reporte_mantenimiento INT NOT NULL AUTO_INCREMENT, id_persona INT NOT NULL,
  id_filial INT NULL, id_area_comun INT NULL,
  descripcion TEXT NOT NULL, ruta_imagen VARCHAR(1024) NULL,
  fecha_reporte DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_estado_reporte INT NOT NULL DEFAULT 1, id_empleado_puesto INT NULL,
  fecha_cierre DATETIME NULL, solucion TEXT NULL,
  PRIMARY KEY (id_reporte_mantenimiento),
  FOREIGN KEY (id_persona) REFERENCES persona(id_persona),
  FOREIGN KEY (id_filial) REFERENCES filial(id_filial),
  FOREIGN KEY (id_area_comun) REFERENCES area_comun(id_area_comun),
  FOREIGN KEY (id_estado_reporte) REFERENCES estado_reporte(id_estado_reporte),
  FOREIGN KEY (id_empleado_puesto) REFERENCES empleado_puesto(id_empleado_puesto),
  CHECK ((id_filial IS NOT NULL AND id_area_comun IS NULL) OR
         (id_filial IS NULL AND id_area_comun IS NOT NULL)),
  CHECK (fecha_cierre IS NULL OR fecha_cierre >= fecha_reporte)
) ENGINE=InnoDB;

CREATE TABLE estado_reserva (
  id_estado_reserva INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(30) NOT NULL,
  PRIMARY KEY (id_estado_reserva), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE reserva (
  id_reserva INT NOT NULL AUTO_INCREMENT, id_persona INT NOT NULL,
  id_area_comun INT NOT NULL, fecha DATE NOT NULL,
  hora_inicio TIME NOT NULL, hora_fin TIME NOT NULL,
  id_estado_reserva INT NOT NULL DEFAULT 1,
  PRIMARY KEY (id_reserva),
  FOREIGN KEY (id_persona) REFERENCES persona(id_persona),
  FOREIGN KEY (id_area_comun) REFERENCES area_comun(id_area_comun),
  FOREIGN KEY (id_estado_reserva) REFERENCES estado_reserva(id_estado_reserva),
  CHECK (hora_fin > hora_inicio)
) ENGINE=InnoDB;

CREATE TABLE prioridad_nota (
  id_prioridad_nota INT NOT NULL AUTO_INCREMENT, nombre VARCHAR(30) NOT NULL,
  PRIMARY KEY (id_prioridad_nota), UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE nota_guarda (
  id_nota_guarda INT NOT NULL AUTO_INCREMENT, id_empleado_puesto INT NOT NULL,
  texto TEXT NOT NULL, id_prioridad_nota INT NOT NULL,
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_empleado_atendio INT NULL, fecha_atencion DATETIME NULL,
  PRIMARY KEY (id_nota_guarda),
  FOREIGN KEY (id_empleado_puesto) REFERENCES empleado_puesto(id_empleado_puesto),
  FOREIGN KEY (id_prioridad_nota) REFERENCES prioridad_nota(id_prioridad_nota),
  FOREIGN KEY (id_empleado_atendio) REFERENCES empleado_puesto(id_empleado_puesto),
  CHECK ((id_empleado_atendio IS NULL AND fecha_atencion IS NULL) OR
         (id_empleado_atendio IS NOT NULL AND fecha_atencion IS NOT NULL)),
  CHECK (fecha_atencion IS NULL OR fecha_atencion >= fecha_registro)
) ENGINE=InnoDB;

-- Indices de busqueda
CREATE INDEX ix_persona_nombre ON persona(nombre_completo);

CREATE INDEX ix_alquiler_periodo ON alquiler(id_filial,fecha_inicio,fecha_fin);

CREATE INDEX ix_visita_dentro ON visita(id_visitante,fecha_salida);

CREATE INDEX ix_reserva_horario ON reserva(id_area_comun,fecha,hora_inicio,hora_fin);

-- Catalogos
INSERT INTO rol(nombre) VALUES ('Administrador'),('Guarda'),('Residente');

INSERT INTO puesto(nombre) VALUES ('Seguridad'),('Limpieza'),('Mantenimiento'),('Administracion');

INSERT INTO turno(nombre,hora_inicio,hora_fin) VALUES
 ('Diurno','06:00','14:00'),('Tarde','14:00','22:00'),('Noche','22:00','06:00');

INSERT INTO tipo_relacion(nombre) VALUES ('Propietario'),('Residente');

INSERT INTO tipo_parqueo(nombre) VALUES ('Residente'),('Visita');

INSERT INTO estado_reporte(nombre) VALUES ('Pendiente'),('En proceso'),('Finalizado');

INSERT INTO estado_reserva(nombre) VALUES ('Confirmada'),('Cancelada');

INSERT INTO prioridad_nota(nombre) VALUES ('Normal'),('Urgente');

-- Condominios ficticios para probar el sistema
INSERT INTO tipo_condominio(id_tipo_condominio,nombre,nombre_en) VALUES
 (1,'Casas','Houses'),
 (2,'Torres de apartamentos','Apartment towers'),
 (3,'Complejo mixto','Mixed development');

INSERT INTO condominio(id_condominio,nombre,id_tipo_condominio,activo) VALUES
 (1,'Torres del Este',2,TRUE),
 (2,'Condominio Senderos del Valle',1,TRUE),
 (3,'Residencial Lomas del Parque',3,TRUE),
 (4,'Residencial Las Acacias',1,FALSE);

INSERT INTO tipo_filial(id_tipo_filial,id_condominio,nombre,nombre_en) VALUES
 (101,1,'Apartamento de 2 habitaciones','2-bedroom apartment'),
 (102,1,'Apartamento de 3 habitaciones','3-bedroom apartment'),
 (103,1,'Estudio','Studio'),
 (201,2,'Casa de una planta','One-story house'),
 (202,2,'Casa de dos plantas','Two-story house'),
 (301,3,'Apartamento de 2 habitaciones','2-bedroom apartment'),
 (302,3,'Casa adosada','Townhouse'),
 (401,4,'Casa de una planta','One-story house');

INSERT INTO torre(id_torre,id_condominio,nombre) VALUES
 (101,1,'Torre Cedro'),(102,1,'Torre Cipres'),
 (201,2,'Bloque Robles'),(202,2,'Bloque Guayacanes'),
 (301,3,'Torre Colibri'),(302,3,'Sector Casas'),
 (401,4,'Bloque Acacias');

INSERT INTO filial(id_filial,id_condominio,numero,id_torre,id_tipo_filial,activo) VALUES
 (101,1,'A-101',101,101,TRUE),
 (102,1,'A-102',101,101,TRUE),
 (103,1,'A-201',101,102,TRUE),
 (104,1,'B-301',102,103,TRUE),
 (105,1,'B-302',102,102,FALSE),
 (201,2,'C-01',201,201,TRUE),
 (202,2,'C-02',201,202,TRUE),
 (203,2,'G-01',202,201,TRUE),
 (204,2,'G-02',202,202,TRUE),
 (301,3,'A-101',301,301,TRUE),
 (302,3,'A-102',301,301,TRUE),
 (303,3,'Casa 01',302,302,TRUE),
 (304,3,'Casa 02',302,302,TRUE),
 (401,4,'C-01',401,401,TRUE);

-- Personas, empleados y relaciones con filiales
INSERT INTO persona(id_persona,id_condominio,cedula,nombre_completo,telefono,correo) VALUES
 (101,1,'999000001','Laura Mendez','80000001','administracion.condominio01@mail.com'),
 (102,1,'999000002','Daniel Castro','80000002','seguridad.condominio01@mail.com'),
 (103,1,'112340567','Ana Vargas Soto','88881234','ana.vargas@mail.com'),
 (104,1,'204560789','Luis Herrera Mora','87774521','luis.herrera@mail.com'),
 (105,1,'109870654','Sofia Chaves Rojas','86549102','sofia.chaves@mail.com'),
 (106,1,'910001006','Irene Salas Alfaro','80001006','irene@mail.com'),
 (107,1,'910001007','Alonso Arias Vega',NULL,NULL),
 (108,1,'910001008','Diego Soto Madrigal',NULL,NULL),
 (201,2,'910002001','Patricia Solano Rojas','80002001','administracion.condominio02@mail.com'),
 (202,2,'910002002','Marco Mora Jimenez','80002002','seguridad.condominio02@mail.com'),
 (203,2,'910002003','Daniela Mora Vargas','80002003','daniela.mora@mail.com'),
 (204,2,'910002004','Miguel Rojas Castro','80002004','miguel.rojas@mail.com'),
 (205,2,'910002005','Hector Campos Arias','80002005','hector@mail.com'),
 (206,2,'910002006','Camila Jimenez Solis',NULL,NULL),
 (207,2,'910002007','Diego Ramirez Sanchez','80002007','diego@mail.com'),
 (301,3,'910003001','Valeria Alvarado Leon','80003001','administracion.condominio03@mail.com'),
 (302,3,'910003002','Esteban Cordero Ruiz','80003002','seguridad.condominio03@mail.com'),
 (303,3,'109870654','Sofia Chaves Rojas','80003003','sofia.contacto@mail.com'),
 (304,3,'910003004','Natalia Leon Alpizar','80003004','natalia.leon@mail.com'),
 (305,3,'910003005','David Rodriguez Soto','80003005','david@mail.com'),
 (306,3,'910003006','Omar Aguilar Diaz',NULL,NULL),
 (307,3,'999000001','Laura Mendez','80003007','laura.mendez@mail.com'),
 (401,4,'910004001','Elena Quesada Vargas','80004001','administracion.condominio04@mail.com');

INSERT INTO persona_filial(id_persona,id_filial,id_tipo_relacion,vive_en_filial) VALUES
 (103,101,1,TRUE),(105,101,1,FALSE),(103,102,1,FALSE),
 (104,103,1,TRUE),(201,203,1,TRUE),(203,201,1,TRUE),(204,202,1,FALSE),
 (207,204,1,TRUE),(303,301,1,FALSE),(304,303,1,TRUE),(307,304,1,TRUE),(401,401,1,TRUE);

INSERT INTO empleado(id_empleado,id_persona,activo) VALUES
 (101,101,TRUE),(102,102,TRUE),(105,105,TRUE),(106,106,TRUE),
 (201,201,TRUE),(202,202,TRUE),(205,205,TRUE),
 (301,301,TRUE),(302,302,TRUE),(305,305,TRUE);

INSERT INTO empleado_puesto(id_empleado_puesto,id_empleado,id_puesto,id_turno) VALUES
 (1011,101,4,1),(1012,101,4,2),(1013,101,4,3),
 (1021,102,1,1),(1022,102,1,2),(1023,102,1,3),
 (1051,105,1,1),(1052,105,1,2),(1053,105,1,3),(1061,106,3,1),
 (2011,201,4,1),(2012,201,4,2),(2013,201,4,3),
 (2021,202,1,1),(2022,202,1,2),(2023,202,1,3),(2051,205,3,1),
 (3011,301,4,1),(3012,301,4,2),(3013,301,4,3),
 (3021,302,1,1),(3022,302,1,2),(3023,302,1,3),(3051,305,3,1);

-- Alquiler vigente, cerrado y programado
SET @ahora = CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00');
SET @hoy = DATE(@ahora);

INSERT INTO alquiler(id_alquiler,id_filial,fecha_inicio,fecha_fin,fecha_salida,monto_mensual) VALUES
 (101,102,DATE_SUB(@hoy, INTERVAL 45 DAY),DATE_ADD(@hoy, INTERVAL 135 DAY),NULL,410000),
 (102,102,DATE_SUB(@hoy, INTERVAL 365 DAY),DATE_SUB(@hoy, INTERVAL 65 DAY),DATE_SUB(@hoy, INTERVAL 70 DAY),370000),
 (201,202,DATE_ADD(@hoy, INTERVAL 10 DAY),DATE_ADD(@hoy, INTERVAL 190 DAY),NULL,525000),
 (301,302,DATE_SUB(@hoy, INTERVAL 12 DAY),DATE_ADD(@hoy, INTERVAL 168 DAY),NULL,395000);

INSERT INTO alquiler_inquilino(id_alquiler,id_persona) VALUES
 (101,104),(101,105),(102,105),(201,203),(301,304);

-- Vehiculos, visitas y parqueos
INSERT INTO vehiculo(id_vehiculo,id_condominio,placa,marca,modelo,color) VALUES
 (101,1,'DEMO101','Toyota','Yaris','Gris'),
 (102,1,'DEMO102','Hyundai','Accent','Blanco'),
 (103,1,'DEMO103','Suzuki','Vitara','Azul'),
 (201,2,'DEMO201','Nissan','Versa','Plata'),
 (301,3,'DEMO301','Honda','CR-V','Negro'),
 (302,3,'DEMO302','Kia','Rio','Rojo');

INSERT INTO vehiculo_filial(id_vehiculo,id_persona,id_filial,activo) VALUES
 (101,103,101,TRUE),(102,104,103,FALSE),(201,203,201,TRUE),(301,304,303,TRUE);

INSERT INTO parqueo(id_parqueo,id_condominio,codigo,id_tipo_parqueo,activo) VALUES
 (101,1,'R-01',1,TRUE),(102,1,'R-02',1,TRUE),(103,1,'V-01',2,TRUE),
 (104,1,'V-02',2,TRUE),(105,1,'V-03',2,FALSE),
 (201,2,'R-01',1,TRUE),(202,2,'V-01',2,TRUE),(203,2,'V-02',2,TRUE),
 (301,3,'R-01',1,TRUE),(302,3,'R-02',1,TRUE),(303,3,'V-01',2,TRUE),(304,3,'V-02',2,TRUE);

INSERT INTO parqueo_filial(id_parqueo,id_filial) VALUES
 (101,101),(201,201),(301,303),(302,301);

INSERT INTO visitante(id_visitante,id_persona) VALUES
 (101,107),(102,108),(201,206),(301,306);

INSERT INTO visita(id_visita,id_visitante,id_filial,id_empleado_puesto,id_vehiculo,fecha_ingreso,fecha_salida) VALUES
 (101,101,101,
  CASE WHEN TIME(DATE_SUB(@ahora, INTERVAL 35 MINUTE)) >= '06:00:00'
         AND TIME(DATE_SUB(@ahora, INTERVAL 35 MINUTE)) < '14:00:00' THEN 1021
       WHEN TIME(DATE_SUB(@ahora, INTERVAL 35 MINUTE)) >= '14:00:00'
         AND TIME(DATE_SUB(@ahora, INTERVAL 35 MINUTE)) < '22:00:00' THEN 1022 ELSE 1023 END,
  103,DATE_SUB(@ahora, INTERVAL 35 MINUTE),NULL),
 (102,102,103,1022,NULL,TIMESTAMP(DATE_SUB(@hoy, INTERVAL 1 DAY),'15:10:00'),TIMESTAMP(DATE_SUB(@hoy, INTERVAL 1 DAY),'16:25:00')),
 (201,201,201,
  CASE WHEN TIME(DATE_SUB(@ahora, INTERVAL 20 MINUTE)) >= '06:00:00'
         AND TIME(DATE_SUB(@ahora, INTERVAL 20 MINUTE)) < '14:00:00' THEN 2021
       WHEN TIME(DATE_SUB(@ahora, INTERVAL 20 MINUTE)) >= '14:00:00'
         AND TIME(DATE_SUB(@ahora, INTERVAL 20 MINUTE)) < '22:00:00' THEN 2022 ELSE 2023 END,
  NULL,DATE_SUB(@ahora, INTERVAL 20 MINUTE),NULL),
 (301,301,303,3023,302,TIMESTAMP(DATE_SUB(@hoy, INTERVAL 2 DAY),'22:30:00'),TIMESTAMP(DATE_SUB(@hoy, INTERVAL 2 DAY),'23:10:00'));

INSERT INTO visita_parqueo(id_visita,id_parqueo) VALUES
 (101,103),(301,303);

-- Areas comunes, reservas y mantenimiento
INSERT INTO area_comun(id_area_comun,id_condominio,nombre,descripcion,capacidad,hora_apertura,hora_cierre,activo) VALUES
 (101,1,'Salon panoramico','Salon con terraza y cocina de apoyo.',35,'08:00','22:00',TRUE),
 (102,1,'Gimnasio','Equipo de cardio y pesas.',12,'05:00','22:00',TRUE),
 (103,1,'Piscina','Cerrada por revision del sistema de filtrado.',20,'07:00','19:00',FALSE),
 (201,2,'Rancho BBQ','Mesas techadas y parrilla compartida.',25,'09:00','21:00',TRUE),
 (202,2,'Cancha multiuso','Espacio para futbol y baloncesto.',16,'08:00','20:00',TRUE),
 (301,3,'Casa club','Sala de reuniones y patio.',40,'08:00','22:00',TRUE),
 (302,3,'Sala de coworking','Mesas de trabajo y sala de reuniones.',10,'07:00','20:00',TRUE);

INSERT INTO reserva(id_persona,id_area_comun,fecha,hora_inicio,hora_fin,id_estado_reserva) VALUES
 (103,101,@hoy,'15:00','17:00',1),
 (104,102,DATE_ADD(@hoy, INTERVAL 1 DAY),'07:00','08:00',1),
 (105,101,DATE_ADD(@hoy, INTERVAL 2 DAY),'11:00','12:00',2),
 (203,201,@hoy,'11:00','13:00',1),
 (304,301,DATE_ADD(@hoy, INTERVAL 3 DAY),'10:00','12:00',1),
 (304,302,DATE_SUB(@hoy, INTERVAL 2 DAY),'09:00','10:00',1);

INSERT INTO reporte_mantenimiento(id_persona,id_filial,id_area_comun,descripcion,fecha_reporte,id_estado_reporte,id_empleado_puesto,fecha_cierre,solucion) VALUES
 (103,101,NULL,'La llave del lavatorio presenta una fuga.',DATE_SUB(@ahora, INTERVAL 2 DAY),1,NULL,NULL,NULL),
 (104,NULL,103,'El agua de la piscina se ve turbia.',DATE_SUB(@ahora, INTERVAL 3 DAY),2,1061,NULL,NULL),
 (203,NULL,202,'Una luminaria de la cancha no enciende.',DATE_SUB(@ahora, INTERVAL 8 DAY),3,2051,DATE_SUB(@ahora, INTERVAL 2 DAY),'Se sustituyo la luminaria y se verifico el encendido.'),
 (304,303,NULL,'El intercomunicador se corta al recibir llamadas.',DATE_SUB(@ahora, INTERVAL 1 DAY),1,NULL,NULL,NULL);

INSERT INTO nota_guarda(id_empleado_puesto,texto,id_prioridad_nota,fecha_registro,id_empleado_atendio,fecha_atencion) VALUES
 (1022,'Revisar el cierre automatico del porton vehicular.',2,DATE_SUB(@ahora, INTERVAL 2 HOUR),NULL,NULL),
 (2021,'Se devolvio una billetera encontrada en el rancho.',1,DATE_SUB(@ahora, INTERVAL 1 DAY),2012,DATE_SUB(@ahora, INTERVAL 20 HOUR)),
 (3022,'Dejar libre la entrada de la Torre Colibri durante la entrega.',1,DATE_SUB(@ahora, INTERVAL 1 HOUR),NULL,NULL);

-- Cuentas de prueba
INSERT INTO cuenta(id_cuenta,correo,contrasena,cedula) VALUES
 (101,'administracion.condominio01@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','999000001'),
 (102,'seguridad.condominio01@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','999000002'),
 (103,'ana.vargas@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','112340567'),
 (104,'luis.herrera@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','204560789'),
 (105,'sofia.chaves@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','109870654'),
 (201,'administracion.condominio02@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910002001'),
 (202,'seguridad.condominio02@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910002002'),
 (203,'daniela.mora@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910002003'),
 (204,'miguel.rojas@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910002004'),
 (301,'administracion.condominio03@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910003001'),
 (302,'seguridad.condominio03@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910003002'),
 (304,'natalia.leon@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910003004'),
 (401,'administracion.condominio04@mail.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq','910004001');

INSERT INTO usuario(id_usuario,id_persona,id_cuenta,id_condominio,activo) VALUES
 (101,101,101,1,TRUE),(102,102,102,1,TRUE),(103,103,103,1,TRUE),
 (104,104,104,1,TRUE),(105,105,105,1,TRUE),
 (201,201,201,2,TRUE),(202,202,202,2,TRUE),(203,203,203,2,TRUE),(204,204,204,2,TRUE),
 (301,301,301,3,TRUE),(302,302,302,3,TRUE),(303,303,105,3,TRUE),(304,304,304,3,TRUE),(307,307,101,3,TRUE),
 (401,401,401,4,TRUE);

INSERT INTO usuario_rol(id_usuario,id_rol) VALUES
 (101,1),(102,2),(103,3),(104,3),(105,2),(105,3),
 (201,1),(201,3),(202,2),(203,3),(204,3),
 (301,1),(302,2),(303,1),(304,3),(307,3),
 (401,1);

INSERT INTO cuenta(nombre,correo,contrasena,super_admin) VALUES
 ('Roberto Peña','roberto@incondo.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq',TRUE),
 ('Carl De Pass','carl@incondo.com','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq',TRUE);
