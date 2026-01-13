
package modelo;

import java.time.LocalDate;

public class Alquiler {

    private int id;
    private Apartamento apartamento;
    private Cliente cliente;
    private LocalDate fechaDeInicio;
    private LocalDate fechaDeFinalizacion;

    public Alquiler(int id, Apartamento apartamento, Cliente cliente, LocalDate fechaDeInicio, LocalDate fechaDeFinalizacion) {
        this.id = id;
        this.apartamento = apartamento;
        this.cliente = cliente;
        this.fechaDeInicio = fechaDeInicio;
        this.fechaDeFinalizacion = fechaDeFinalizacion;
    }

    //Getters
    public int getId() { return id; }
    public Apartamento getApartamento() { return apartamento; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaDeInicio() { return fechaDeInicio; }
    public LocalDate getFechaDeFinalizacion() { return fechaDeFinalizacion; }

    // Setters
    public void setFechaDeInicio(LocalDate fechaDeInicio) { this.fechaDeInicio = fechaDeInicio; }
    public void setFechaDeFinalizacion(LocalDate fechaDeFinalizacion) { this.fechaDeFinalizacion = fechaDeFinalizacion; }

    // Este seria para cambiar referencias a apto-cliente:
    public void setApartamento(Apartamento apartamento) { this.apartamento = apartamento; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}