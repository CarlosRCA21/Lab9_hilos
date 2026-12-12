package lab9_hilos;

public abstract class Trabajador extends Thread {
    protected final CentroLogistico centro;
    private final Zona origen;
    private final Zona destino;
    private volatile Paquete actual;

    public Trabajador(String nombre, CentroLogistico centro, Zona origen, Zona destino) {
        super(nombre);
        this.centro = centro;
        this.origen = origen;
        this.destino = destino;
        setDaemon(true);
    }

    protected abstract void procesar(Paquete p) throws InterruptedException;

    @Override
    public void run() {
        try {
            while (true) {
                centro.esperarSiPausado();
                actual = origen.tomar();
                procesar(actual);
                destino.poner(actual);
                actual = null;
            }
        } catch (InterruptedException e) {
            actual = null;
        }
    }

    public String getDescripcion() {
        Paquete p = actual;
        return getName() + " → " + (p == null ? "esperando" : p.getCodigo() + " (" + p.getEstado() + ")");
    }
}
