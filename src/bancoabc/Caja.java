package bancoabc;

public class Caja {
    
    
    //voy a crear la clase caja con el fin que se inicialice las colas una vez iniciada la caja, eso se hara desde el config.
    private int numeroCaja;
    private boolean statusCaja = false;
    private Tiquete ticketEnCaja;
    private char TipoCaja;
    private ColaTiquetes colaCaja = new ColaTiquetes();
    
    // establecimiento del constructor

    public Caja(int numeroCaja) {
        this.numeroCaja = numeroCaja;
    }
    
    // getters y setters

    public int getNumeroCaja() {
        return numeroCaja;
    }

    public void setNumeroCaja(int numeroCaja) {
        this.numeroCaja = numeroCaja;
    }

    public boolean IsCajaOcupada() {
        return statusCaja;
    }

    public void SetCajaOcupada(boolean statusCaja) {
        this.statusCaja = statusCaja;
    }

    public ColaTiquetes getColaCaja() {
        return colaCaja;
    }

    public void setColaCaja(ColaTiquetes colaCaja) {
        this.colaCaja = colaCaja;
    }

    public Tiquete getTicketEnCaja() {
        return ticketEnCaja;
    }

    public void setTicketEnCaja(Tiquete ticketEnCaja) {
        this.ticketEnCaja = ticketEnCaja;
    }

    public char getTipoCaja() {
        return TipoCaja;
    }

    public void setTipoCaja(char TipoCaja) {
        this.TipoCaja = TipoCaja;
    }
    
    //ahora buscando que desde la misma caja una vez asignada, se encole o se desencole en la cola asignada al ticket, entonces se crea la metodologia encolar y atendercaja.
      
    
    public void cajaEncolar(Tiquete tiqueteID){
        
        colaCaja.NuevoTicket(tiqueteID);
        if (colaCaja.CantidadEnFila()==0){
            SetCajaOcupada(true);
            setTicketEnCaja(tiqueteID);  
        }
  
    }
    
    public Tiquete atenderCaja(){
        Tiquete TiqueteEnCaja = colaCaja.DesencolarTicket();
        
        if(TiqueteEnCaja!=null){
            TiqueteEnCaja.setHoraAtendido(java.time.LocalDateTime.now());

            if(colaCaja.CantidadEnFila() == 0){
                SetCajaOcupada(false);
                setTicketEnCaja(null);
            } else {
                setTicketEnCaja(TiqueteEnCaja);
                SetCajaOcupada(true);
            }
        }
        return TiqueteEnCaja;

        
    }
    
    
}
