package com.mycompany.gestiondeeventos;

import Modelos.Eventos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class EventosDAO {
    //Consultar
    public static DefaultTableModel consultar(){
        ConexionSQL conexionSQL = new ConexionSQL();

        DefaultTableModel modelo = new DefaultTableModel();
        
        modelo.addColumn("ID");
        modelo.addColumn("TITULO");
        modelo.addColumn("FECHA");
        modelo.addColumn("LUGAR");
        modelo.addColumn("DIRECCION");
        modelo.addColumn("PRECIO");
        modelo.addColumn("CUPO DISPONIBLE");
        modelo.addColumn("ESTADO");
        modelo.addColumn("ORGANIZADOR");
        String fila[] = new String[9];
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            Connection conn = conexionSQL.conectarSQL();
            if (conn == null) {
                System.out.println("No se pudo establecer conexion con la base de datos.");
                return modelo;
            }

            ps = conn.prepareStatement("SELECT * FROM eventos;");
            rs = ps.executeQuery();
            
            while (rs.next()) {
                fila[0] = rs.getString("id_evento");
                fila[1] = rs.getString("titulo");
                fila[2] = rs.getString("fecha");
                fila[3] = rs.getString("lugar");
                fila[4] = rs.getString("direccion");
                fila[5] = rs.getString("precio");
                fila[6] = rs.getString("cupo_disponible");
                fila[7] = rs.getString("estado");
                fila[8] = rs.getString("organizador");
                modelo.addRow(fila);
            }

        } catch (SQLException ex) {
            System.out.println("Exception Consultar: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("No se pudo establacer conexion con la base de datos." + ex.getMessage());
                    
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            conexionSQL.desconectarSQL();
        }

        return modelo;
    }
    
    //Agregar evento a la base de datos
    public String agregar(Eventos evento) {
        ConexionSQL conexionSQL = new ConexionSQL();

        String sql = "INSERT INTO eventos(titulo, fecha,lugar, direccion, precio, cupo_disponible, estado, organizador)"
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?);";
        
        PreparedStatement ps = null;
        
        try {
            Connection conn = conexionSQL.conectarSQL();
            if (conn == null) {
                return "No se pudo establacer conexion con la base de datos.";
            }

            ps = conn.prepareStatement(sql);

            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getFecha());
            ps.setString(3, evento.getLugar());
            ps.setString(4, evento.getDireccion());
            ps.setDouble(5, evento.getPrecio());
            ps.setInt(6, evento.getCupoDisponible());
            ps.setString(7, evento.getEstado().toString());
            ps.setString(8, evento.getOrganizador());

            ps.executeUpdate();
            return "Evento agregado con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Agregar: " + ex.getMessage());
            return "No se pudo agregar el evento.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            conexionSQL.desconectarSQL();
        }
    }
    
    
    // Modificar:
    public String editar(Eventos evento) {
        ConexionSQL conexionSQL = new ConexionSQL();

        String sql = """
                     UPDATE eventos SET
                     titulo = ?,
                     fecha = ?,
                     lugar = ?,
                     direccion = ?,
                     precio = ?,
                     cupo_disponible = ?,
                     estado = ?,
                     organizador = ?
                     WHERE id_evento = ?;""";
        
        
        PreparedStatement ps = null;
        
        try {
            Connection conn = conexionSQL.conectarSQL();
            if (conn == null) {
                return "No se pudo establacer conexion con la base de datos.";
            }

            ps = conn.prepareStatement(sql);

            ps.setString(1, evento.getTitulo());
            ps.setString(2, evento.getFecha());
            ps.setString(3, evento.getLugar());
            ps.setString(4, evento.getDireccion());
            ps.setDouble(5, evento.getPrecio());
            ps.setInt(6, evento.getCupoDisponible());
            ps.setString(7, evento.getEstado().toString());
            ps.setString(8, evento.getOrganizador());
            ps.setInt(9, evento.getIdEvento());
            ps.executeUpdate();
            return "Evento modificado con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Editar: " + ex.getMessage());
            return "No se pudo modificar el evento.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            conexionSQL.desconectarSQL();
        }
    }

    // Eliminar:
    public String eliminar(int idEvento) {
        ConexionSQL conexionSQL = new ConexionSQL();

        String sql = "DELETE FROM eventos WHERE id_evento = ?;";
        
        PreparedStatement ps = null;
        try {
            Connection conn = conexionSQL.conectarSQL();
            if (conn == null) {
                return "No se pudo establacer conexion con la base de datos.";
            }
            
            ps = conn.prepareStatement(sql);

            ps.setInt(1, idEvento);

            ps.executeUpdate();
            return "Evento eliminado con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Eliminar: " + ex.getMessage());
            return "No se pudo eliminar el evento.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            conexionSQL.desconectarSQL();
        }
    }
}
