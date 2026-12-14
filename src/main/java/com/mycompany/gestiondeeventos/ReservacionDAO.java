package com.mycompany.gestiondeeventos;

import Modelos.EstadoReservacion;
import Modelos.Reservacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class ReservacionDAO {
    //Se usa para agregar una reservacion y descontar el cupo del evento
    public String agregar(Reservacion r){
        ConexionSQL conexionSQL = new ConexionSQL();

        String sqlReservacion = "INSERT INTO reservaciones(id_evento, id_usuario, cantidad_entradas, fecha_reserva, total, estado)"
                + "VALUES (?, ?, ?, ?, ?, ?);";
        String sqlEvento = "SELECT cupo_disponible, estado FROM eventos WHERE id_evento = ? FOR UPDATE;";
        String sqlActualizarEvento = "UPDATE eventos SET cupo_disponible = ?, estado = ? WHERE id_evento = ?;";

        PreparedStatement psReservacion = null;
        PreparedStatement psEvento = null;
        PreparedStatement psActualizarEvento = null;
        ResultSet rsEvento = null;
        Connection conn = null;

        try {
            conn = conexionSQL.conectarSQL();
            if (conn == null) {
                return "No se pudo establacer conexion con la base de datos.";
            }
            conn.setAutoCommit(false);

            //Se consulta y bloquea el evento para validar el cupo
            psEvento = conn.prepareStatement(sqlEvento);
            psEvento.setInt(1, r.getEvento().getIdEvento());
            rsEvento = psEvento.executeQuery();

            if (!rsEvento.next()) {
                conn.rollback();
                return "El evento seleccionado no existe.";
            }

            int cupoDisponible = rsEvento.getInt("cupo_disponible");
            String estadoEvento = rsEvento.getString("estado");

            if (!"Programado".equalsIgnoreCase(estadoEvento)) {
                conn.rollback();
                return "El evento no esta disponible para reservar.";
            }

            if (cupoDisponible < r.getCantidadEntradas()) {
                conn.rollback();
                return "No hay cupo suficiente para la cantidad de entradas solicitada.";
            }

            psReservacion = conn.prepareStatement(sqlReservacion);
            psReservacion.setInt(1, r.getEvento().getIdEvento());
            psReservacion.setInt(2, r.getCliente().getId());
            psReservacion.setInt(3, r.getCantidadEntradas());
            psReservacion.setString(4, r.getFechaReserva());
            psReservacion.setDouble(5, r.getTotal());
            psReservacion.setString(6, r.getEstado().toString());
            psReservacion.executeUpdate();

            //Se descuenta el cupo y, si queda en cero, el evento pasa a Agotado
            int nuevoCupo = cupoDisponible - r.getCantidadEntradas();
            String nuevoEstado = (nuevoCupo == 0) ? "Agotado" : estadoEvento;

            psActualizarEvento = conn.prepareStatement(sqlActualizarEvento);
            psActualizarEvento.setInt(1, nuevoCupo);
            psActualizarEvento.setString(2, nuevoEstado);
            psActualizarEvento.setInt(3, r.getEvento().getIdEvento());
            psActualizarEvento.executeUpdate();

            conn.commit();
            return "Reservacion agregada con exito.";
        } catch (SQLException ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.out.println("Exception Agregar Reservacion: " + ex.getMessage());
            return "No se pudo agregar la reservacion.";
        } catch (Exception ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            try { if (rsEvento != null) rsEvento.close(); } catch (SQLException ignored) {}
            try { if (psEvento != null) psEvento.close(); } catch (SQLException ignored) {}
            try { if (psReservacion != null) psReservacion.close(); } catch (SQLException ignored) {}
            try { if (psActualizarEvento != null) psActualizarEvento.close(); } catch (SQLException ignored) {}
            conexionSQL.desconectarSQL();
        }
    
    }
    
    //Se usa para mostrar los datos en las tablas:
    //si el id es mayor que cero se muestran solo las reservaciones de ese usuario;
    //si es cero se muestran todas (caso del Administrador, que solo inspecciona)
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
        String filtroUsuario = (idUsuario > 0) ? "WHERE r.id_usuario = ?\n" : "";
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
                    """ + filtroUsuario + """
                    ORDER BY r.id_reservacion DESC;
                    """;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            Connection conn = conexionSQL.conectarSQL();
            if (conn == null) {
                System.out.println("No se pudo establacer conexion con la base de datos.");
                return modelo;
            }

            ps = conn.prepareStatement(sql);
            if (idUsuario > 0) {
                ps.setInt(1, idUsuario);
            }
            rs = ps.executeQuery();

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
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
            try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
            conexionSQL.desconectarSQL();
        }

        return modelo;
    }
    
    //Cancelar reservacion y devolver el cupo al evento
    public String cancelar(int id){
        ConexionSQL conexionSQL = new ConexionSQL();
        //Se cancela la reservacion solo si el id coincide y se devuelve su cupo
        String sqlReservacion = "SELECT estado, id_evento, cantidad_entradas FROM reservaciones WHERE id_reservacion = ? FOR UPDATE;";
        String sqlActualizarReservacion = "UPDATE reservaciones SET estado = ? WHERE id_reservacion = ?;";
        String sqlEvento = "SELECT cupo_disponible, estado FROM eventos WHERE id_evento = ? FOR UPDATE;";
        String sqlActualizarEvento = "UPDATE eventos SET cupo_disponible = ?, estado = ? WHERE id_evento = ?;";

        PreparedStatement psReservacion = null;
        PreparedStatement psActualizarReservacion = null;
        PreparedStatement psEvento = null;
        PreparedStatement psActualizarEvento = null;
        ResultSet rsReservacion = null;
        ResultSet rsEvento = null;
        Connection conn = null;

        try {
            conn = conexionSQL.conectarSQL();
            if (conn == null) {
                return "No se pudo establacer conexion con la base de datos.";
            }
            conn.setAutoCommit(false);

            psReservacion = conn.prepareStatement(sqlReservacion);
            psReservacion.setInt(1, id);
            rsReservacion = psReservacion.executeQuery();

            if (!rsReservacion.next()) {
                conn.rollback();
                return "No se encontro la reservacion.";
            }

            String estadoReservacion = rsReservacion.getString("estado");
            int idEvento = rsReservacion.getInt("id_evento");
            int cantidadEntradas = rsReservacion.getInt("cantidad_entradas");

            if ("Cancelada".equalsIgnoreCase(estadoReservacion)) {
                conn.rollback();
                return "La reservacion ya estaba cancelada.";
            }

            psActualizarReservacion = conn.prepareStatement(sqlActualizarReservacion);
            psActualizarReservacion.setString(1, EstadoReservacion.Cancelada.toString());
            psActualizarReservacion.setInt(2, id);
            psActualizarReservacion.executeUpdate();

            //Se devuelve el cupo al evento; si estaba Agotado vuelve a Programado
            psEvento = conn.prepareStatement(sqlEvento);
            psEvento.setInt(1, idEvento);
            rsEvento = psEvento.executeQuery();

            if (rsEvento.next()) {
                int cupoDisponible = rsEvento.getInt("cupo_disponible");
                String estadoEvento = rsEvento.getString("estado");
                int nuevoCupo = cupoDisponible + cantidadEntradas;
                String nuevoEstado = "Agotado".equalsIgnoreCase(estadoEvento) ? "Programado" : estadoEvento;

                psActualizarEvento = conn.prepareStatement(sqlActualizarEvento);
                psActualizarEvento.setInt(1, nuevoCupo);
                psActualizarEvento.setString(2, nuevoEstado);
                psActualizarEvento.setInt(3, idEvento);
                psActualizarEvento.executeUpdate();
            }

            conn.commit();
            return "Reservacion cancelada con exito.";
        } catch (SQLException ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.out.println("Exception Cancelar: " + ex.getMessage());
            return "No se pudo cancelar el evento.";
        } catch (Exception ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            return "No se pudo establacer conexion con la base de datos.";
        } finally {
            try { if (rsReservacion != null) rsReservacion.close(); } catch (SQLException ignored) {}
            try { if (rsEvento != null) rsEvento.close(); } catch (SQLException ignored) {}
            try { if (psReservacion != null) psReservacion.close(); } catch (SQLException ignored) {}
            try { if (psActualizarReservacion != null) psActualizarReservacion.close(); } catch (SQLException ignored) {}
            try { if (psEvento != null) psEvento.close(); } catch (SQLException ignored) {}
            try { if (psActualizarEvento != null) psActualizarEvento.close(); } catch (SQLException ignored) {}
            conexionSQL.desconectarSQL();
        }
    }   
}
