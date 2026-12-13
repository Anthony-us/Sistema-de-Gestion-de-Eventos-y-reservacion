package Modelos;

import java.io.Serializable;


public class Usuario implements Serializable{

    private int id;
    private String nombre;
    private String apellidos;
    private int telefono;
    private String correo;
    private String usuario;
    private String contrasena;
    private Tipo rol;

    //Cosntructor para Registrar Usuario
    public Usuario(String nombre, String apellidos, int telefono, String correo, String usuario, String contrasena, Tipo rol) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    //Constructor para editar
    public Usuario(int id, String nombre, String apellidos, int telefono, String correo, String usuario, String contrasena, Tipo rol) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    //Constructor para eliminar y Consultar
    public Usuario(int id) {
        this.id = id;
    }

    
    @Override
    public String toString() {
        return nombre + "(" + rol + ")";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public Tipo getRol() {
        return rol;
    }

    public void setRol(Tipo rol) {
        this.rol = rol;
    }
}
