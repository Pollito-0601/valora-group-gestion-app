CREATE TABLE historial_proyecto (
    id_historial CHAR(36) NOT NULL,
    id_proyecto CHAR(36) NOT NULL,
    id_usuario CHAR(36) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    porcentaje_progreso SMALLINT NOT NULL,
    comentario TEXT NULL,
    fecha_cambio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_historial_proyecto PRIMARY KEY (id_historial),
    CONSTRAINT fk_historial_proyecto FOREIGN KEY (id_proyecto) REFERENCES proyecto(id_proyecto),
    CONSTRAINT fk_historial_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    CONSTRAINT ck_historial_progreso CHECK (porcentaje_progreso BETWEEN 0 AND 100)
);