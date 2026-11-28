# Tarea 4 - Login de usuarios (Java + Swing + MySQL)

## Abrir en Eclipse
1. Descomprime el zip.
2. File > Import > General > Existing Projects into Workspace > selecciona la carpeta Tarea4 > Finish.
3. Descarga Connector/J (Platform Independent, ZIP), copia el .jar a la carpeta lib/ y renombralo a mysql-connector-j.jar
4. Click derecho al proyecto > Refresh (F5).
5. Edita usuario/clave en src/db/ConexionDB.java
6. Click derecho en src/Main.java > Run As > Java Application

## POO
- Abstraccion: Persona, VentanaBase, UsuarioDAO
- Encapsulamiento: atributos privados + getters/setters
- Herencia: Usuario extends Persona; ventanas extienden VentanaBase
- Polimorfismo: getTipo(), construirInterfaz(), UsuarioDAO -> UsuarioDAOMySQL
- Patrones: Singleton (ConexionDB), Fabrica (DAOFactory)
