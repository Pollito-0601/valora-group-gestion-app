CREATE TABLE proyecto (
    id_proyecto CHAR(36) NOT NULL,
    id_cliente CHAR(36) NOT NULL,
    id_empleado_responsable CHAR(36) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT NULL,
    estado VARCHAR(20) NOT NULL,
    porcentaje_progreso SMALLINT NOT NULL DEFAULT 0,
    fecha_inicio DATE NOT NULL,
    fecha_fin_estimada DATE NULL,
    fecha_fin_real DATE NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_proyecto PRIMARY KEY (id_proyecto),
    CONSTRAINT fk_proyecto_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente),
    CONSTRAINT fk_proyecto_empleado FOREIGN KEY (id_empleado_responsable) REFERENCES empleado(id_empleado),
    CONSTRAINT ck_proyecto_progreso CHECK (porcentaje_progreso BETWEEN 0 AND 100)
);