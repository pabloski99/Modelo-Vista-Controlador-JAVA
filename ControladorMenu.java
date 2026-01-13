package controlador;

import dao.AdministradorDeDatos;
import vista.MenuPrincipal;
import vista.vistaApartamentos;
import vista.vistaClientes;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import vista.vistaAlquileres;

public class ControladorMenu {

    private final MenuPrincipal vista;
    private final AdministradorDeDatos datos;

    public ControladorMenu(MenuPrincipal vista, AdministradorDeDatos datos) {
        this.vista = vista;
        this.datos = datos;
        initController();
    }

    private void initController() {
        //  para máxima compatibilidad (ActionListener)
        this.vista.getBtnGestionarApartamento().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirGestionApartamento();
            }
        });

        this.vista.getBtnGestionarCliente().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirGestionCliente();
            }
        });

        this.vista.getBtnGestionarAlquiler().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirGestionAlquiler();
            }
        });

        this.vista.getBtnSalir().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salir();
            }
        });
    }

    private void abrirGestionApartamento() {
        // vista-controlador de apartamentos para mostrarla
        vistaApartamentos va = new vistaApartamentos();
        new ControladorApartamentos(va, datos, vista); 
        vista.setVisible(false);
        va.setVisible(true);
    }

    private void abrirGestionCliente() {
        // vista-controlador de clientes para mostrarla
        vistaClientes vc = new vistaClientes();
        new ControladorClientes(vc, datos, vista); 
        vista.setVisible(false);
        vc.setVisible(true);
    }

    private void abrirGestionAlquiler() {
    
    vistaAlquileres va = new vistaAlquileres();
    new ControladorAlquileres(va, datos, vista);
    va.setVisible(true);
    
    }
    

    private void salir() {
        //aqui aparece el mensaje de confimarcion por si quieremos salir
        int resp = JOptionPane.showConfirmDialog(vista,
                "¿Seguro que deseas salir?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}