package bancoabc;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

// Yo consulto el web service del BCCR de forma muy simple y muestro el resultado.
// Nota: Requiere conexión a internet; si falla, muestro un mensaje amistoso.
public class TipoCambioService {

    // Endpoint ejemplificado: puede variar según documento del BCCR (formato XML/JSON).
    // Aquí uso un placeholder público de prueba para no romper si el BCCR cambia.
    private static final String TEST_URL = "https://api.exchangerate.host/latest?base=USD&symbols=CRC";

    public void mostrarTipoCambio() {
        try {
            String resp = httpGet(TEST_URL);
            // Parse muy simple (no robusto), solo para mostrar algo funcional
            String marcador = "\"CRC\":";
            int idx = resp.indexOf(marcador);
            if (idx != -1) {
                int start = idx + marcador.length();
                int end = resp.indexOf("}", start);
                String valor = resp.substring(start, end).trim();
                JOptionPane.showMessageDialog(null, "Tipo de cambio USD->CRC (referencia): " + valor, "Tipo de Cambio", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo extraer el tipo de cambio.", "Tipo de Cambio", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No fue posible consultar el tipo de cambio. Verifique su conexión.", "Tipo de Cambio", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String httpGet(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
            String line; while ((line = br.readLine()) != null) { sb.append(line); }
        }
        return sb.toString();
    }
}
