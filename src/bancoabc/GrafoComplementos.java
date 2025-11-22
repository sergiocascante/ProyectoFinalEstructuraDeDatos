package bancoabc;

public class GrafoComplementos {

    private String[][] relaciones;

    public GrafoComplementos() {
        relaciones = new String[][] {
            {"Depósito", "Seguros"},
            {"Retiro", "Retiro sin tarjeta"},
            {"Cambio de Divisas", "Cuenta en dólares"},
            {"Transferencia", "Notificación electrónica"},
            {"Pago de Servicios", "Débitos automáticos"},
            {"Apertura de Cuenta", "Tarjeta de débito"},
            {"Consulta de Saldo", "Banca en línea"},
            {"Otro", "Asesoría personalizada"}
        };
    }

    public String sugerencia(String tramite) {
        for (int i = 0; i < relaciones.length; i++) {
            if (relaciones[i][0].equalsIgnoreCase(tramite)) {
                return relaciones[i][1];
            }
        }
        return "No hay sugerencias disponibles";
    }
}
