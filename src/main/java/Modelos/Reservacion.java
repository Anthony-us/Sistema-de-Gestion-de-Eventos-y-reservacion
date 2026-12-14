package Modelos;

import java.io.Serializable;


public class Reservacion implements Serializable{  
    private int id;
    private Eventos evento;
    private Usuario cliente;
    private int cantidadEntradas;
    private String fechaReserva;
    private EstadoReservacion estado;
    private double total;

    // Crea una nueva reservacion
    public Reservacion(Eventos evento, Usuario cliente, int cantidadEntradas, String fechaReserva, EstadoReservacion estado, double total) {
        setEvento(evento);
        setCliente(cliente);
        setCantidadEntradas(cantidadEntradas);
        this.fechaReserva = fechaReserva;
        this.estado = estado;
        this.total = calcularTotal();
    }   
    
    // Constructor para consultar
    public Reservacion(int id, Eventos evento, Usuario cliente, int cantidadEntradas, String fechaReserva, EstadoReservacion estado, double total) {
        this.id = id;
        setEvento(evento);
        setCliente(cliente);
        setCantidadEntradas(cantidadEntradas);
        this.fechaReserva = fechaReserva;
        this.estado = estado;
        this.total = total;
    }

    public double calcularTotal(){
        if(evento == null){
            return 0.0;
        }
        return evento.getPrecio() * cantidadEntradas;
    }   

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Eventos getEvento() {
        return evento;
    }
    //Validar que sea un evento y no null
    public void setEvento(Eventos evento) {
        if (evento == null){
            throw new IllegalArgumentException("La reservación debe expecificar "
                    + "el evento al que quiere reservar");
        }
        this.evento = evento;
    }

    public Usuario getCliente() {
        return cliente;
    }
    //Validar que sea cliente y que no sea null
    public void setCliente(Usuario cliente) {
        if (cliente == null || cliente.getRol() != Tipo.Cliente){
            throw new IllegalArgumentException("Solo usuario con rol cliente puede realizar una reservacion");
        }
        this.cliente = cliente;
    }

    public int getCantidadEntradas() {
        return cantidadEntradas;
    }
    //Verificar que la cantidad de entradas sea mayor a 0
    public void setCantidadEntradas(int cantidadEntradas) {
        if (cantidadEntradas <= 0){
            throw new IllegalArgumentException("La cartidad de entradas debe ser mayor a 0");
        }
        this.cantidadEntradas = cantidadEntradas;
        if (evento != null){
            this.total = calcularTotal();
        }
    }

    public String getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(String fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public EstadoReservacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoReservacion estado) {
        this.estado = estado;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return "Reservacion #" + id + " - " + evento.getTitulo() + " x" + cantidadEntradas;
    }

    
    
    
}
