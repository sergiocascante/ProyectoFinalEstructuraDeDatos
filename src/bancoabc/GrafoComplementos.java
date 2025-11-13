package bancoabc;

import java.util.*;

public class GrafoComplementos {

    // Yo uso un grafo dirigido simple: trámite -> lista de complementos sugeridos.
    private final Map<String, List<String>> adj = new HashMap<>();

    public GrafoComplementos() {
        // Relaciones base solicitadas
        add("Depósito", "Seguros");
        add("Retiro", "Retiro sin tarjeta");
        add("Cambio de Divisas", "Cuenta en dólares");
        add("Transferencia", "Notificación electrónica");
        add("Pago de Servicios", "Débitos automáticos");
        add("Apertura de Cuenta", "Tarjeta de débito");
        add("Consulta de Saldo", "Banca en línea");
        add("Otro", "Asesoría personalizada");
    }

    public void add(String tramite, String complemento) {
        adj.computeIfAbsent(tramite, k -> new ArrayList<>()).add(complemento);
    }

    public List<String> sugerencias(String tramite) {
        return new ArrayList<>(adj.getOrDefault(tramite, Collections.emptyList()));
    }
}
