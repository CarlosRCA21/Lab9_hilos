package lab9_hilos;

public class Despachador extends Trabajador {
    public Despachador(String nombre, CentroLogistico centro, Zona origen, Zona destino) {
        super(nombre, centro, origen, destino);
    }

    @Override
    protected void procesar(Paquete p) throws InterruptedException {
        centro.dormir(500);
        p.cambiarEstado(Estado.EN_EXPEDICION);
        centro.registrar(p.getCodigo() + " en expedición, Ruta " + p.getRuta());
    }
}
