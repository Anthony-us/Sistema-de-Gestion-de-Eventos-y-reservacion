package com.mycompany.gestiondeeventos;

import Modelos.EstadoReservacion;
import Modelos.Reservacion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class ReservacionDAO {
    //Se usa para agregar una reservacion
    public String agregar(Reservacion r){
        ConexionSQL conexionSQL = new ConexionSQL();

        String sql = "INSERT INTO reservaciones(id_evento, id_usuario, cantidad_entradas, fecha_reserva, total, estado)"
                + "VALUES (?, ?, ?, ?, ?, ?);";

        try {
            PreparedStatement ps = conexionSQL.conectarSQL()
                    .prepareStatement(sql);

            ps.setInt(1, r.getEvento().getIdEvento());
            ps.setInt(2, r.getCliente().getId());
            ps.setInt(3, r.getCantidadEntradas());
            ps.setString(4, r.getFechaReserva());
            ps.setDouble(5, r.getTotal());
            ps.setString(6, r.getEstado().toString());
            
                

            ps.executeUpdate();
            return "Reservacion agregada con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Agregar Reservacion: " + ex.getMessage());
            return "No se pudo agregar la reservacion.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            conexionSQL.desconectarSQL();
        }
    
    }
    
    //Se usa para mostrar los datos en las tablas y cada uno solo consulta sus reservaciones
    public static DefaultTableModel consultar(int idUsuario){
        ConexionSQL conexionSQL = new ConexionSQL();

        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("Evento");
        modelo.addColumn("Cliente");
        modelo.addColumn("Entradas");
        modelo.addColumn("Fecha Reservada");
        modelo.addColumn("Total");
        modelo.addColumn("Estado");
        String fila[] = new String[7];
        //Comando para la base de dato en la que
        String sql = """
                    SELECT r.id_reservacion,
                           e.titulo AS evento_titulo,
                           u.usuario AS cliente,
                           r.cantidad_entradas,
                           r.fecha_reserva,
                           r.total,
                           r.estado
                    FROM reservaciones r
                    INNER JOIN eventos e ON r.id_evento = e.id_evento
                    INNER JOIN usuarios u ON r.id_usuario = u.id
                    WHERE r.id_usuario = ?
                    ORDER BY r.id_reservacion DESC;
                    """;

        try {
            PreparedStatement ps = conexionSQL.conectarSQL().prepareStatement(sql);
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                fila[0] = rs.getString("id_reservacion");
                fila[1] = rs.getString("evento_titulo");
                fila[2] = rs.getString("cliente");
                fila[3] = rs.getString("cantidad_entradas");
                fila[4] = rs.getString("fecha_reserva");
                fila[5] = rs.getString("total");
                fila[6] = rs.getString("estado");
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
    
    //Cancelar reservacion
    
    public String cancelar(int id){
        ConexionSQL conexionSQL = new ConexionSQL();
        //Se actualiza reservacion solo cuando el id de la reservacion sea igual a algo
        String sql = "UPDATE reservaciones set estado = ? WHERE id_reservacion = ?;";
        try {
            PreparedStatement ps = conexionSQL.conectarSQL()
                    .prepareStatement(sql);
            
            ps.setString(1, EstadoReservacion.Cancelada.toString());
            ps.setInt(2, id);
           
            ps.executeUpdate();
            return "Reservacion cancelada con exito.";
        } catch (SQLException ex) {
            System.out.println("Exception Cancelar: " + ex.getMessage());
            return "No se pudo cancelar el evento.";
        } catch (Exception ex) {
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            conexionSQL.desconectarSQL();
        }
    }   
}
