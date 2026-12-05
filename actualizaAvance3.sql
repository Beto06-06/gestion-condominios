-- Ejecutar una vez sobre la base del segundo avance.
USE incondo;

ALTER TABLE vehiculo_filial
  ADD COLUMN activo BOOLEAN NOT NULL DEFAULT TRUE CHECK (activo IN (0,1));

-- Cuentas de prueba
INSERT INTO persona(cedula,nombre_completo,telefono,correo) VALUES
 ('999000001','Laura Mendez','80000001','administracion@incondo.example'),
 ('999000002','Daniel Castro','80000002','seguridad@incondo.example');

INSERT INTO empleado(id_persona,activo)
SELECT id_persona,TRUE FROM persona WHERE cedula IN ('999000001','999000002');

INSERT INTO empleado_puesto(id_empleado,id_puesto,id_turno)
SELECT empleado.id_empleado,puesto.id_puesto,turno.id_turno
FROM empleado
INNER JOIN persona ON persona.id_persona=empleado.id_persona
CROSS JOIN puesto
CROSS JOIN turno
WHERE persona.cedula='999000001' AND puesto.nombre='Administracion';

INSERT INTO empleado_puesto(id_empleado,id_puesto,id_turno)
SELECT empleado.id_empleado,puesto.id_puesto,turno.id_turno
FROM empleado
INNER JOIN persona ON persona.id_persona=empleado.id_persona
CROSS JOIN puesto
CROSS JOIN turno
WHERE persona.cedula='999000002' AND puesto.nombre='Seguridad';

INSERT INTO usuario(id_persona,correo,contrasena,activo)
SELECT id_persona,'ana.vargas@example.com','$2a$10$BSoegHp.0daex0Z.vlQ5YOiEjV03yx5HpHLy3SFSnYW8GlV/OqUxu',TRUE FROM persona WHERE cedula='112340567';

INSERT INTO usuario_rol(id_usuario,id_rol)
SELECT usuario.id_usuario,rol.id_rol FROM usuario CROSS JOIN rol
WHERE usuario.correo='ana.vargas@example.com' AND rol.nombre='Residente';

INSERT INTO usuario(id_persona,correo,contrasena,activo)
SELECT id_persona,'luis.herrera@example.com','$2a$10$iNERuq53we2aHLnNnWUq2.F6xc/8bn0osmy2/1zP5BTvBu4Hni7Ra',TRUE FROM persona WHERE cedula='204560789';

INSERT INTO usuario_rol(id_usuario,id_rol)
SELECT usuario.id_usuario,rol.id_rol FROM usuario CROSS JOIN rol
WHERE usuario.correo='luis.herrera@example.com' AND rol.nombre='Residente';

INSERT INTO usuario(id_persona,correo,contrasena,activo)
SELECT id_persona,'administracion@incondo.example','$2a$10$FM37pgjz2DCpUoZEJ.B9K..c6/fU.S0pzXMT/0WxaLx2q/smZNTWq',TRUE FROM persona WHERE cedula='999000001';

INSERT INTO usuario_rol(id_usuario,id_rol)
SELECT usuario.id_usuario,rol.id_rol FROM usuario CROSS JOIN rol
WHERE usuario.correo='administracion@incondo.example' AND rol.nombre='Administrador';

INSERT INTO usuario(id_persona,correo,contrasena,activo)
SELECT id_persona,'seguridad@incondo.example','$2a$10$qvHH1fYK1/UlMQCAH/R/reDnBzkW/Z9zsWVVCGZ0DdJnOwGSkH2ZW',TRUE FROM persona WHERE cedula='999000002';

INSERT INTO usuario_rol(id_usuario,id_rol)
SELECT usuario.id_usuario,rol.id_rol FROM usuario CROSS JOIN rol
WHERE usuario.correo='seguridad@incondo.example' AND rol.nombre='Guarda';
