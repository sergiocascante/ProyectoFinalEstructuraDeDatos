package bancoabc;

import java.io.*;
import java.time.Duration;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;

public class ReporteService {

    private static final String FILE = "reportes.txt";

    // Este método guarda cada atención de tiquete en un archivo de texto.
    public void guardarAtencion(int numeroCaja, Tiquete t) {
        if (t == null) return;
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(FILE, true));
            pw.println(numeroCaja + "|" + safe(t.getNombre()) + "|" + safe(t.getId()) + "|" + t.getEdad() + "|" +
                       safe(t.getTramite()) + "|" + t.getTipo() + "|" +
                       timeStr(t.getHoraLlegada()) + "|" + timeStr(t.getHoraAtendido()));
            pw.close();
        } catch (IOException e) {
            // Prefiero no detener el sistema si falla la escritura.
        }
    }

    public void mostrarReportes() {
        File f = new File(FILE);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(null, "No hay datos de reportes aún.");
            return;
        }

        int[] atendidosPorCaja = new int[50]; // supongo máximo 50 cajas
        long[] tiempoTotalPorCaja = new long[50];
        int[] cantidadPorCaja = new int[50];
        int totalClientes = 0;

        try {
            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length < 8) continue;

                int caja = Integer.parseInt(p[0]);
                LocalDateTime llegada = parseTime(p[6]);
                LocalDateTime atendido = parseTime(p[7]);

                if (llegada != null && atendido != null) {
                    long ms = Duration.between(llegada, atendido).toMillis();
                    atendidosPorCaja[caja]++; // sumo un cliente atendido en esa caja
                    tiempoTotalPorCaja[caja] += ms; // acumulo tiempo
                    cantidadPorCaja[caja]++; // cuento cuántos tiempos tengo
                    totalClientes++;
                }
            }
            br.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error leyendo reportes.");
            return;
        }

        // Determino la caja con más clientes
        int cajaMas = -1;
        int maxClientes = -1;
        for (int i = 0; i < atendidosPorCaja.length; i++) {
            if (atendidosPorCaja[i] > maxClientes) {
                maxClientes = atendidosPorCaja[i];
                cajaMas = i;
            }
        }

        // Construyo el reporte
        StringBuilder sb = new StringBuilder();
        sb.append("Reporte de atención\n\n");
        sb.append("Total de clientes atendidos: ").append(totalClientes).append("\n");
        if (cajaMas != -1) {
            sb.append("Caja con mayor cantidad de clientes: Caja ").append(cajaMas).append(" (").append(maxClientes).append(")\n");
        }

        long sumaGeneral = 0;
        int cantidadGeneral = 0;
        for (int i = 0; i < atendidosPorCaja.length; i++) {
            if (cantidadPorCaja[i] > 0) {
                long promedio = tiempoTotalPorCaja[i] / cantidadPorCaja[i];
                sb.append("Promedio de atención Caja ").append(i).append(": ").append(msToHuman(promedio)).append("\n");
                sumaGeneral += tiempoTotalPorCaja[i];
                cantidadGeneral += cantidadPorCaja[i];
            }
        }

        if (cantidadGeneral > 0) {
            long promedioGeneral = sumaGeneral / cantidadGeneral;
            sb.append("Promedio general de atención: ").append(msToHuman(promedioGeneral)).append("\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString(), "Reportes", JOptionPane.INFORMATION_MESSAGE);
    }

    // Métodos auxiliares
    private String safe(String s) { return s == null ? "" : s.replace("|", "/"); }
    private String timeStr(LocalDateTime t) { return t == null ? "null" : t.toString(); }
    private LocalDateTime parseTime(String s) { return (s == null || s.equals("null")) ? null : LocalDateTime.parse(s); }

    private String msToHuman(long ms) {
        long sec = ms / 1000;
        long min = sec / 60;
        long remSec = sec % 60;
        return min + " min " + remSec + " s";
    }
}
