package bancoabc;

import java.io.*;
import java.time.LocalDateTime;

public class ColasStorage {

    private static final String FILE = "colas.txt";

    public void guardarColas(Caja[] cajas) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(FILE));
            if (cajas == null) {
                return;
            }

            for (Caja c : cajas) {

                Nodo nodoAux = obtenerPrimerNodo(c);
                while (nodoAux != null) {
                    Tiquete t = nodoAux.getDatoTiquete();
                    pw.println(c.getNumeroCaja() + "|" + safe(t.getNombre()) + "|" + safe(t.getId()) + "|" + t.getEdad() + "|"
                            + safe(t.getTramite()) + "|" + t.getTipo() + "|"
                            + timeStr(t.getHoraLlegada()) + "|" + timeStr(t.getHoraAtendido()));
                    nodoAux = nodoAux.getSiguiente();
                }
            }
            pw.close();
        } catch (IOException e) {

        }
    }

    public void cargarColas(Caja[] cajas) {
        File f = new File(FILE);
        if (!f.exists() || cajas == null) {
            return;
        }

        try {
            BufferedReader br = new BufferedReader(new FileReader(f));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 8) {
                    continue;
                }

                int numCaja = Integer.parseInt(parts[0]);
                String nombre = parts[1];
                String id = parts[2];
                int edad = Integer.parseInt(parts[3]);
                String tramite = parts[4];
                char tipo = parts[5].charAt(0);
                LocalDateTime llegada = parseTime(parts[6]);
                LocalDateTime atendido = parseTime(parts[7]);

                Tiquete t = new Tiquete(nombre, id, edad, tramite, tipo, false, atendido, llegada);
                t.setHoraLlegada(llegada);
                t.setHoraAtendido(atendido);

                for (Caja c : cajas) {
                    if (c.getNumeroCaja() == numCaja) {
                        c.getColaCaja().NuevoTicket(t);
                        break;
                    }
                }
            }
            br.close();
        } catch (Exception e) {
        }

        for (Caja c : cajas) {
            if (c.getColaCaja().CantidadEnFila() > 0 && !c.IsCajaOcupada()) {
                c.SetCajaOcupada(true);
                c.setTicketEnCaja(c.getColaCaja().VerPrimero());
            }
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("|", "/");
    }

    private String timeStr(LocalDateTime t) {
        return t == null ? "null" : t.toString();
    }

    private LocalDateTime parseTime(String s) {
        return (s == null || s.equals("null")) ? null : LocalDateTime.parse(s);
    }

    //Agregar un nodo adicional de getter y setter para ver primero PERO el nodo,
    //que lo ocupo para el nuevo gestor de archivos guardados, para poder jalar
    //y convertir la lista en archivo salvado.

    private Nodo obtenerPrimerNodo(Caja c) {
        try {
            java.lang.reflect.Field f = c.getColaCaja().getClass().getDeclaredField("prim");
            f.setAccessible(true);
            return (Nodo) f.get(c.getColaCaja());
        } catch (Exception e) {
            return null;
        }
    }
}
