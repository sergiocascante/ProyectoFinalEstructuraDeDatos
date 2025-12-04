
package bancoabc;

public class EstadisticasCaja {
    private int numeroCaja;
    private int clientesAtendidos;
    private double tiempoTotal;
    private double tiempoPromedio;

    public EstadisticasCaja(int numeroCaja) {
        this.numeroCaja = numeroCaja;
        this.clientesAtendidos = 0;
        this.tiempoTotal = 0.0;
        this.tiempoPromedio = 0.0;
    }

    public void agregarCliente(double tiempoAtencion) {
        this.clientesAtendidos++;
        this.tiempoTotal += tiempoAtencion;
        this.tiempoPromedio = this.tiempoTotal / this.clientesAtendidos;
    }

    // getters y setters
    public int getNumeroCaja() {
        return numeroCaja;
    }

    public int getClientesAtendidos() {
        return clientesAtendidos;
    }

    public double getTiempoTotal() {
        return tiempoTotal;
    }


    public double getTiempoPromedio() {
        return tiempoPromedio;
    }


    public void setClientesAtendidos(int clientesAtendidos) {
        this.clientesAtendidos = clientesAtendidos;
    }

    public void setTiempoTotal(double tiempoTotal) {
        this.tiempoTotal = tiempoTotal;
    }

    public void setTiempoPromedio(double tiempoPromedio) {
        this.tiempoPromedio = tiempoPromedio;
    }
}
