package controlador;

import app.AppContext;
import vista.Login;
import vista.MenuPrincipal;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ControladorLogin {

    private final Login vista;

    public ControladorLogin(Login vista) {
        this.vista = vista;
        initController();
    }

    private void initController() {
       
        boolean attached = false;
        try {
            Method mBtn = vista.getClass().getMethod("getBtnLogin");
            Object o = mBtn.invoke(vista);
            if (o instanceof JButton) {
                ((JButton) o).addActionListener(e -> validarLogin());
                attached = true;
            }
        } catch (Exception ignored) {}

        try {
            Method mSalir = vista.getClass().getMethod("getBtnSalir");
            Object o2 = mSalir.invoke(vista);
            if (o2 instanceof JButton) {
                ((JButton) o2).addActionListener(e -> System.exit(0));
            }
        } catch (Exception ignored) {}

        // aqui intenta por nombre de campo 
        if (!attached) {
            tryAttachByField("BtnLogin", e -> validarLogin());
            tryAttachByField("BtnSalir", e -> System.exit(0));
        }

        System.out.println("DEBUG: ControladorLogin inicializado. listeners añadidos? " + attached);
    }

    private boolean tryAttachByField(String fieldName, ActionListener listener) {
        try {
            Field f = vista.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object o = f.get(vista);
            if (o instanceof JButton) {
                ((JButton) o).addActionListener(listener);
                return true;
            }
        } catch (Exception ex) {
          
        }
        return false;
    }

    private void validarLogin() {
        try {
            String usuario = getUsuarioFromVista();
            String password = getPasswordFromVista();

            System.out.println("DEBUG: intentar login usuario='" + usuario + "'");

            boolean valido = AppContext.DATOS.validarUsuario(usuario, password);

            if (valido) {
                JOptionPane.showMessageDialog(vista, "Ingreso exitoso");
                abrirMenu();
            } else {
                JOptionPane.showMessageDialog(vista, "Usuario o contraseña incorrectos");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(vista, "Error al validar: " + ex.getMessage());
        }
    }

    private String getUsuarioFromVista() {
        //  getTxtUsuario()
        try {
            Method m = vista.getClass().getMethod("getTxtUsuario");
            Object o = m.invoke(vista);
            if (o instanceof JTextField) return ((JTextField) o).getText().trim();
        } catch (Exception ignored) {}
       
        try {
            Field f = vista.getClass().getDeclaredField("TxtUsuario");
            f.setAccessible(true);
            Object o = f.get(vista);
            if (o instanceof JTextField) return ((JTextField) o).getText().trim();
        } catch (Exception ignored) {}
        return "";
    }

    private String getPasswordFromVista() {
        // getTxtPassword()
        try {
            Method m = vista.getClass().getMethod("getTxtPassword");
            Object o = m.invoke(vista);
            if (o instanceof JPasswordField) return String.valueOf(((JPasswordField) o).getPassword());
            if (o instanceof JTextField) return ((JTextField) o).getText();
        } catch (Exception ignored) {}
       
        try {
            Field f = vista.getClass().getDeclaredField("TxtPassword");
            f.setAccessible(true);
            Object o = f.get(vista);
            if (o instanceof JPasswordField) return String.valueOf(((JPasswordField) o).getPassword());
            if (o instanceof JTextField) return ((JTextField) o).getText();
        } catch (Exception ignored) {}
        return "";
    }

    private void abrirMenu() {
        MenuPrincipal menu = new MenuPrincipal();
        new ControladorMenu(menu, AppContext.DATOS);
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        vista.dispose();
    }
}