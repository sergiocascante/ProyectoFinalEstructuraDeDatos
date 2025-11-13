
package bancoabc;

public class Nodo {
   private Tiquete datoTiquete;
   private Nodo siguiente;

    // Explico que cada nodo encapsula un Tiquete y referencia al siguiente (lista enlazada).
    public Nodo(Tiquete datoTiquite) {
        this.datoTiquete = datoTiquite;
    }

    public Tiquete getDatoTiquete() { return datoTiquete; }
    public void setDatoTiquete(Tiquete datoTiquite) { this.datoTiquete = datoTiquite; }

    public Nodo getSiguiente() { return siguiente; }
    public void setSiguiente(Nodo siguiente) { this.siguiente = siguiente; }

    @Override
    public String toString() {
        return "Nodo{" + "datoTiquite=" + datoTiquete + ", siguiente=" + siguiente + '}';
    }
}
