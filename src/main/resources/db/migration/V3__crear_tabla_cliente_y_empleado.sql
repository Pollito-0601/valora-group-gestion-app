CREATE TABLE cliente (
    id_cliente CHAR(36) NOT NULL,
    id_usuario CHAR(36) NULL,
    nombre_razon_social VARCHAR(200) NOT NULL,
    telefono VARCHAR(20) NULL,
    direccion VARCHAR(255) NULL,

    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uk_cliente_usuario UNIQUE (id_usuario),
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE empleado (
    id_empleado CHAR(36) NOT NULL,
    id_usuario CHAR(36) NOT NULL,
    puesto VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NULL,
    fecha_contratacion DATE NOT NULL,

    CONSTRAINT pk_empleado PRIMARY KEY (id_empleado),
    CONSTRAINT uk_empleado_usuario UNIQUE (id_usuario),
    CONSTRAINT fk_empleado_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

