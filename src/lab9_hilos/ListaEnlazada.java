package lab9_hilos;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class ListaEnlazada<T> implements Iterable<T> {
    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamano;

    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            cola.setSiguiente(nuevo);
        }
        cola = nuevo;
        tamano++;
    }

    public T obtener(int indice) {
        validar(indice);
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    public int buscar(T dato) {
        int i = 0;
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.getSiguiente()) {
            if (actual.getDato().equals(dato)) {
                return i;
            }
            i++;
        }
        return -1;
    }

    public T eliminarEn(int indice) {
        validar(indice);
        Nodo<T> borrado;
        if (indice == 0) {
            borrado = cabeza;
            cabeza = cabeza.getSiguiente();
            if (cabeza == null) {
                cola = null;
            }
        } else {
            Nodo<T> anterior = cabeza;
            for (int i = 0; i < indice - 1; i++) {
                anterior = anterior.getSiguiente();
            }
            borrado = anterior.getSiguiente();
            anterior.setSiguiente(borrado.getSiguiente());
            if (borrado == cola) {
                cola = anterior;
            }
        }
        tamano--;
        return borrado.getDato();
    }

    public boolean eliminar(T dato) {
        int indice = buscar(dato);
        if (indice == -1) {
            return false;
        }
        eliminarEn(indice);
        return true;
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    private void validar(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Indice " + indice + " fuera de rango");
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterador();
    }

    private class Iterador implements Iterator<T> {
        private Nodo<T> actual = cabeza;

        @Override
        public boolean hasNext() {
            return actual != null;
        }

        @Override
        public T next() {
            if (actual == null) {
                throw new NoSuchElementException();
            }
            T dato = actual.getDato();
            actual = actual.getSiguiente();
            return dato;
        }
    }
}
