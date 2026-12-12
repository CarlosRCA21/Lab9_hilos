package lab9_hilos;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelRepartidor extends JPanel {
    private final JLabel lblEstado = new JLabel();
    private final JLabel lblCarga = new JLabel();
    private final JLabel lblBarra = new JLabel();
    private final JLabel lblEntregados = new JLabel();

    public PanelRepartidor(Repartidor r) {
        super(new GridLayout(4, 1));
        setBorder(BorderFactory.createTitledBorder(r.getName() + " (" + r.getNombre()
                + ") - Ruta " + r.getRuta()));
        lblBarra.setFont(PanelZona.MONO);
        add(lblEstado);
        add(lblCarga);
        add(lblBarra);
        add(lblEntregados);
    }

    public void actualizar(Repartidor r) {
        int cantidad = r.getCantidad();
        lblEstado.setText("Estado: " + r.getEstado());
        lblCarga.setText("Capacidad: " + cantidad + "/" + r.getCapacidad()
                + (cantidad == r.getCapacidad() ? "  [ LLENO ]" : ""));
        lblBarra.setText(PanelZona.barra(cantidad, r.getCapacidad()));
        lblEntregados.setText("Entregados: " + r.getEntregados());
    }
}
