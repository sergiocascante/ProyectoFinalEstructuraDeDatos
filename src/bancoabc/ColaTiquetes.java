package bancoabc;

public class ColaTiquetes {

    private Nodo prim, ult;
    private int tamanoCola;

    private boolean esVacia() {
        return prim == null;
    }
    
    // Aqui se genera un nuevo ticket en cola que ingresa dentro de la prioridad o se encola.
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
    
    //Aqui se crea metodologia para desencolar directamente basado en el ticket.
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
    
    //Aqui se genera metodologia para ver cual ticket encabeza la lista que sera utilizada en el futuro.
    public Tiquete VerPrimero(){
        Tiquete id = null;
        
        if(!this.esVacia()){
            id = prim.getDatoTiquete();
        }
        return id;
    }
    
    //aqui generamos una devolucion del tamano de la cola que servira como herramientas para la asignacion de colas en el gestor en el futuro.
    public int CantidadEnFila(){
        return tamanoCola;
    }
    
}
