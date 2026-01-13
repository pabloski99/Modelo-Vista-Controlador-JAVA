
package controlador;

import dao.AdministradorDeDatos;
import modelo.Alquiler;
import modelo.Apartamento;
import modelo.Cliente;
import vista.MenuPrincipal;
import vista.vistaAlquileres;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ControladorAlquileres {
    private final vistaAlquileres vista;
    private final AdministradorDeDatos datos;
    private final MenuPrincipal menu;

    public ControladorAlquileres(vistaAlquileres vista, AdministradorDeDatos datos, MenuPrincipal menu) {
        this.vista = vista;
        this.datos = datos;
        this.menu = menu;
        initController();
        cargarTabla();
    }

    private void initController() {
        vista.getBtnAgregarAlquileres().addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { agregarAlquiler(); }
        });
        vista.getBtnEditarAlquileres().addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { editarAlquiler(); }
        });
        vista.getBtnEliminarAlquileres().addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { eliminarAlquiler(); }
        });
        vista.getBtnVolver().addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { volverAlMenu(); }
        });
    }

    // Tabla 
    private void cargarTabla() {
        String[] columnas = {"ID", "Apartamento", "Cliente", "Fecha Inicio", "Fecha Fin"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        List<Alquiler> lista = obtenerListaAlquileres();
        for (int i = 0; i < lista.size(); i++) {
            Alquiler a = lista.get(i);
            Object[] fila = new Object[] {
                    a.getId(),
                    a.getApartamento() != null ? a.getApartamento().getDireccion() : "N/A",
                    a.getCliente() != null ? a.getCliente().getNombre() : "N/A",
                    a.getFechaDeInicio() != null ? a.getFechaDeInicio().toString() : "",
                    a.getFechaDeFinalizacion() != null ? a.getFechaDeFinalizacion().toString() : ""
            };
            model.addRow(fila);
        }

        vista.getTablaAlquileres().setModel(model);
        try { vista.getTablaAlquileres().getColumnModel().getColumn(0).setMaxWidth(60); } catch (Exception ignored) {}
    }

  
    @SuppressWarnings("unchecked")
   private List<Alquiler> obtenerListaAlquileres() {
    try {
        // metodo getAlquileres()
        Method m = datos.getClass().getMethod("getAlquileres");
        return (List<Alquiler>) m.invoke(datos);
    } catch (Exception ignored) {}

       return new ArrayList<>();
}
    // crear alquiler 
    private Alquiler crearAlquilerEnDAO(int aptId, int cliId, LocalDate inicio, LocalDate fin) throws Exception {
        try {
           
            Method m = datos.getClass().getMethod("createAlquiler", int.class, int.class, LocalDate.class, LocalDate.class);
            Object res = m.invoke(datos, aptId, cliId, inicio, fin);
            return (Alquiler) res;
        } catch (NoSuchMethodException nsme) {
          
            try {
                Method m2 = datos.getClass().getMethod("addAlquiler", int.class, int.class, LocalDate.class, LocalDate.class);
                Object res2 = m2.invoke(datos, aptId, cliId, inicio, fin);
                return (Alquiler) res2;
            } catch (NoSuchMethodException nsme2) {
                
                try {
                    Method m3 = datos.getClass().getMethod("createAlquiler", Integer.class, Integer.class, LocalDate.class, LocalDate.class);
                    Object res3 = m3.invoke(datos, aptId, cliId, inicio, fin);
                    return (Alquiler) res3;
                } catch (Exception e) {
                    
                    throw new NoSuchMethodException("No se encontró un método de creación de alquiler (createAlquiler/addAlquiler) en AdministradorDeDatos.");
                }
            }
        }
    }

    //  Operaciones 

    // para obtener id del alquiler seleccionado en la tabla
    private Integer obtenerIdSeleccionado() {
        int row = vista.getTablaAlquileres().getSelectedRow();
        if (row == -1) return null;
        Object val = vista.getTablaAlquileres().getValueAt(row, 0);
        if (val == null) return null;
        try { return Integer.parseInt(val.toString()); } catch (NumberFormatException ex) { return null; }
    }

    // agregar alquiler
    private void agregarAlquiler() {
        try {
            // buscar apartamentos disponibles
            List<Apartamento> disponibles = new ArrayList<>();
            List<Apartamento> todosApt = datos.getApartamentos(); 
            for (int i = 0; i < todosApt.size(); i++) {
                Apartamento ap = todosApt.get(i);
                if (ap.getDisponible()) disponibles.add(ap);
            }

            if (disponibles.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "No hay apartamentos disponibles para alquilar.");
                return;
            }

            String[] opcionesApt = new String[disponibles.size()];
            for (int i = 0; i < disponibles.size(); i++) {
                opcionesApt[i] = disponibles.get(i).getId() + " - " + disponibles.get(i).getDireccion();
            }

            String selApt = (String) JOptionPane.showInputDialog(vista,
                    "Selecciona apartamento:",
                    "Apartamentos disponibles",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opcionesApt,
                    opcionesApt[0]);

            if (selApt == null) return;
            int aptId = Integer.parseInt(selApt.split(" - ")[0].trim());

            // elegir cliente
            List<Cliente> clientes = datos.getClientes();
            if (clientes.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "No hay clientes. Registra un cliente antes.");
                return;
            }
            String[] opcionesCli = new String[clientes.size()];
            for (int i = 0; i < clientes.size(); i++) opcionesCli[i] = clientes.get(i).getId() + " - " + clientes.get(i).getNombre();

            String selCli = (String) JOptionPane.showInputDialog(vista,
                    "Selecciona cliente:",
                    "Clientes",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opcionesCli,
                    opcionesCli[0]);
            if (selCli == null) return;
            int cliId = Integer.parseInt(selCli.split(" - ")[0].trim());

            // fechas
            String sInicio = JOptionPane.showInputDialog(vista, "Fecha inicio (YYYY-MM-DD):");
            if (sInicio == null) return;
            LocalDate inicio = LocalDate.parse(sInicio.trim());

            String sFin = JOptionPane.showInputDialog(vista, "Fecha fin (YYYY-MM-DD):");
            if (sFin == null) return;
            LocalDate fin = LocalDate.parse(sFin.trim());

            if (fin.isBefore(inicio) || fin.isEqual(inicio)) {
                JOptionPane.showMessageDialog(vista, "La fecha de finalización debe ser posterior a la fecha de inicio.");
                return;
            }

            // Crear alquiler en el DAO
            try {
                Alquiler nuevo = crearAlquilerEnDAO(aptId, cliId, inicio, fin);
                if (nuevo == null) {
                    JOptionPane.showMessageDialog(vista, "No se pudo crear el alquiler (respuesta nula del DAO).");
                    return;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, "Error al crear alquiler: " + ex.getMessage());
                return;
            }

            // marcar apto como no disponible 
            try {
                // buscar el apartamento y marcar no disponible
                for (int i = 0; i < todosApt.size(); i++) {
                    if (todosApt.get(i).getId() == aptId) {
                        todosApt.get(i).setDisponible(false);
                        break;
                    }
                }
            } catch (Exception ignored) {}

            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Alquiler creado correctamente.");
        } catch (DateTimeParseException dtp) {
            JOptionPane.showMessageDialog(vista, "Formato de fecha inválido. Usa YYYY-MM-DD.");
        } catch (NumberFormatException nf) {
            JOptionPane.showMessageDialog(vista, "ID inválido.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error inesperado: " + ex.getMessage());
        }
    }

    // editar alquiler
    private void editarAlquiler() {
        try {
            Integer id = obtenerIdSeleccionado();
            if (id == null) {
                JOptionPane.showMessageDialog(vista, "Selecciona un alquiler para editar.");
                return;
            }

            List<Alquiler> alquileres = obtenerListaAlquileres();
            Alquiler al = null;
            int index = -1;
            for (int i = 0; i < alquileres.size(); i++) {
                if (alquileres.get(i).getId() == id) { al = alquileres.get(i); index = i; break; }
            }

            if (al == null) {
                JOptionPane.showMessageDialog(vista, "Alquiler no encontrado.");
                return;
            }

            String sInicio = JOptionPane.showInputDialog(vista, "Fecha inicio (YYYY-MM-DD):", al.getFechaDeInicio().toString());
            if (sInicio == null) return;
            LocalDate inicio = LocalDate.parse(sInicio.trim());

            String sFin = JOptionPane.showInputDialog(vista, "Fecha fin (YYYY-MM-DD):", al.getFechaDeFinalizacion().toString());
            if (sFin == null) return;
            LocalDate fin = LocalDate.parse(sFin.trim());

            if (fin.isBefore(inicio) || fin.isEqual(inicio)) {
                JOptionPane.showMessageDialog(vista, "La fecha de finalización debe ser posterior a la fecha de inicio.");
                return;
            }

            try {
                al.getClass().getMethod("setFechaDeInicio", LocalDate.class).invoke(al, inicio);
                al.getClass().getMethod("setFechaDeFinalizacion", LocalDate.class).invoke(al, fin);
            } catch (NoSuchMethodException nsme) {
                if (index != -1) {
                    Alquiler nuevo = new Alquiler(id, al.getApartamento(), al.getCliente(), inicio, fin);
                    obtenerListaAlquileres().set(index, nuevo);
                }
            }

            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Alquiler actualizado.");
        } catch (DateTimeParseException dtp) {
            JOptionPane.showMessageDialog(vista, "Formato de fecha inválido. Usa YYYY-MM-DD.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error: " + ex.getMessage());
        }
    }

    // eliminar alquiler 
    private void eliminarAlquiler() {
        try {
            Integer id = obtenerIdSeleccionado();
            if (id == null) {
                JOptionPane.showMessageDialog(vista, "Selecciona un alquiler para eliminar.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(vista, "¿Eliminar alquiler ID=" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            List<Alquiler> alquileres = obtenerListaAlquileres();
            int idx = -1;
            Alquiler al = null;
            for (int i = 0; i < alquileres.size(); i++) {
                if (alquileres.get(i).getId() == id) {
                    idx = i;
                    al = alquileres.get(i);
                    break;
                }
            }

            if (idx != -1) {
                try {
                    Apartamento apt = al.getApartamento();
                    apt.setDisponible(true);
                } catch (Exception ignored) {}

                alquileres.remove(idx);
                cargarTabla();
                JOptionPane.showMessageDialog(vista, "Alquiler eliminado.");
            } else {
                JOptionPane.showMessageDialog(vista, "No se encontró el alquiler.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error: " + ex.getMessage());
        }
    }

    // volver al menu
    private void volverAlMenu() {
        vista.dispose();
        menu.setVisible(true);
    }
}