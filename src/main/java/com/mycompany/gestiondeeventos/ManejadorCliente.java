package com.mycompany.gestiondeeventos;

import Modelos.Eventos;
import Modelos.Reservacion;
import Modelos.Usuario;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

public class ManejadorCliente extends Thread {   
    
    private Socket socket;
    private int numeroCliente;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    
    private EventosDAO eventosDAO;
    private UsuarioDAO usuarioDAO;
    private ReservacionDAO reservacionDAO;
    
    private static int secuenciaNumero = 1;
    private static ArrayList<ManejadorCliente> clientes = new ArrayList<>();

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
        this.numeroCliente = secuenciaNumero++;
    }

    @Override
    public void run() {
        try{
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());
            
            eventosDAO = new EventosDAO();
            usuarioDAO = new UsuarioDAO();
            reservacionDAO = new ReservacionDAO();
            
            clientes.add(this);
            System.out.println("Cliente #" + numeroCliente + " conectado.");
            enviar(numeroCliente);
            
            while(true) {
                String accion = (String) entrada.readObject();
                switch (accion){
                    //Eventos
                    case "CONSULTAR_EVENTOS" -> listarEventos();
                    case "AGREGAR_EVENTO" -> agregarEvento();
                    case "EDITAR_EVENTO" -> editarEvento();
                    case "ELIMINAR_EVENTO" -> eliminarEvento();
                    
                    //Usuarios
                    case "LOGIN" -> iniciarSesion();
                    case "REGISTRARSE" -> registrarse();
                    
                    //Reservaciones
                    case "LISTAR_RESERVACION" -> listarReservaciones();
                    case "AGREGAR_RESERVACION" -> agregarReservacion();
                    case "CANCELAR_RESERVACION" -> cancelarReservacion();
                    
                }
            }
        }catch(Exception ex){
            System.out.println("Cliente #" + numeroCliente + " desconectado: "
                    + socket.getInetAddress());

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error cerrando el socket: " + e.getMessage());
            }

            clientes.remove(this);
        }
    }
    
    //Eventos
    private void listarEventos(){
        try{
            DefaultTableModel modelo = EventosDAO.consultar();
            enviar(modelo);
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    
    private void agregarEvento(){
        try{
            Eventos nuevo = (Eventos) entrada.readObject();
            if (nuevo == null){
                enviar("ERROR_DATOS");
                return;
            }
            String respuesta = eventosDAO.agregar(nuevo);
            enviar(respuesta);
            broadcast("ACTUALIZAR_EVENTOS");
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    
    private void editarEvento(){
        try{
            Eventos editado = (Eventos) entrada.readObject();
            if (editado == null){
                enviar("ERROR_DATOS");
                return;
            }
            String respuesta = eventosDAO.editar(editado);
            enviar(respuesta);
            broadcast("ACTUALIZAR_EVENTOS");
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    
    private void eliminarEvento(){
       try{
            int idEvento = (int) entrada.readObject();
            String respuesta = eventosDAO.eliminar(idEvento);
            enviar(respuesta);
            broadcast("ACTUALIZAR_EVENTOS");
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    
    //Usuarios
    
    private void iniciarSesion(){
        try{
            String usuario = (String) entrada.readObject();
            String contrasena = (String) entrada.readObject();
            Usuario u = UsuarioDAO.iniciarSesion(usuario, contrasena);
            enviar(u);
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    
    private void registrarse(){
        try{
            Usuario nuevo = (Usuario) entrada.readObject();
            if (nuevo == null){
                enviar("ERROR_DATOS");
                return;
            }
            String respuesta = usuarioDAO.agregar(nuevo);
            enviar(respuesta);
            broadcast("ACTUALIZAR_USUARIOS");
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    
    //RESERVACIONES
    private void listarReservaciones(){
        try{
            int idUsuario = (int) entrada.readObject();
            DefaultTableModel modelo = ReservacionDAO.consultar(idUsuario);
            enviar(modelo);
        } catch (Exception ex) {
            enviar("ERROR_SQL");
        }
    }
    
    private void agregarReservacion(){
        try{
            Reservacion nueva = (Reservacion) entrada.readObject();
            if (nueva == null){
                enviar("ERROR_DATOS");
                return;
            }
            String respuesta = reservacionDAO.agregar(nueva);
            enviar(respuesta);
            broadcast("ACTUALIZAR_RESERVACIONES");
            broadcast("ACTUALIZAR_EVENTOS");
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    

    private void cancelarReservacion(){
        try{
            int idReservacion = (int) entrada.readObject();
            String respuesta = reservacionDAO.cancelar(idReservacion);
            enviar(respuesta);
            broadcast("ACTUALIZAR_RESERVACIONES");
            broadcast("ACTUALIZAR_EVENTOS");
        }catch(Exception ex){
            enviar("ERROR_SQL");
        }
    }
    
    private void enviar(Object obj) {
        try {
            salida.writeObject(obj);
            salida.flush();
        } catch (IOException ex) {
            System.out.println("Error enviando datos al cliente #" + numeroCliente);
        }
    }
    
    private static void broadcast(String mensaje) {
        for (ManejadorCliente cliente : clientes) {
            cliente.enviar(mensaje);
        }
    }
    
    
}
