package lab9_hilos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class CentroLogistico {
    public static final Random AZAR = new Random();
    public static final int NUM_CLASIFICADORES = 3;
    public static final int NUM_EMPAQUETADORES = 2;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Zona recepcion = new Zona("Recepción", 10);
    private final Zona almacen = new Zona("Almacén", 20);
    private final Zona clasificacion = new Zona("Clasificación", 10);
    private final Zona empaquetado = new Zona("Empaquetado", 8);
    private final Zona expedicion = new Zona("Expedición", 15);
    private final ListaEnlazada<Paquete> entregados = new ListaEnlazada<>();
    private final ListaEnlazada<Paquete> devueltos = new ListaEnlazada<>();

    private final Trabajador[] almaceneros = {new Almacenero("Almacenero-1", this, recepcion, almacen)};
    private final Trabajador[] clasificadores = new Trabajador[NUM_CLASIFICADORES];
    private final Trabajador[] empaquetadores = new Trabajador[NUM_EMPAQUETADORES];
    private final Trabajador[] despachadores = {new Despachador("Despachador-1", this, empaquetado, expedicion)};
    private final Repartidor[] repartidores = {
        new Repartidor(1, "Ana", 5, 1, this, expedicion),
        new Repartidor(2, "Luis", 4, 2, this, expedicion),
        new Repartidor(3, "Marta", 6, 3, this, expedicion),
        new Repartidor(4, "Jorge", 5, 4, this, expedicion)};
    private final ListaEnlazada<Thread> hilos = new ListaEnlazada<>();

    private final StringBuilder registro = new StringBuilder();
    private boolean pausado;
    private int generados;
    private long sumaTiempos;

    public CentroLogistico() {
        for (int i = 0; i < NUM_CLASIFICADORES; i++) {
            clasificadores[i] = new Clasificador("Clasificador-" + (i + 1), this, almacen, clasificacion);
        }
        for (int i = 0; i < NUM_EMPAQUETADORES; i++) {
            empaquetadores[i] = new Empaquetador("Empaquetador-" + (i + 1), this, clasificacion, empaquetado);
        }
        hilos.agregar(new Recepcion(this, recepcion));
        agregarHilos(almaceneros);
        agregarHilos(clasificadores);
        agregarHilos(empaquetadores);
        agregarHilos(despachadores);
        agregarHilos(repartidores);
    }

    private void agregarHilos(Thread[] grupo) {
        for (Thread h : grupo) {
            hilos.agregar(h);
        }
    }

    public void iniciar() {
        for (Thread h : hilos) {
            h.start();
        }
        registrar("Simulación iniciada");
    }

    public void detener() {
        for (Thread h : hilos) {
            h.interrupt();
        }
        registrar("Simulación detenida");
    }

    public synchronized void pausar() {
        pausado = true;
        registrar("Simulación pausada");
    }

    public synchronized void reanudar() {
        pausado = false;
        notifyAll();
        registrar("Simulación reanudada");
    }

    public synchronized void esperarSiPausado() throws InterruptedException {
        while (pausado) {
            wait();
        }
    }

    public void dormir(long ms) throws InterruptedException {
        esperarSiPausado();
        Thread.sleep(ms);
        esperarSiPausado();
    }

    public synchronized void registrar(String texto) {
        registro.append(LocalTime.now().format(HORA)).append(" | ").append(texto).append('\n');
    }

    public synchronized String tomarRegistro() {
        String texto = registro.toString();
        registro.setLength(0);
        return texto;
    }

    public synchronized String nuevoCodigo() {
        generados++;
        return String.format("PKG-%03d", generados);
    }

    public synchronized void registrarEntrega(Paquete p) {
        entregados.agregar(p);
        sumaTiempos += System.currentTimeMillis() - p.getCreado();
        registrar(p.getCodigo() + " entregado");
    }

    public synchronized void registrarDevolucion(Paquete p) {
        devueltos.agregar(p);
        registrar(p.getCodigo() + " → DEVUELTO (3 intentos fallidos)");
    }

    public synchronized String getEstadisticas() {
        int entregadosTotal = entregados.tamano();
        int devueltosTotal = devueltos.tamano();
        int pendientes = recepcion.cantidad();
        double promedio = entregadosTotal == 0 ? 0 : sumaTiempos / 1000.0 / entregadosTotal;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Paquetes generados: %8d%n", generados));
        sb.append(String.format("Entregados:         %8d%n", entregadosTotal));
        sb.append(String.format("Devueltos:          %8d%n", devueltosTotal));
        sb.append(String.format("En proceso:         %8d%n", generados - entregadosTotal - devueltosTotal - pendientes));
        sb.append(String.format("Pendientes:         %8d%n%n", pendientes));
        sb.append(String.format("Tiempo promedio:  %8.1f s%n%n", promedio));
        for (Repartidor r : repartidores) {
            sb.append(String.format("%-20s%8d%n", r.getName() + ":", r.getEntregados()));
        }
        return sb.toString();
    }

    public Zona getRecepcion() {
        return recepcion;
    }

    public Zona getAlmacen() {
        return almacen;
    }

    public Zona getClasificacion() {
        return clasificacion;
    }

    public Zona getEmpaquetado() {
        return empaquetado;
    }

    public Zona getExpedicion() {
        return expedicion;
    }

    public Trabajador[] getAlmaceneros() {
        return almaceneros;
    }

    public Trabajador[] getClasificadores() {
        return clasificadores;
    }

    public Trabajador[] getEmpaquetadores() {
        return empaquetadores;
    }

    public Trabajador[] getDespachadores() {
        return despachadores;
    }

    public Repartidor[] getRepartidores() {
        return repartidores;
    }
}
