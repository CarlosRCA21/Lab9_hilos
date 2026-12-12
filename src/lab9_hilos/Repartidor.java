package lab9_hilos;

public class Repartidor extends Thread {
    private static final int MAX_INTENTOS = 3;
    private static final long ESPERA_CARGA = 4000;
    private static final double PROB_AUSENTE = 0.25;

    private final String nombre;
    private final int capacidad;
    private final int ruta;
    private final CentroLogistico centro;
    private final Zona expedicion;
    private final ListaEnlazada<Paquete> carga = new ListaEnlazada<>();
    private volatile EstadoRepartidor estado = EstadoRepartidor.DISPONIBLE;
    private volatile int entregados;

    public Repartidor(int id, String nombre, int capacidad, int ruta,
            CentroLogistico centro, Zona expedicion) {
        super("Repartidor-" + id);
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.ruta = ruta;
        this.centro = centro;
        this.expedicion = expedicion;
        setDaemon(true);
    }

    @Override
    public void run() {
        try {
            while (true) {
                centro.esperarSiPausado();
                estado = EstadoRepartidor.DISPONIBLE;
                if (getCantidad() == 0) {
                    cargar(expedicion.tomar(ruta, 0));
                }
                estado = EstadoRepartidor.CARGANDO;
                while (getCantidad() < capacidad) {
                    Paquete p = expedicion.tomar(ruta, ESPERA_CARGA);
                    if (p == null) {
                        break;
                    }
                    cargar(p);
                }
                salir();
                entregar();
                estado = EstadoRepartidor.REGRESANDO;
                centro.dormir(1500);
            }
        } catch (InterruptedException e) {
            estado = EstadoRepartidor.FUERA_DE_SERVICIO;
        }
    }

    private void salir() throws InterruptedException {
        centro.esperarSiPausado();
        estado = EstadoRepartidor.EN_RUTA;
        for (Paquete p : carga) {
            p.cambiarEstado(Estado.EN_REPARTO);
        }
        centro.registrar(getName() + " sale a Ruta " + ruta + " con "
                + getCantidad() + "/" + capacidad + " paquetes");
        centro.dormir(2000);
    }

    private void entregar() throws InterruptedException {
        estado = EstadoRepartidor.ENTREGANDO;
        int i = 0;
        while (i < getCantidad()) {
            Paquete p = carga.obtener(i);
            centro.dormir(1000);
            int intento = p.sumarIntento();
            if (CentroLogistico.AZAR.nextDouble() >= PROB_AUSENTE) {
                p.cambiarEstado(Estado.ENTREGADO);
                descargar(i);
                entregados++;
                centro.registrarEntrega(p);
            } else if (intento >= MAX_INTENTOS) {
                p.cambiarEstado(Estado.DEVUELTO);
                descargar(i);
                centro.registrarDevolucion(p);
            } else {
                p.cambiarEstado(Estado.NUEVO_INTENTO);
                centro.registrar(p.getCodigo() + " intento " + intento + " → cliente ausente");
                i++;
            }
        }
    }

    private void cargar(Paquete p) {
        synchronized (carga) {
            carga.agregar(p);
        }
        centro.registrar(p.getCodigo() + " asignado a " + getName());
    }

    private void descargar(int indice) {
        synchronized (carga) {
            carga.eliminarEn(indice);
        }
    }

    public int getCantidad() {
        synchronized (carga) {
            return carga.tamano();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getRuta() {
        return ruta;
    }

    public EstadoRepartidor getEstado() {
        return estado;
    }

    public int getEntregados() {
        return entregados;
    }
}
