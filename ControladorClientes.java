
package controlador;

import dao.AdministradorDeDatos;
import modelo.Cliente;
import vista.MenuPrincipal;
import vista.vistaClientes;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ControladorClientes {
    private final vistaClientes vista;
    private final AdministradorDeDatos datos;
    private final MenuPrincipal menu;

    public ControladorClientes(vistaClientes vista, AdministradorDeDatos datos, MenuPrincipal menu) {
        this.vista = vista;
        this.datos = datos;
        this.menu = menu;
        initController();
        cargarTabla();
    }

    private void initController() {
        vista.getBtnAgregarClientes().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarCliente();
            }
        });

        vista.getBtnEditarClientes().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarCliente();
            }
        });

        vista.getBtnEliminarClientes().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarCliente();
            }
        });

        vista.getBtnVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                volverAlMenu();
            }
        });
    }

    private void cargarTabla() {
        String[] columnas = {"ID", "Nombre", "Teléfono", "Email"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        for (int i = 0; i < datos.getClientes().size(); i++) {
            Cliente c = datos.getClientes().get(i);
            Object[] fila = new Object[] { c.getId(), c.getNombre(), c.getTelefono(), c.getEmail() };
            model.addRow(fila);
        }

        vista.getTablaClientes().setModel(model);
        try { vista.getTablaClientes().getColumnModel().getColumn(0).setMaxWidth(60); } catch (Exception ignored) {}
    }

    private Integer obtenerIdSeleccionado() {
        int row = vista.getTablaClientes().getSelectedRow();
        if (row == -1) return null;
        Object val = vista.getTablaClientes().getValueAt(row, 0);
        if (val == null) return null;
        try { return Integer.parseInt(val.toString()); } catch (NumberFormatException ex) { return null; }
    }

    private void agregarCliente() {
        try {
            String nombre = JOptionPane.showInputDialog(vista, "Nombre completo:");
            if (nombre == null || nombre.trim().isEmpty()) return;

            String telefono = JOptionPane.showInputDialog(vista, "Teléfono:");
            if (telefono == null) return;

            String email = JOptionPane.showInputDialog(vista, "Email:");
            if (email == null) return;

            datos.addCliente(nombre, telefono, email);
            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Cliente agregado correctamente.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error: " + ex.getMessage());
        }
    }

    private void editarCliente() {
        try {
            Integer id = obtenerIdSeleccionado();
            if (id == null) {
                String sId = JOptionPane.showInputDialog(vista, "ID del cliente a editar:");
                if (sId == null) return;
                id = Integer.parseInt(sId);
            }

            // buscar cliente por id 
            Cliente encontrado = null;
            int idx = -1;
            for (int i = 0; i < datos.getClientes().size(); i++) {
                Cliente c = datos.getClientes().get(i);
                if (c.getId() == id) { encontrado = c; idx = i; break; }
            }

            if (encontrado == null) {
                JOptionPane.showMessageDialog(vista, "No existe cliente con ID = " + id);
                return;
            }

            Cliente c = encontrado;
            String nombre = JOptionPane.showInputDialog(vista, "Nombre:", c.getNombre());
            if (nombre == null) return;

            String telefono = JOptionPane.showInputDialog(vista, "Teléfono:", c.getTelefono());
            if (telefono == null) return;

            String email = JOptionPane.showInputDialog(vista, "Email:", c.getEmail());
            if (email == null) return;

           
            try {
                c.getClass().getMethod("setNombre", String.class).invoke(c, nombre);
                c.getClass().getMethod("setTelefono", String.class).invoke(c, telefono);
                c.getClass().getMethod("setEmail", String.class).invoke(c, email);
            } catch (NoSuchMethodException nsme) {
              
                Cliente nuevo = new Cliente(id, nombre, telefono, email);
                if (idx != -1) datos.getClientes().set(idx, nuevo);
            } catch (Exception ex) {
               
                JOptionPane.showMessageDialog(vista, "Error al actualizar: " + ex.getMessage());
                return;
            }

            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Cliente actualizado.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "ID inválido.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error: " + ex.getMessage());
        }
    }

    private void eliminarCliente() {
        int fila = vista.getTablaClientes().getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un cliente para eliminar.");
            return;
        }

        Object valId = vista.getTablaClientes().getValueAt(fila, 0);
        if (valId == null) { JOptionPane.showMessageDialog(vista, "ID inválido."); return; }

        int id;
        try { id = Integer.parseInt(valId.toString()); } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(vista, "ID inválido."); return; }

        int confirm = JOptionPane.showConfirmDialog(vista, "¿Eliminar cliente ID=" + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // eliminación 
        boolean eliminado = false;
        for (int i = 0; i < datos.getClientes().size(); i++) {
            if (datos.getClientes().get(i).getId() == id) {
                datos.getClientes().remove(i);
                eliminado = true;
                break;
            }
        }

        if (eliminado) {
            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Cliente eliminado.");
        } else {
            JOptionPane.showMessageDialog(vista, "No se pudo eliminar el cliente.");
        }
    }

    private void volverAlMenu() {
        vista.dispose();
        menu.setVisible(true);
    }
}