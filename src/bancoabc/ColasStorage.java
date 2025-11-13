package bancoabc;

import java.io.*;
import java.time.LocalDateTime;

public class ColasStorage {

    // Decidí guardar las colas en un archivo de texto llamado colas.txt.
    // Así, si el sistema se apaga, puedo reconstruirlas al volver a iniciar.
    private static final String FILE = "colas.txt";

    // Este método guarda todas las colas de las cajas en el archivo.
    public void guardarColas(Caja[] cajas) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(FILE));
            if (cajas == null) return;

            for (Caja c : cajas) {
                // Recorro la cola de la caja usando mi propia lista enlazada
                Nodo nodoAux = obtenerPrimerNodo(c);
                while (nodoAux != null) {
                    Tiquete t = nodoAux.getDatoTiquete();
                    pw.println(c.getNumeroCaja() + "|" + safe(t.getNombre()) + "|" + safe(t.getId()) + "|" + t.getEdad() + "|" +
                               safe(t.getTramite()) + "|" + t.getTipo() + "|" +
                               timeStr(t.getHoraLlegada()) + "|" + timeStr(t.getHoraAtendido()));
                    nodoAux = nodoAux.getSiguiente();
                }
            }
            pw.close();
        } catch (IOException e) {
            // Prefiero no detener el sistema por un error de escritura, así que lo ignoro.
        }
    }

    // Este método carga las colas desde el archivo y las reconstruye en memoria.
    public void cargarColas(Caja[] cajas) {
        File f = new File(FILE);
        if (!f.exists() || cajas == null) return;

        try {
            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 8) continue;

                int numCaja = Integer.parseInt(parts[0]);
                String nombre = parts[1];
                String id = parts[2];
                int edad = Integer.parseInt(parts[3]);
                String tramite = parts[4];
                char tipo = parts[5].charAt(0);
                LocalDateTime llegada = parseTime(parts[6]);
                LocalDateTime atendido = parseTime(parts[7]);

                // Creo el tiquete con los datos leídos
                Tiquete t = new Tiquete(nombre, id, edad, tramite, tipo, false, atendido, llegada);
                t.setHoraLlegada(llegada);
                t.setHoraAtendido(atendido);

                // Busco la caja correspondiente y encolo el tiquete directamente
                for (Caja c : cajas) {
                    if (c.getNumeroCaja() == numCaja) {
                        c.getColaCaja().NuevoTicket(t);
                        break;
                    }
                }
            }
            br.close();
        } catch (Exception e) {
            // Si algo falla al leer, simplemente no cargo nada.
        }

        // Ajusto el estado de cada caja: si tiene cola, la marco ocupada y pongo el primero
        for (Caja c : cajas) {
            if (c.getColaCaja().CantidadEnFila() > 0 && !c.IsCajaOcupada()) {
                c.SetCajaOcupada(true);
                c.setTicketEnCaja(c.getColaCaja().VerPrimero());
            }
        }
    }

    // Métodos auxiliares para evitar errores con caracteres especiales y manejar tiempos
    private String safe(String s) { return s == null ? "" : s.replace("|", "/"); }
    private String timeStr(LocalDateTime t) { return t == null ? "null" : t.toString(); }
    private LocalDateTime parseTime(String s) { return (s == null || s.equals("null")) ? null : LocalDateTime.parse(s); }

    // Este método lo agrego para obtener el primer nodo de la cola sin usar ArrayList.
    private Nodo obtenerPrimerNodo(Caja c) {
        try {
            // Accedo al campo "prim" de ColaTiquetes para recorrer la lista enlazada
            java.lang.reflect.Field f = c.getColaCaja().getClass().getDeclaredField("prim");
            f.setAccessible(true);
            return (Nodo) f.get(c.getColaCaja());
        } catch (Exception e) {
            return null;
        }
    }
}
