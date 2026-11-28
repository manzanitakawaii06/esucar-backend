CREATE DATABASE IF NOT EXISTS esucar_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE esucar_db;

CREATE TABLE usuarios (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
  nombre_completo VARCHAR(100) NOT NULL,
  contrasena_hash VARCHAR(100) NOT NULL,
  rol ENUM('DOCENTE','ESTUDIANTE') NOT NULL,
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE asignaturas (
  codigo VARCHAR(20) PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  docente_id INT NULL,
  FOREIGN KEY (docente_id) REFERENCES usuarios(id)
);

CREATE TABLE unidades (
  id VARCHAR(20) PRIMARY KEY,
  codigo_asignatura VARCHAR(20) NOT NULL,
  titulo VARCHAR(150) NOT NULL,
  descripcion VARCHAR(255),
  FOREIGN KEY (codigo_asignatura) REFERENCES asignaturas(codigo)
);

CREATE TABLE materiales (
  id INT AUTO_INCREMENT PRIMARY KEY,
  titulo VARCHAR(150) NOT NULL,
  tipo ENUM('GUIA','LECTURA','PRESENTACION','VIDEO') NOT NULL,
  id_unidad VARCHAR(20) NOT NULL,
  resumen VARCHAR(255),
  archivo_nombre VARCHAR(255),
  creado_por INT NOT NULL,
  fecha_publicacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_unidad) REFERENCES unidades(id),
  FOREIGN KEY (creado_por) REFERENCES usuarios(id)
);

CREATE TABLE mensajes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  emisor_id INT NOT NULL,
  receptor_id INT NOT NULL,
  id_unidad VARCHAR(20) NOT NULL,
  id_material INT NULL,
  asunto VARCHAR(150) NOT NULL,
  contenido TEXT NOT NULL,
  fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  respondido BOOLEAN DEFAULT FALSE,
  respuesta TEXT NULL,
  fecha_respuesta TIMESTAMP NULL,
  FOREIGN KEY (emisor_id) REFERENCES usuarios(id),
  FOREIGN KEY (receptor_id) REFERENCES usuarios(id),
  FOREIGN KEY (id_unidad) REFERENCES unidades(id),
  FOREIGN KEY (id_material) REFERENCES materiales(id)
);

CREATE TABLE progreso (
  usuario_id INT NOT NULL,
  material_id INT NOT NULL,
  estudiado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (usuario_id, material_id),
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  FOREIGN KEY (material_id) REFERENCES materiales(id)
);

-- Datos de ejemplo (el docente se asigna despues de registrar a un usuario DOCENTE)
INSERT INTO asignaturas (codigo, nombre) VALUES
('ADM101', 'Administracion y Gestion en Seguridad Publica'),
('ETI102', 'Etica y Responsabilidad Funcionaria');

INSERT INTO unidades (id, codigo_asignatura, titulo, descripcion) VALUES
('ADM-U1', 'ADM101', 'Fundamentos de gestion publica', 'Conceptos y funciones basicas de la administracion publica.'),
('ADM-U2', 'ADM101', 'Planificacion institucional', 'Objetivos, planificacion y uso responsable de los recursos.'),
('ADM-U3', 'ADM101', 'Procedimientos y mejora continua', 'Revision de procesos y oportunidades de mejora.'),
('ETI-U1', 'ETI102', 'Principios eticos del servicio publico', 'Principios que orientan el actuar profesional.'),
('ETI-U2', 'ETI102', 'Probidad, transparencia y responsabilidad', 'Aplicacion de principios a situaciones concretas.');