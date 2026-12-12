package lab9_hilos;

public class Almacenero extends Trabajador {
    public Almacenero(String nombre, CentroLogistico centro, Zona origen, Zona destino) {
        super(nombre, centro, origen, destino);
    }

    @Override
    protected void procesar(Paquete p) throws InterruptedException {
        centro.dormir(500);
        p.cambiarEstado(Estado.ALMACENADO);
        centro.registrar(p.getCodigo() + " almacenado");
    }
}
