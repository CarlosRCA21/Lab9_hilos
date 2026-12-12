package lab9_hilos;

public class Recepcion extends Thread {
    private static final String[] CLIENTES = {"Carlos López", "Ana Torres", "Luis Pérez",
        "María Gómez", "Jorge Ruiz", "Lucía Martín", "Pedro Sanz", "Elena Díaz"};
    private static final String[] CALLES = {"C/ Mallorca", "C/ Aragó", "Av. Diagonal",
        "C/ Verdi", "Rambla del Poblenou", "C/ del Mar"};
    private static final String[] CIUDADES = {"Barcelona Centro", "Eixample", "Gràcia",
        "Sant Martí", "Badalona"};

    private final CentroLogistico centro;
    private final Zona recepcion;

    public Recepcion(CentroLogistico centro, Zona recepcion) {
        super("Recepción");
        this.centro = centro;
        this.recepcion = recepcion;
        setDaemon(true);
    }

    @Override
    public void run() {
        try {
            while (true) {
                centro.dormir(500 + CentroLogistico.AZAR.nextInt(1000));
                Paquete p = new Paquete(centro.nuevoCodigo(),
                        elegir(CLIENTES),
                        elegir(CALLES) + " " + (1 + CentroLogistico.AZAR.nextInt(200)),
                        elegir(CIUDADES),
                        (5 + CentroLogistico.AZAR.nextInt(76)) / 10.0,
                        Prioridad.values()[CentroLogistico.AZAR.nextInt(Prioridad.values().length)]);
                if (recepcion.estaLlena()) {
                    centro.registrar(recepcion.getNombre() + " llena: esperando espacio");
                }
                recepcion.poner(p);
                centro.registrar(p.getCodigo() + " recibido (" + p.getPrioridad() + ")");
            }
        } catch (InterruptedException e) {
        }
    }

    private String elegir(String[] opciones) {
        return opciones[CentroLogistico.AZAR.nextInt(opciones.length)];
    }
}
