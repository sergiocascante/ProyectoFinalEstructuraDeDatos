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

    
    //Agregar un nodo adicional de getter y setter para ver primero PERO el nodo,
    //que lo ocupo para el nuevo gestor de archivos guardados, para poder jalar
    //y convertir la lista en archivo salvado. y tambien un verprimeroticket para
    //jalar la info del reporte, hay que guardar ambos.

    public Nodo verPrimerNodo(){
        return prim;
    }

    public Tiquete VerPrimero() {
        return esVacia() ? null : prim.datoTiquete;
    }

    public int CantidadEnFila() {
        return tamanoCola;
    }
}
