package com.mycompany.gestiondeeventos;

import Modelos.Tipo;
import Modelos.Usuario;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class UsuarioDAO {
    public static Usuario iniciarSesion(String usuario, String contrasena) {
        ConexionSQL conexionSQL = new ConexionSQL();
        String sql = "SELECT id, nombre, apellidos, telefono, correo, usuario,contrasena, rol FROM usuarios WHERE usuario = ?";

        try {
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);
            ps.setString(1, usuario);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                //Agarra la contrasena guardada en la base de datos y lo iguala con el ingresado
                String contrasenaBD = rs.getString("contrasena");

                if (contrasenaBD.equals(contrasena)) {
                    Usuario u = new Usuario(rs.getInt("id"), 
                                rs.getString("nombre"), 
                                rs.getString("apellidos"), 
                                rs.getInt("telefono"),
                                rs.getString("correo"), 
                                rs.getString("usuario"),
                                rs.getString("contrasena"), 
                                Tipo.valueOf(rs.getString("rol")));
                    return u;
                }
            }
            return null;

        } catch (SQLException ex) {
            System.out.println("Exception Iniciar Sesion: " + ex.getMessage());
            return null;
        } catch (Exception ex) {
            System.out.println("Error general: " + ex.getMessage());
            return null;
        } finally {
            conexionSQL.desconectarSQL();
        }
    }
    //Valida si existe el correo en la base de datos de usuarios
    public static boolean existeCorreo(String correo){
        ConexionSQL conexionSQL = new ConexionSQL();
        String sql = "SELECT 1 FROM usuarios WHERE correo = ? LIMIT 1";
        
        try{
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);
            ps.setString(1, correo);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }catch(Exception ex){
            System.out.println("Exception existeCorreo: " + ex.getMessage());
            return false;
        }finally {
            conexionSQL.desconectarSQL();
        }
    }
    //Validar si existe el usuario en la base de datos de usuarios
    public static boolean existeUsuario(String usuario){
        ConexionSQL conexionSQL = new ConexionSQL();
        String sql = "SELECT 1 FROM usuarios WHERE usuario = ? LIMIT 1";
        
        try{
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);
            ps.setString(1, usuario);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }catch(Exception ex){
            System.out.println("Exception existeUsuario: " + ex.getMessage());
            return false;
        }finally {
            conexionSQL.desconectarSQL();
        }
    }
    
    // Consultar:
    public static DefaultTableModel consultar() {
        ConexionSQL conexionSQL = new ConexionSQL();

        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("NOMBRE");
        modelo.addColumn("APELLIDO");
        modelo.addColumn("TELEFONO");
        modelo.addColumn("CORREO");
        modelo.addColumn("USUARIO");
        modelo.addColumn("CONTRASENA");
        modelo.addColumn("ROL");
        String fila[] = new String[8];

        try {
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(
                    "SELECT * FROM usuarios;");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                fila[0] = rs.getString("id");
                fila[1] = rs.getString("nombre");
                fila[2] = rs.getString("apellidos");
                fila[3] = rs.getString("telefono");
                fila[4] = rs.getString("correo");
                fila[5] = rs.getString("usuario");
                fila[6] = rs.getString("contrasena");
                fila[7] = rs.getString("rol");
                modelo.addRow(fila);
            }

        } catch (SQLException ex) {
            System.out.println("Exception Consultar: " + ex.getMessage());
        } catch (Exception e) {
            System.out.println("No se pudo establacer conexion con la base de datos: " + e.getMessage());        
        } finally {
            conexionSQL.desconectarSQL();
        }

        return modelo;
    }

    // Registro de Usuario y agregarlo a la base de datos:
    public String agregar(Usuario u) {
        ConexionSQL conexionSQL = new ConexionSQL();

        String sql = "INSERT INTO usuarios(nombre, apellidos, telefono, correo, usuario, contrasena, rol)"
                + "VALUES (?, ?, ?, ?, ?, ?, ?);";

        try {
            PreparedStatement ps = conexionSQL.conectarSQL()
                    .prepareStatement(sql);

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellidos());
            ps.setInt(3, u.getTelefono());
            ps.setString(4, u.getCorreo());
            ps.setString(5, u.getUsuario());
            ps.setString(6, u.getContrasena());
            ps.setString(7, u.getRol().toString());

            ps.executeUpdate();
            return "Registro de usuario agregado con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Agregar: " + ex.getMessage());
            return "No se pudo agregar el registro.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            conexionSQL.desconectarSQL();
        }
    }

    // Modificar:
    public String editar(Usuario u) {
        ConexionSQL conexionSQL = new ConexionSQL();

        String sql = """
                     UPDATE usuarios SET
                     nombre = ?,
                     apellidos = ?,
                     telefono = ?,
                     correo = ?,
                     usuario = ?,
                     contrasena = ?,
                     rol = ?
                     WHERE id = ?;""";

        try {
            PreparedStatement ps = conexionSQL.conectarSQL()
                    .prepareStatement(sql);

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellidos());
            ps.setInt(3, u.getTelefono());
            ps.setString(4, u.getCorreo());
            ps.setString(5, u.getUsuario());
            ps.setString(6, u.getContrasena());
            ps.setString(7, u.getRol().toString());
            ps.setInt(8, u.getId());
            ps.executeUpdate();
            return "Usuario modificado con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Editar: " + ex.getMessage());
            return "No se pudo modificar el usuario.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            conexionSQL.desconectarSQL();
        }
    }

    // Eliminar:
    public String eliminar(int id) {
        ConexionSQL conexionSQL = new ConexionSQL();

        String sql = "DELETE FROM usuarios WHERE id = ?;";

        try {
            PreparedStatement ps = conexionSQL.conectarSQL()
                    .prepareStatement(sql);

            ps.setInt(1, id);

            ps.executeUpdate();
            return "Usuario eliminado con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Eliminar: " + ex.getMessage());
            return "No se pudo eliminar el usuario.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            conexionSQL.desconectarSQL();
        }
    }

}
