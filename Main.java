package alquilerapartamentosmvc;

import vista.Login;
import controlador.ControladorLogin;

public class Main {
    public static void main(String[] args) {
        
    
        java.awt.EventQueue.invokeLater(() -> {
            // mostrar pantalla de login primero
            Login login = new Login();

            // crear el controlador que añade lógica al login
            new ControladorLogin(login);

            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });
    }
}