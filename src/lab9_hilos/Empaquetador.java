package lab9_hilos;

public class Empaquetador extends Trabajador {
    public Empaquetador(String nombre, CentroLogistico centro, Zona origen, Zona destino) {
        super(nombre, centro, origen, destino);
    }

    @Override
    protected void procesar(Paquete p) throws InterruptedException {
        p.cambiarEstado(Estado.EMPAQUETANDO);
        if (p.getPeso() <= 2) {
            centro.dormir(1000);
        } else if (p.getPeso() <= 5) {
            centro.dormir(2000);
        } else {
            centro.dormir(3000);
        }
        p.cambiarEstado(Estado.EMPAQUETADO);
        centro.registrar(p.getCodigo() + " empaquetado por " + getName());
    }
}
