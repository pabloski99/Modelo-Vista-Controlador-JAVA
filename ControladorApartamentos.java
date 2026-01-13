
package controlador;

import dao.AdministradorDeDatos;
import modelo.Apartamento;
import vista.vistaApartamentos;
import vista.MenuPrincipal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.Optional;

public class ControladorApartamentos {
    private final vistaApartamentos vista;
    private final AdministradorDeDatos datos;
    private final MenuPrincipal menu; 

    public ControladorApartamentos(vistaApartamentos vista, AdministradorDeDatos datos, MenuPrincipal menu) {
        this.vista = vista;
        this.datos = datos;
        this.menu = menu;
        initController();
        cargarTabla(); 
    }

    private void initController() {
        vista.getBtnAgregarApartamento().addActionListener(e -> agregarApartamento());
        vista.getBtnEditarApartamento().addActionListener(e -> editarApartamento());
        vista.getBtnEliminarApartamento().addActionListener(e -> eliminarApartamento());
        vista.getBtnVolver().addActionListener(e -> volverAlMenu());
    }

    // para cargar y refrescar la tabla desde el DAO
    private void cargarTabla() {
        String[] columnas = {"ID", "Dirección", "Habitaciones", "Precio", "Disponible"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };

        for (Apartamento a : datos.getApartamentos()) {
            Object[] fila = new Object[] {
                    a.getId(),
                    a.getDireccion(),
                    a.getHabitaciones(),
                    a.getPrecioPorMes(),
                    a.getDisponible() ? "Sí" : "No"
            };
            model.addRow(fila);
        }

        // getter que se añadio en la vista 
        vista.getTablaApartamentos().setModel(model);

        // columnas mas estrechas 
        try {
            vista.getTablaApartamentos().getColumnModel().getColumn(0).setMaxWidth(60);
        } catch (Exception ignored) {}
    }

    // extrae el ID de la fila seleccionada y devuelve null si no hay seleccion
    private Integer obtenerIdSeleccionado() {
        int row = vista.getTablaApartamentos().getSelectedRow();
        if (row == -1) return null;
        Object val = vista.getTablaApartamentos().getValueAt(row, 0);
        if (val == null) return null;
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    // para que aparezca el texto agregado
    private void agregarApartamento() {
        try {
            String direccion = JOptionPane.showInputDialog(vista, "Dirección:");
            if (direccion == null || direccion.trim().isEmpty()) return;

            String sHab = JOptionPane.showInputDialog(vista, "Número de habitaciones:");
            if (sHab == null) return;
            int habitaciones = Integer.parseInt(sHab);

            String sPrecio = JOptionPane.showInputDialog(vista, "Precio por mes:");
            if (sPrecio == null) return;
            double precio = Double.parseDouble(sPrecio);

            datos.addApartamento(direccion, habitaciones, precio, true);
            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Apartamento agregado correctamente.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Número inválido. Intenta de nuevo.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error: " + ex.getMessage());
        }
    }

    // editar usando la fila seleccionada
    private void editarApartamento() {
        try {
            Integer id = obtenerIdSeleccionado();
            if (id == null) {
                String sId = JOptionPane.showInputDialog(vista, "ID del apartamento a editar:");
                if (sId == null) return;
                id = Integer.parseInt(sId);
            }

            Optional<Apartamento> opt = datos.findApartamentoById(id);
            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "No existe un apartamento con ID = " + id);
                return;
            }

            Apartamento a = opt.get();

            String direccion = JOptionPane.showInputDialog(vista, "Dirección:", a.getDireccion());
            if (direccion == null) return;

            String sHab = JOptionPane.showInputDialog(vista, "Habitaciones:", String.valueOf(a.getHabitaciones()));
            if (sHab == null) return;
            int habitaciones = Integer.parseInt(sHab);

            String sPrecio = JOptionPane.showInputDialog(vista, "Precio por mes:", String.valueOf(a.getPrecioPorMes()));
            if (sPrecio == null) return;
            double precio = Double.parseDouble(sPrecio);

            // usamos los setters del modelo 
            a.setDireccion(direccion);
            a.setHabitaciones(habitaciones);
            a.setPrecioPorMes(precio);

            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Apartamento actualizado.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Número inválido. Intenta de nuevo.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error: " + ex.getMessage());
        }
    }

    // eliminar usando la fila seleccionada 
    private void eliminarApartamento() {
        int fila = vista.getTablaApartamentos().getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un apartamento para eliminar.");
            return;
        }

        Object valId = vista.getTablaApartamentos().getValueAt(fila, 0);
        if (valId == null) {
            JOptionPane.showMessageDialog(vista, "ID inválido en la fila seleccionada.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(valId.toString());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "ID inválido.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                vista,
                "¿Seguro que deseas eliminar este apartamento?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // eliminación segura para aptos
        boolean eliminado = false;
        for (int i = 0; i < datos.getApartamentos().size(); i++) {
            if (datos.getApartamentos().get(i).getId() == id) {
                datos.getApartamentos().remove(i);
                eliminado = true;
                break;
            }
        }

        if (eliminado) {
            cargarTabla();
            JOptionPane.showMessageDialog(vista, "Apartamento eliminado correctamente.");
        } else {
            JOptionPane.showMessageDialog(vista, "Error: No se pudo eliminar el apartamento.");
        }
    }

    private void volverAlMenu() {
        vista.dispose();
        menu.setVisible(true);
    }
}