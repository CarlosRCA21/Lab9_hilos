package lab9_hilos;

public class Zona {
    private final String nombre;
    private final int capacidad;
    private final ListaEnlazada<Paquete> paquetes = new ListaEnlazada<>();

    public Zona(String nombre, int capacidad) {
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    public synchronized void poner(Paquete p) throws InterruptedException {
        while (paquetes.tamano() >= capacidad) {
            wait();
        }
        paquetes.agregar(p);
        notifyAll();
    }

    public synchronized Paquete tomar() throws InterruptedException {
        return tomar(0, 0);
    }

    public synchronized Paquete tomar(int ruta, long espera) throws InterruptedException {
        long limite = System.currentTimeMillis() + espera;
        int indice = buscarMejor(ruta);
        while (indice == -1) {
            if (espera == 0) {
                wait();
            } else {
                long restante = limite - System.currentTimeMillis();
                if (restante <= 0) {
                    return null;
                }
                wait(restante);
            }
            indice = buscarMejor(ruta);
        }
        Paquete p = paquetes.eliminarEn(indice);
        notifyAll();
        return p;
    }

    private int buscarMejor(int ruta) {
        int mejor = -1;
        Prioridad mejorPrioridad = null;
        int i = 0;
        for (Paquete p : paquetes) {
            if ((ruta == 0 || p.getRuta() == ruta)
                    && (mejor == -1 || p.getPrioridad().ordinal() < mejorPrioridad.ordinal())) {
                mejor = i;
                mejorPrioridad = p.getPrioridad();
            }
            i++;
        }
        return mejor;
    }

    public synchronized Paquete[] copia() {
        Paquete[] copia = new Paquete[paquetes.tamano()];
        int i = 0;
        for (Paquete p : paquetes) {
            copia[i++] = p;
        }
        return copia;
    }

    public synchronized int cantidad() {
        return paquetes.tamano();
    }

    public synchronized boolean estaLlena() {
        return paquetes.tamano() >= capacidad;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }
}
