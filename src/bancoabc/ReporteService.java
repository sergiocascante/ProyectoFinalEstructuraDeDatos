package bancoabc;

import java.io.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import javax.swing.JOptionPane;

public class ReporteService {

    private static final String FILE = "reportes.txt";

    // Almaceno cada atención de tiquete con caja y tiempos.
    public void guardarAtencion(int numeroCaja, Tiquete t) {
        if (t == null) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE, true))) {
            pw.println(numeroCaja + "|" + safe(t.getNombre()) + "|" + safe(t.getId()) + "|" + t.getEdad() + "|" +
                       safe(t.getTramite()) + "|" + t.getTipo() + "|" +
                       timeStr(t.getHoraLlegada()) + "|" + timeStr(t.getHoraAtendido()));
        } catch (IOException e) {
            
        }
    }

    public void mostrarReportes() {
        File f = new File(FILE);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(null, "No hay datos de reportes aún.");
            return;
        }

        Map<Integer, Integer> atendidosPorCaja = new HashMap<>();
        Map<Integer, List<Long>> tiemposPorCaja = new HashMap<>();
        int total = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length < 8) continue;
                int caja = Integer.parseInt(p[0]);
                LocalDateTime llegada = parseTime(p[6]);
                LocalDateTime atendido = parseTime(p[7]);
                if (llegada != null && atendido != null) {
                    long ms = Duration.between(llegada, atendido).toMillis();
                    atendidosPorCaja.put(caja, atendidosPorCaja.getOrDefault(caja, 0) + 1);
                    tiemposPorCaja.computeIfAbsent(caja, k -> new ArrayList<>()).add(ms);
                    total++;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error leyendo reportes.");
            return;
        }

        // Caja con más clientes
        int cajaMas = -1, max = -1;
        for (Map.Entry<Integer, Integer> e : atendidosPorCaja.entrySet()) {
            if (e.getValue() > max) { max = e.getValue(); cajaMas = e.getKey(); }
        }

        // Promedios por caja y global
        StringBuilder sb = new StringBuilder();
        sb.append("Reporte de atención\n\n");
        sb.append("Total de clientes atendidos: ").append(total).append("\n");
        if (cajaMas != -1) sb.append("Caja con mayor cantidad de clientes: Caja ").append(cajaMas).append(" (").append(max).append(")\n");

        long sumAll = 0; int countAll = 0;
        for (Map.Entry<Integer, List<Long>> e : tiemposPorCaja.entrySet()) {
            long sum = 0; for (long v : e.getValue()) sum += v;
            long prom = e.getValue().isEmpty() ? 0 : sum / e.getValue().size();
            sb.append("Promedio de atención Caja ").append(e.getKey()).append(": ").append(msToHuman(prom)).append("\n");
            sumAll += sum; countAll += e.getValue().size();
        }
        if (countAll > 0) sb.append("Promedio general de atención: ").append(msToHuman(sumAll / countAll)).append("\n");

        JOptionPane.showMessageDialog(null, sb.toString(), "Reportes", JOptionPane.INFORMATION_MESSAGE);
    }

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
