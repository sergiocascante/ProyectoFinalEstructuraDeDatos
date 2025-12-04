package bancoabc;

public class Caja {

    private int numeroCaja;
    private boolean statusCaja = false;
    private Tiquete ticketEnCaja;
    private char TipoCaja; // P, R, N
    private ColaTiquetes colaCaja = new ColaTiquetes();

    public Caja(int numeroCaja) {
        this.numeroCaja = numeroCaja;
    }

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

    public void cajaEncolar(Tiquete tiqueteID) {
        colaCaja.NuevoTicket(tiqueteID);

        if (!IsCajaOcupada() && colaCaja.CantidadEnFila() == 1) {
            SetCajaOcupada(true);
            setTicketEnCaja(tiqueteID);
        }
    }

    public Tiquete atenderCaja() {
        Tiquete TiqueteEnCaja = colaCaja.DesencolarTicket();
        if (TiqueteEnCaja != null) {
            //Isaac - Adicional para llamar el nuevo metodo de finalizar espera.
            TiqueteEnCaja.finalizarEspera();
            TiqueteEnCaja.setStatus(true);

            //Actualizada la metodologia de reportes, borre la antigua
             GestorArchivosSalvados gestor = new GestorArchivosSalvados();
             gestor.guardarReportes(this.getNumeroCaja(), this.getTipoCaja(), TiqueteEnCaja);

            if (colaCaja.CantidadEnFila() == 0) {
                SetCajaOcupada(false);
                setTicketEnCaja(null);
            } else {
                setTicketEnCaja(colaCaja.VerPrimero());
                SetCajaOcupada(true);
            }
        }
        return TiqueteEnCaja;
    }

}
