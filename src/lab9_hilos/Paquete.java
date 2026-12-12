package lab9_hilos;

public class Paquete {
    private final String codigo;
    private final String cliente;
    private final String direccion;
    private final String ciudad;
    private final double peso;
    private final Prioridad prioridad;
    private final long creado;
    private Estado estado = Estado.RECIBIDO;
    private int ruta;
    private int intentos;

    public Paquete(String codigo, String cliente, String direccion, String ciudad,
            double peso, Prioridad prioridad) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.peso = peso;
        this.prioridad = prioridad;
        this.creado = System.currentTimeMillis();
    }

    public synchronized void cambiarEstado(Estado nuevo) {
        if (!estado.puedePasarA(nuevo)) {
            throw new IllegalStateException(codigo + ": no se puede pasar de " + estado + " a " + nuevo);
        }
        estado = nuevo;
    }

    public synchronized Estado getEstado() {
        return estado;
    }

    public synchronized int getRuta() {
        return ruta;
    }

    public synchronized void setRuta(int ruta) {
        this.ruta = ruta;
    }

    public synchronized int sumarIntento() {
        return ++intentos;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCiudad() {
        return ciudad;
    }

    public double getPeso() {
        return peso;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public long getCreado() {
        return creado;
    }

    public synchronized String getFicha() {
        return "<html>Código: " + codigo + "<br>Cliente: " + cliente
                + "<br>Dirección: " + direccion + "<br>Ciudad: " + ciudad
                + "<br>Peso: " + peso + " kg<br>Prioridad: " + prioridad
                + "<br>Estado: " + estado + "<br>Ruta: " + (ruta == 0 ? "-" : "R0" + ruta)
                + "<br>Intentos: " + intentos + "</html>";
    }

    @Override
    public String toString() {
        return codigo + " " + prioridad;
    }
}
