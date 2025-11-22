package bancoabc;

public class ColaTiquetes {

    private static class Nodo {

        private Tiquete datoTiquete;
        private Nodo siguiente;

        public Nodo(Tiquete datoTiquete) {
            this.datoTiquete = datoTiquete;
        }
    }

    private Nodo prim, ult;
    private int tamanoCola;

    private boolean esVacia() {
        return prim == null;
    }

    public void NuevoTicket(Tiquete nuevoTiquete) {
        Nodo n = new Nodo(nuevoTiquete);
        if (esVacia()) {
            prim = ult = n;
        } else {
            ult.siguiente = n;
            ult = n;
        }
        tamanoCola++;
    }

    public Tiquete DesencolarTicket() {
        if (esVacia()) {
            return null;
        }
        Tiquete id = prim.datoTiquete;
        prim = prim == ult ? (ult = null) : prim.siguiente;
        tamanoCola--;
        return id;
    }

    public Tiquete VerPrimero() {
        return esVacia() ? null : prim.datoTiquete;
    }

    public int CantidadEnFila() {
        return tamanoCola;
    }
}
