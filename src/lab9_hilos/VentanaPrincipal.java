package lab9_hilos;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

public class VentanaPrincipal extends JFrame implements ActionListener {
    private CentroLogistico centro = new CentroLogistico();

    private final JButton btnIniciar = new JButton("Iniciar");
    private final JButton btnPausar = new JButton("Pausar");
    private final JButton btnReanudar = new JButton("Reanudar");
    private final JButton btnDetener = new JButton("Detener");
    private final JButton btnReiniciar = new JButton("Reiniciar");
    private final JButton btnEstadisticas = new JButton("Estadísticas");
    private final JLabel lblEstado = new JLabel();

    private final PanelZona pRecepcion = new PanelZona("RECEPCIÓN", 0, 0);
    private final PanelZona pAlmacen = new PanelZona("ALMACÉN", 1, 0);
    private final PanelZona pClasificacion = new PanelZona("CLASIFICACIÓN", CentroLogistico.NUM_CLASIFICADORES, 0);
    private final PanelZona pEmpaquetado = new PanelZona("EMPAQUETADO", CentroLogistico.NUM_EMPAQUETADORES, 0);
    private final PanelZona pExpedicion = new PanelZona("EXPEDICIÓN", 1, 4);
    private final PanelRepartidor[] pRepartidores = new PanelRepartidor[centro.getRepartidores().length];
    private final JTextArea txtRegistro = new JTextArea();
    private final Timer timer = new Timer(300, this);

    public VentanaPrincipal() {
        super("Centro Logístico");

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titulo = new JLabel("CENTRO LOGÍSTICO   ");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        norte.add(titulo);
        JButton[] botones = {btnIniciar, btnPausar, btnReanudar, btnDetener, btnReiniciar, btnEstadisticas};
        for (JButton b : botones) {
            b.addActionListener(this);
            norte.add(b);
        }
        norte.add(lblEstado);

        JPanel zonas = new JPanel(new GridLayout(1, 4, 4, 0));
        zonas.add(pRecepcion);
        zonas.add(pAlmacen);
        zonas.add(pClasificacion);
        zonas.add(pEmpaquetado);

        JPanel reparto = new JPanel(new GridLayout(1, pRepartidores.length, 4, 0));
        reparto.setBorder(BorderFactory.createTitledBorder("REPARTO"));
        for (int i = 0; i < pRepartidores.length; i++) {
            pRepartidores[i] = new PanelRepartidor(centro.getRepartidores()[i]);
            reparto.add(pRepartidores[i]);
        }

        JPanel medio = new JPanel(new GridLayout(3, 1, 0, 4));
        medio.add(zonas);
        medio.add(pExpedicion);
        medio.add(reparto);

        txtRegistro.setEditable(false);
        txtRegistro.setFont(PanelZona.MONO);
        JScrollPane scrollRegistro = new JScrollPane(txtRegistro);
        scrollRegistro.setBorder(BorderFactory.createTitledBorder("REGISTRO"));
        scrollRegistro.setPreferredSize(new Dimension(0, 170));

        JPanel raiz = new JPanel(new BorderLayout(0, 4));
        raiz.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        raiz.add(norte, BorderLayout.NORTH);
        raiz.add(medio, BorderLayout.CENTER);
        raiz.add(scrollRegistro, BorderLayout.SOUTH);
        setContentPane(raiz);

        setBotones(true, false, false, false, false, "Detenido");
        refrescar();
        timer.start();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1250, 860);
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == timer) {
            refrescar();
        } else if (origen == btnIniciar) {
            centro.iniciar();
            setBotones(false, true, false, true, true, "En marcha");
        } else if (origen == btnPausar) {
            centro.pausar();
            setBotones(false, false, true, true, true, "Pausado");
        } else if (origen == btnReanudar) {
            centro.reanudar();
            setBotones(false, true, false, true, true, "En marcha");
        } else if (origen == btnDetener) {
            centro.detener();
            setBotones(false, false, false, false, true, "Detenido");
        } else if (origen == btnReiniciar) {
            centro.detener();
            centro = new CentroLogistico();
            txtRegistro.setText("");
            centro.iniciar();
            setBotones(false, true, false, true, true, "En marcha");
        } else if (origen == btnEstadisticas) {
            JTextArea texto = new JTextArea(centro.getEstadisticas());
            texto.setFont(PanelZona.MONO);
            texto.setEditable(false);
            JOptionPane.showMessageDialog(this, texto, "Estadísticas", JOptionPane.PLAIN_MESSAGE);
        }
    }

    private void setBotones(boolean iniciar, boolean pausar, boolean reanudar,
            boolean detener, boolean reiniciar, String estado) {
        btnIniciar.setEnabled(iniciar);
        btnPausar.setEnabled(pausar);
        btnReanudar.setEnabled(reanudar);
        btnDetener.setEnabled(detener);
        btnReiniciar.setEnabled(reiniciar);
        lblEstado.setText("   Estado: " + estado);
    }

    private void refrescar() {
        pRecepcion.actualizar(centro.getRecepcion(), null);
        pAlmacen.actualizar(centro.getAlmacen(), centro.getAlmaceneros());
        pClasificacion.actualizar(centro.getClasificacion(), centro.getClasificadores());
        pEmpaquetado.actualizar(centro.getEmpaquetado(), centro.getEmpaquetadores());
        pExpedicion.actualizar(centro.getExpedicion(), centro.getDespachadores());
        for (int i = 0; i < pRepartidores.length; i++) {
            pRepartidores[i].actualizar(centro.getRepartidores()[i]);
        }
        String nuevos = centro.tomarRegistro();
        if (!nuevos.isEmpty()) {
            txtRegistro.append(nuevos);
            txtRegistro.setCaretPosition(txtRegistro.getDocument().getLength());
        }
    }
}
