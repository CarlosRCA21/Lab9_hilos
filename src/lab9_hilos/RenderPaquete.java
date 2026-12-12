package lab9_hilos;

import java.awt.Color;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

public class RenderPaquete extends DefaultListCellRenderer {
    private static final Color NARANJA = new Color(230, 120, 0);
    private static final Color AMARILLO = new Color(170, 140, 0);
    private static final Color VERDE = new Color(0, 140, 0);

    @Override
    public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
            boolean seleccionado, boolean conFoco) {
        super.getListCellRendererComponent(lista, valor, indice, false, false);
        Paquete p = (Paquete) valor;
        setToolTipText(p.getFicha());
        switch (p.getPrioridad()) {
            case URGENTE:
                setForeground(Color.RED);
                break;
            case ALTA:
                setForeground(NARANJA);
                break;
            case NORMAL:
                setForeground(AMARILLO);
                break;
            default:
                setForeground(VERDE);
        }
        return this;
    }
}
