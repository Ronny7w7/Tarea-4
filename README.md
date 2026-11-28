# Tarea 4 - Login de usuarios (Java + Swing)

Aplicacion de escritorio con login, registro, listado, actualizacion y eliminacion de usuarios.

## Como ejecutar
1. Importar el proyecto en Eclipse (carpeta src con Main.java).
2. Ejecutar Main.java (Run As > Java Application).
3. Los usuarios se guardan en un archivo (usuarios.dat), no requiere configurar nada.

## Almacenamiento (patron Fabrica)
DAOFactory decide la implementacion de UsuarioDAO:
- UsuarioDAOArchivo (por defecto): guarda los usuarios en un archivo.
- UsuarioDAOMySQL: guarda en MySQL (cambiar TIPO = MYSQL en DAOFactory y configurar ConexionDB; requiere el conector MySQL Connector/J). Ver script.sql.

## Programacion Orientada a Objetos
- Abstraccion: Persona, VentanaBase, UsuarioDAO
- Encapsulamiento: atributos privados + getters/setters
- Herencia: Usuario extends Persona; las ventanas extienden VentanaBase
- Polimorfismo: getTipo(), construirInterfaz(), UsuarioDAO -> UsuarioDAOArchivo / UsuarioDAOMySQL
- Patrones: Singleton (ConexionDB), Fabrica (DAOFactory)
