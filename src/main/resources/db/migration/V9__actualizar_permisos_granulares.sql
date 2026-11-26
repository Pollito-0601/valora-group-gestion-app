INSERT INTO permiso (id_permiso, nombre, descripcion, modulo, estado) VALUES
(UUID(), 'CLIENTES_CREAR', 'Permiso para crear clientes.', 'CLIENTES', 'ACTIVO'),
(UUID(), 'CLIENTES_VER', 'Permiso para listar clientes.', 'CLIENTES', 'ACTIVO'),
(UUID(), 'CLIENTES_VER_DETALLE', 'Permiso para ver el detalle de un cliente.', 'CLIENTES', 'ACTIVO'),
(UUID(), 'CLIENTES_DESACTIVAR', 'Permiso para desactivar clientes.', 'CLIENTES', 'ACTIVO'),
(UUID(), 'CLIENTES_EDITAR', 'Permiso para editar clientes.', 'CLIENTES', 'ACTIVO'),

(UUID(), 'EMPLEADOS_CREAR', 'Permiso para crear empleados.', 'EMPLEADOS', 'ACTIVO'),
(UUID(), 'EMPLEADOS_VER', 'Permiso para listar empleados.', 'EMPLEADOS', 'ACTIVO'),
(UUID(), 'EMPLEADOS_VER_DETALLE', 'Permiso para ver el detalle de un empleado.', 'EMPLEADOS', 'ACTIVO'),
(UUID(), 'EMPLEADOS_DESACTIVAR', 'Permiso para desactivar empleados.', 'EMPLEADOS', 'ACTIVO'),
(UUID(), 'EMPLEADOS_EDITAR', 'Permiso para editar empleados.', 'EMPLEADOS', 'ACTIVO'),

(UUID(), 'PROYECTOS_VER_DETALLE', 'Permiso para ver el detalle de un proyecto.', 'PROYECTOS', 'ACTIVO'),
(UUID(), 'PROYECTOS_ACTUALIZAR_AVANCE', 'Permiso para actualizar el avance de un proyecto.', 'PROYECTOS', 'ACTIVO'),
(UUID(), 'PROYECTOS_VER_HISTORIAL', 'Permiso para ver el historial de un proyecto.', 'PROYECTOS', 'ACTIVO'),
(UUID(), 'PROYECTOS_VER_MIS_PROYECTOS', 'Permiso para que un cliente liste sus proyectos.', 'PROYECTOS', 'ACTIVO'),
(UUID(), 'PROYECTOS_VER_MI_PROYECTO_DETALLE', 'Permiso para que un cliente vea el detalle de su proyecto.', 'PROYECTOS', 'ACTIVO'),

(UUID(), 'USUARIOS_CREAR', 'Permiso para crear usuarios.', 'USUARIOS', 'ACTIVO'),
(UUID(), 'USUARIOS_VER', 'Permiso para listar usuarios.', 'USUARIOS', 'ACTIVO'),
(UUID(), 'USUARIOS_VER_DETALLE', 'Permiso para ver el detalle de un usuario.', 'USUARIOS', 'ACTIVO'),
(UUID(), 'USUARIOS_DESACTIVAR', 'Permiso para desactivar usuarios.', 'USUARIOS', 'ACTIVO'),
(UUID(), 'USUARIOS_EDITAR', 'Permiso para editar usuarios.', 'USUARIOS', 'ACTIVO'),
(UUID(), 'USUARIOS_ASIGNAR_ROLES', 'Permiso para asignar roles a usuarios.', 'USUARIOS', 'ACTIVO'),

(UUID(), 'ROLES_CREAR', 'Permiso para crear roles.', 'ROLES', 'ACTIVO'),
(UUID(), 'ROLES_VER', 'Permiso para listar roles.', 'ROLES', 'ACTIVO'),
(UUID(), 'ROLES_VER_DETALLE', 'Permiso para ver el detalle de un rol.', 'ROLES', 'ACTIVO'),
(UUID(), 'ROLES_DESACTIVAR', 'Permiso para desactivar roles.', 'ROLES', 'ACTIVO'),
(UUID(), 'ROLES_ASIGNAR_PERMISOS', 'Permiso para asignar permisos a roles.', 'ROLES', 'ACTIVO'),
(UUID(), 'ROLES_EDITAR', 'Permiso para editar roles.', 'ROLES', 'ACTIVO'),

(UUID(), 'PERMISOS_VER', 'Permiso para listar permisos.', 'PERMISOS', 'ACTIVO'),
(UUID(), 'PERMISOS_VER_DETALLE', 'Permiso para ver el detalle de un permiso.', 'PERMISOS', 'ACTIVO');

START TRANSACTION;

DELETE rp
FROM rol_permiso AS rp
JOIN permiso AS p ON p.id_permiso = rp.id_permiso
WHERE p.nombre IN (
    'USUARIOS_ADMIN',
    'ROLES_ADMIN',
    'CLIENTES_ADMIN',
    'EMPLEADOS_ADMIN'
);

DELETE FROM permiso
WHERE nombre IN (
    'USUARIOS_ADMIN',
    'ROLES_ADMIN',
    'CLIENTES_ADMIN',
    'EMPLEADOS_ADMIN'
);

COMMIT;

INSERT IGNORE INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
JOIN permiso p ON p.estado = 'ACTIVO'
  AND p.nombre NOT IN ('PROYECTOS_VER_MIS_PROYECTOS', 'PROYECTOS_VER_MI_PROYECTO_DETALLE')
WHERE r.nombre = 'JEFE';

INSERT IGNORE INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
JOIN permiso p ON p.nombre IN (
    'PROYECTOS_CREAR',
    'PROYECTOS_VER',
    'PROYECTOS_VER_DETALLE',
    'PROYECTOS_ACTUALIZAR_AVANCE',
    'PROYECTOS_VER_HISTORIAL',
    'PROYECTOS_EDITAR',
    'CLIENTES_VER',
    'CLIENTES_VER_DETALLE',
    'CLIENTES_EDITAR',
    'EMPLEADOS_VER'
)
WHERE r.nombre = 'EMPLEADO';

DELETE rp
FROM rol_permiso rp
JOIN rol r ON r.id_rol = rp.id_rol
JOIN permiso p ON p.id_permiso = rp.id_permiso
WHERE r.nombre = 'CLIENTE' AND p.nombre = 'PROYECTOS_VER';

INSERT IGNORE INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
JOIN permiso p ON p.nombre IN (
    'PROYECTOS_VER_MIS_PROYECTOS',
    'PROYECTOS_VER_MI_PROYECTO_DETALLE'
)
WHERE r.nombre = 'CLIENTE';
