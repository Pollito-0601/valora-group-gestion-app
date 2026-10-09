INSERT INTO rol (id_rol, nombre, descripcion, estado) VALUES 
(UUID(), 'JEFE', 'Rol con mayor nivel de acceso y permisos administrativos', 'ACTIVO'),
(UUID(), 'EMPLEADO', 'Rol para empleados de la empresa.', 'ACTIVO'),
(UUID(), 'CLIENTE', 'Rol para los clientes.', 'ACTIVO');

INSERT INTO permiso (id_permiso, nombre, descripcion, modulo, estado) VALUES 
(UUID(), 'USUARIOS_ADMIN', 'Permiso para administrar usuarios.', 'USUARIOS', 'ACTIVO'),
(UUID(), 'ROLES_ADMIN', 'Permiso para administrar roles.', 'ROLES', 'ACTIVO'),
(UUID(), 'PROYECTOS_CREAR', 'Permiso para crear proyectos.', 'PROYECTOS', 'ACTIVO'),
(UUID(), 'PROYECTOS_EDITAR', 'Permiso para editar proyectos.', 'PROYECTOS', 'ACTIVO'),
(UUID(), 'PROYECTOS_VER', 'Permiso para ver proyectos.', 'PROYECTOS', 'ACTIVO'),
(UUID(), 'CLIENTES_ADMIN', 'Permiso para administrar clientes.', 'CLIENTES', 'ACTIVO'),
(UUID(), 'EMPLEADOS_ADMIN', 'Permiso para administrar empleados.', 'EMPLEADOS', 'ACTIVO');

INSERT INTO rol_permiso (id_rol, id_permiso) VALUES
((SELECT id_rol FROM rol WHERE nombre = 'JEFE'), (SELECT id_permiso FROM permiso WHERE nombre = 'USUARIOS_ADMIN')),
((SELECT id_rol FROM rol WHERE nombre = 'JEFE'), (SELECT id_permiso FROM permiso WHERE nombre = 'ROLES_ADMIN')),
((SELECT id_rol FROM rol WHERE nombre = 'JEFE'), (SELECT id_permiso FROM permiso WHERE nombre = 'PROYECTOS_CREAR')),
((SELECT id_rol FROM rol WHERE nombre = 'JEFE'), (SELECT id_permiso FROM permiso WHERE nombre = 'PROYECTOS_EDITAR')),
((SELECT id_rol FROM rol WHERE nombre = 'JEFE'), (SELECT id_permiso FROM permiso WHERE nombre = 'PROYECTOS_VER')),
((SELECT id_rol FROM rol WHERE nombre = 'JEFE'), (SELECT id_permiso FROM permiso WHERE nombre = 'CLIENTES_ADMIN')),
((SELECT id_rol FROM rol WHERE nombre = 'JEFE'), (SELECT id_permiso FROM permiso WHERE nombre = 'EMPLEADOS_ADMIN'));

INSERT INTO rol_permiso (id_rol, id_permiso) VALUES
((SELECT id_rol FROM rol WHERE nombre = 'EMPLEADO'), (SELECT id_permiso FROM permiso WHERE nombre = 'PROYECTOS_CREAR')),
((SELECT id_rol FROM rol WHERE nombre = 'EMPLEADO'), (SELECT id_permiso FROM permiso WHERE nombre = 'PROYECTOS_EDITAR')),
((SELECT id_rol FROM rol WHERE nombre = 'EMPLEADO'), (SELECT id_permiso FROM permiso WHERE nombre = 'PROYECTOS_VER'));

INSERT INTO rol_permiso (id_rol, id_permiso) VALUES
((SELECT id_rol FROM rol WHERE nombre = 'CLIENTE'), (SELECT id_permiso FROM permiso WHERE nombre = 'PROYECTOS_VER'));