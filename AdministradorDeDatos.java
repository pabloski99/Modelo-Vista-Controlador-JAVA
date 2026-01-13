
package dao;

import modelo.Apartamento;
import modelo.Cliente;
import modelo.Alquiler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AdministradorDeDatos {

    private final List<Apartamento> apartamentos = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Alquiler> alquileres = new ArrayList<>();
    private int nextApartamentoId = 1;
    private int nextClienteId = 1;
    private int nextAlquilerId = 1;
    private final java.util.Map<String, String> usuarios = new java.util.HashMap<>();
    
    public AdministradorDeDatos() {
        
// Aca agregamos ejemplos de apartamentos y usuario- contraseña
        addApartamento("Calle 10 #5-20, Bogotá", 2, 1200.0, true);
        addApartamento("Calle 47 sur, Pastranita, Bogotá", 3, 1800.0, true);
        addApartamento("Calle 56 sur,Usme, Bogotá", 1, 900.0, true);

        addCliente("Juan Hernandez", "3001234567", "juan@example.com");
        addCliente("Pablo Franco", "3017077450", "pablo@example.com");
        
        usuarios.put("pablof", "1234+");
    }

    //  para apartamentos 
    public Apartamento addApartamento(String direccion, int habitaciones, double precio, boolean disponible) {
        Apartamento a = new Apartamento(nextApartamentoId++, direccion, habitaciones, precio, disponible);
        apartamentos.add(a);
        return a;
    }

    public List<Apartamento> getApartamentos() {
        return apartamentos;
    }

    public Optional<Apartamento> findApartamentoById(int id) {
        return apartamentos.stream().filter(a -> a.getId() == id).findFirst();
    }

    // para clientes 
    public Cliente addCliente(String nombre, String telefono, String email) {
        Cliente c = new Cliente(nextClienteId++, nombre, telefono, email);
        clientes.add(c);
        return c;
    }

    public List<Cliente> getClientes() {
        return clientes;
    }

    public Optional<Cliente> findClienteById(int id) {
        return clientes.stream().filter(c -> c.getId() == id).findFirst();
    }

    // para alquileres 
    public Alquiler createAlquiler(int apartamentoId, int clienteId, LocalDate inicio, LocalDate finalizacion) {
        Apartamento apt = findApartamentoById(apartamentoId)
                .orElseThrow(() -> new RuntimeException("Apartamento no encontrado (id=" + apartamentoId + ")"));
        Cliente cliente = clientes.stream()
                .filter(c -> c.getId() == clienteId)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado (id=" + clienteId + ")"));

        // disponibilidad
        if (!apt.getDisponible()) {
            throw new IllegalStateException("El apartamento no está disponible (id=" + apartamentoId + ").");
        }

        Alquiler r = new Alquiler(nextAlquilerId++, apt, cliente, inicio, finalizacion);
        alquileres.add(r);

        // apartamento no disponible
        apt.setDisponible(false);

        return r;
    }

    // getter para la lista de alquileres
    public List<Alquiler> getAlquileres() {
        return alquileres;
    }

public void addUsuario(String username, String password) {
    usuarios.put(username, password);
}

public boolean validarUsuario(String username, String password) {
    if (username == null || password == null) return false;
    String p = usuarios.get(username);
    return p != null && p.equals(password);

}
}

