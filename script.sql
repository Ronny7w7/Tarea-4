-- Opcional: la app crea esto automaticamente al conectarse.
CREATE DATABASE IF NOT EXISTS tarea4_db;
USE tarea4_db;
CREATE TABLE IF NOT EXISTS usuarios (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
  nombre VARCHAR(60) NOT NULL,
  apellido VARCHAR(60) NOT NULL,
  telefono VARCHAR(20) NOT NULL,
  correo VARCHAR(100) NOT NULL,
  password VARCHAR(64) NOT NULL
);
