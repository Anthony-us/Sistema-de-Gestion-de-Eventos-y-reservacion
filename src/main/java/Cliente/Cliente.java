package Cliente;

import java.awt.EventQueue;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import javax.swing.JOptionPane;

public class Cliente {
    private static final String HOST = "localhost";
    private static final int PUERTO = 5000;
    
    private final Socket socket;
    private final ObjectOutputStream salida;
    private final ObjectInputStream entrada;
    
    public Cliente(String host, int puerto) throws IOException{
        this.socket = new Socket(host, puerto);
        this.salida = new ObjectOutputStream(socket.getOutputStream());
        this.salida.flush();
        this.entrada = new ObjectInputStream(socket.getInputStream());
    }
    
    public Object leerObjeto() throws IOException, ClassNotFoundException {
        return entrada.readObject();
    }
    
    public Object enviarPeticion(String accion, Object dato)
            throws IOException, ClassNotFoundException{
        salida.writeObject(accion);
        if(dato != null){
            salida.writeObject(dato);
        }
        salida.flush();
        return leerRespuesta();
    }
    
    public Object enviarLogin(String usuario, String contrasena)
            throws IOException, ClassNotFoundException{
        salida.writeObject("LOGIN");
        salida.writeObject(usuario);
        salida.writeObject(contrasena);
        salida.flush();
        return leerRespuesta();
    }
    
    // Lee la respuesta del servidor ignorando los avisos de actualizacion (broadcast),
    // para que un "ACTUALIZAR_..." no se confunda con una respuesta.
    private Object leerRespuesta() throws IOException, ClassNotFoundException {
        Object objeto = entrada.readObject();
        while (objeto instanceof String && ((String) objeto).startsWith("ACTUALIZAR_")) {
            objeto = entrada.readObject();
        }
        return objeto;
    }
    
    public void cerrar(){
        try{
            if(socket != null && !socket.isClosed()){
                socket.close();
            } 
        } catch(IOException e){
            System.out.println("Error cerrando socket en Cleinte: " + e.getMessage());
        }
    }
    public static void main(String[] args) {
        EventQueue.invokeLater(() ->{
            try{
                Cliente cliente = new Cliente(HOST, PUERTO);
                //lee el numeroCliente incial que envia ManejadorCliente
                cliente.leerObjeto();
                new Menu_Principal(cliente).setVisible(true);
            }catch(Exception ex){
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar con el servidor (" + HOST + ":" + PUERTO + "):\n" + ex.getMessage(),
                        "Error de conexión", JOptionPane.ERROR_MESSAGE);
                new Menu_Principal().setVisible(true);
            }
        });
    }
    
}
