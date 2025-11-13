package bancoabc;

import java.util.ArrayList;
import java.util.List;

public class ColaTiquetes {

    private Nodo prim, ult;
    private int tamanoCola;

    private boolean esVacia() { return prim == null; }

    // Encola un nuevo tiquete al final de la cola.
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

    // Desencola el primer tiquete (FIFO).
    public Tiquete DesencolarTicket(){
        Tiquete id = null;
        if(!this.esVacia()){
            id = prim.getDatoTiquete();
            if (prim == ult){
                prim=ult=null;
            } else {
              prim = prim.getSiguiente();
            }
            tamanoCola--;
        }
        return id;
    }

    // Consulta no destructiva del primer elemento.
    public Tiquete VerPrimero(){
        Tiquete id = null;
        if(!this.esVacia()){
            id = prim.getDatoTiquete();
        }
        return id;
    }

    public int CantidadEnFila(){ return tamanoCola; }

    // Agrego utilidades para persistencia sin romper tu lógica original.

    // Exporto la cola a una lista (no destruye la cola).
    public List<Tiquete> toList() {
        List<Tiquete> list = new ArrayList<>();
        Nodo aux = prim;
        while (aux != null) {
            list.add(aux.getDatoTiquete());
            aux = aux.getSiguiente();
        }
        return list;
    }

    // Relleno la cola desde una lista (vacía primero para evitar inconsistencias).
    public void loadFromList(List<Tiquete> tickets) {
        prim = ult = null;
        tamanoCola = 0;
        if (tickets == null) return;
        for (Tiquete t : tickets) {
            NuevoTicket(t);
        }
    }
}
