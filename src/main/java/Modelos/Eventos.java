package Modelos;

import java.io.Serializable;

public class Eventos implements Serializable{
    private int idEvento;
    private String Titulo;
    private String fecha;
    private String lugar;
    private String direccion;
    private double precio;
    private int cupoDisponible;
    private Estado estado;
    private String organizador;
    
    public Eventos(){
    }
    
    //Registrar Evento
    public Eventos(String Titulo, String fecha, String lugar, String direccion, double precio, int cupoDisponible, Estado estado, String organizador){
        this.Titulo = Titulo;
        this.fecha = fecha;
        this.lugar = lugar;
        this.direccion = direccion;
        setPrecio(precio);
        setCupoDisponible(cupoDisponible);
        this.estado = estado;
        this.organizador = organizador;
    }
    
    //Constructor para editar y cargar los datos desde la base de datos a la tabla

    public Eventos(int idEvento, String Titulo, String fecha, String lugar, String direccion, double precio, int cupoDisponible, Estado estado, String organizador) {
        this.idEvento = idEvento;
        this.Titulo = Titulo;
        this.fecha = fecha;
        this.lugar = lugar;
        this.direccion = direccion;
        setPrecio(precio);
        setCupoDisponible(cupoDisponible);
        this.estado = estado;
        this.organizador = organizador;
    }
    
    //Constructor para eliminar 

    public Eventos(int idEvento) {
        this.idEvento = idEvento;
    }

    public boolean hayCupo(int cantidad) {
        return estado == Estado.Programado && cantidad > 0 && cupoDisponible >= cantidad;
    }
    
    public void reservarCupo(int cantidad){
        if (!hayCupo(cantidad)){
            throw new IllegalStateException("No hay cupo suficiente para el evento "+ Titulo);
        }
        
        cupoDisponible -= cantidad;
        if (cupoDisponible == 0){
            estado = Estado.Agotado;
        }
    }
    

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        this.idEvento = idEvento;
    }

    public String getTitulo() {
        return Titulo;
    }

    public void setTitulo(String Titulo) {
        this.Titulo = Titulo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if(precio < 0){
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        
        this.precio = precio;
    }

    public int getCupoDisponible() {
        return cupoDisponible;
    }

    public void setCupoDisponible(int cupoDisponible) {
        if (cupoDisponible < 0){
            throw new IllegalArgumentException("El cupo disponible no puede ser negativo");
        }
        this.cupoDisponible = cupoDisponible;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getOrganizador() {
        return organizador;
    }

    public void setOrganizador(String organizador) {
        this.organizador = organizador;
    }

    
}  

