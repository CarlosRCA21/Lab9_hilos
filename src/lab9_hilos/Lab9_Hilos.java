package lab9_hilos;

import java.awt.EventQueue;

public class Lab9_Hilos {
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new VentanaPrincipal().setVisible(true);
            }
        });
    }
}
