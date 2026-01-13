
package modelo;


public class Apartamento {
    
    private int id;
    private String direccion;
    private int habitaciones;
    private double precioPorMes;
    private boolean disponible;
    
      public Apartamento(int id, String direccion, int habitaciones, double precioPorMes, boolean disponible) {
          
          this.id= id;
          this.direccion= direccion;
          this.habitaciones= habitaciones;
          this.precioPorMes= precioPorMes;
          this.disponible= disponible;
          
      }
      
      public int getId() { return id;}
      public String getDireccion() {return direccion;}
      public int getHabitaciones () {return habitaciones;}
      public double getPrecioPorMes () {return precioPorMes;}
      public boolean getDisponible () {return disponible;}
      
      public void setDisponible (boolean disponible) { this.disponible= disponible;}
      
public void setDireccion(String direccion) { this.direccion = direccion; }
public void setHabitaciones(int habitaciones) { this.habitaciones = habitaciones; }
public void setPrecioPorMes(double precioPorMes) { this.precioPorMes = precioPorMes; }
      
      }
