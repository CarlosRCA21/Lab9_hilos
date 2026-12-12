package lab9_hilos;

public class Clasificador extends Trabajador {
    public Clasificador(String nombre, CentroLogistico centro, Zona origen, Zona destino) {
        super(nombre, centro, origen, destino);
    }

    @Override
    protected void procesar(Paquete p) throws InterruptedException {
        p.cambiarEstado(Estado.CLASIFICANDO);
        centro.registrar(p.getCodigo() + " tomado por " + getName());
        centro.dormir(1500);
        p.setRuta(rutaDe(p.getCiudad()));
        p.cambiarEstado(Estado.CLASIFICADO);
        centro.registrar(p.getCodigo() + " clasificado → Ruta " + p.getRuta());
    }

    private int rutaDe(String ciudad) {
        switch (ciudad) {
            case "Barcelona Centro":
            case "Eixample":
                return 1;
            case "Gràcia":
                return 2;
            case "Sant Martí":
                return 3;
            default:
                return 4;
        }
    }
}
