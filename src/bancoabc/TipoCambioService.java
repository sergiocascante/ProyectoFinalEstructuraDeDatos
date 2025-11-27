package bancoabc;


//clase retornada al 21 de noviemmbre en github para revision  - Isaac
import org.jsoup.Jsoup;
import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TipoCambioService {

    // La api del ministerio de hacienda no requiere Token ni registro y la fuente es el banco central
    private static final String API_HACIENDA = "https://api.hacienda.go.cr/indicadores/tc/dolar";

    public void mostrarTipoCambio() {
        try {
            String jsonRespuesta = Jsoup.connect(API_HACIENDA)
                    .ignoreContentType(true)
                    .timeout(5000)
                    .execute()
                    .body();

            double compra = extraerValorJson(jsonRespuesta, "compra");
            double venta = extraerValorJson(jsonRespuesta, "venta");

            LocalDate hoy = LocalDate.now();
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String fechaFormateada = hoy.format(formato);

            String mensaje = String.format(
                    " %s\nTipo de cambio\nColones por EUA dólar\n\n"
                    + "Compra: ₡ %.2f\n"
                    + "Venta:   ₡ %.2f",
                    fechaFormateada, compra, venta
            );

            JOptionPane.showMessageDialog(null, mensaje, "Tipo de Cambio Costa Rica", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error al obtener datos: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double extraerValorJson(String json, String tipo) {
        Pattern pattern = Pattern.compile(
                "\"" + tipo + "\".*?\"valor\":\\s*([0-9.]+)",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }
        return 0.00;
    }

    public static void main(String[] args) {
        new TipoCambioService().mostrarTipoCambio();
    }
}
