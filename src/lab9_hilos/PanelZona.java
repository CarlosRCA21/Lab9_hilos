package lab9_hilos;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class PanelZona extends JPanel {
    public static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private final JLabel lblOcupacion = new JLabel();
    private final JLabel[] lblTrabajadores;
    private final JList<Paquete>[] listas;

    @SuppressWarnings("unchecked")
    public PanelZona(String titulo, int trabajadores, int rutas) {
        super(new BorderLayout(0, 4));
        setBorder(BorderFactory.createTitledBorder(titulo));

        JPanel norte = new JPanel(new GridLayout(trabajadores + 1, 1));
        lblOcupacion.setFont(MONO);
        norte.add(lblOcupacion);
        lblTrabajadores = new JLabel[trabajadores];
        for (int i = 0; i < trabajadores; i++) {
            lblTrabajadores[i] = new JLabel();
            norte.add(lblTrabajadores[i]);
        }
        add(norte, BorderLayout.NORTH);

        listas = new JList[Math.max(rutas, 1)];
        JPanel centro = new JPanel(new GridLayout(1, listas.length, 4, 0));
        for (int i = 0; i < listas.length; i++) {
            listas[i] = new JList<>();
            listas[i].setCellRenderer(new RenderPaquete());
            JScrollPane scroll = new JScrollPane(listas[i]);
            if (rutas > 0) {
                scroll.setBorder(BorderFactory.createTitledBorder("Ruta " + (i + 1)));
            }
            centro.add(scroll);
        }
        add(centro, BorderLayout.CENTER);
    }

    public void actualizar(Zona zona, Trabajador[] trabajadores) {
        Paquete[] datos = zona.copia();
        lblOcupacion.setText(barra(datos.length, zona.getCapacidad()) + " "
                + datos.length + " / " + zona.getCapacidad());
        for (int i = 0; i < lblTrabajadores.length; i++) {
            lblTrabajadores[i].setText(trabajadores[i].getDescripcion());
        }
        if (listas.length == 1) {
            listas[0].setListData(datos);
        } else {
            for (int r = 0; r < listas.length; r++) {
                listas[r].setListData(filtrarRuta(datos, r + 1));
            }
        }
    }

    private Paquete[] filtrarRuta(Paquete[] datos, int ruta) {
        int cuenta = 0;
        for (Paquete p : datos) {
            if (p.getRuta() == ruta) {
                cuenta++;
            }
        }
        Paquete[] resultado = new Paquete[cuenta];
        int i = 0;
        for (Paquete p : datos) {
            if (p.getRuta() == ruta) {
                resultado[i++] = p;
            }
        }
        return resultado;
    }

    public static String barra(int ocupados, int capacidad) {
        return "█".repeat(ocupados) + "░".repeat(capacidad - ocupados);
    }
}
