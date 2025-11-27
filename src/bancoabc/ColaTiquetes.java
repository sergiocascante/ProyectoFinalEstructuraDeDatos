package bancoabc;

public class ColaTiquetes {

    //Se utiliza la clase implementada de control de nodos para jalar todas las funciones internas desde esta funcion.
    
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
            ult.setSiguiente(n);
            ult = n;
        }
        tamanoCola++;
    }

    public Tiquete DesencolarTicket() {
        if (esVacia()) {
            return null;
        }
        Tiquete id = prim.getDatoTiquete();
        prim = prim == ult ? (ult = null) : prim.getSiguiente();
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
        return esVacia() ? null : 
        prim.getDatoTiquete();
    }

    public int CantidadEnFila() {
        return tamanoCola;
    }
}
