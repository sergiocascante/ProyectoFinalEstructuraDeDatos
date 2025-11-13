package bancoabc;

import javax.swing.JOptionPane;

public class BancoABC {

    // Yo defino aquí los servicios auxiliares para reportes, recomendaciones y tipo de cambio
    private static ReporteService reporteos = new ReporteService();
    private static GrafoComplementos grafic = new GrafoComplementos();
    private static TipoCambioService tipoCambioSrv = new TipoCambioService();

    public static void main(String[] args) {
        // Primero hago login. Sin credenciales válidas, el sistema no abre.
        Login login = new Login();
        Usuario usuario = login.iniciarSesion();
        if (usuario == null) {
            JOptionPane.showMessageDialog(null, "Acceso denegado. Cerrando sistema.");
            return;
        }

        try {
            // Inicio el sistema: cargo config, creo cajas y reconstruyo colas si existen en disco
            Controlador sistema = new Controlador();
            sistema.iniciarSistema();

            // Muestro un mensaje inicial con el estado de configuración
            menuEstadoInicial(sistema);

            boolean salir = true;
            while (salir) {
                String opcion = seleccionarOpcionesPrincipal();
                if (opcion != null) {
                    switch (opcion) {
                        case "Solicitante Tickets":
                            menuSolicitante(sistema);
                            break;
                        case "Atiende Tickets":
                            menuAtiendeTickets(sistema, reporteos, grafic);
                            break;
                        case "Atiende Reportes":
                            menuAtiendeReportes(sistema, reporteos, grafic);
                            break;
                        case "Estado de CAU":
                            menuEstadoCAU(sistema);
                            break;
                        case "Reporte":
                            menuReportes();
                            break;
                        case "Tipo de Cambio (CAU)":
                            menuTipoCambio();
                            break;
                        case "Salir":
                            // Yo guardo el estado actual de las colas para que, si el sistema se cierra, al abrirlo siga igual.
                            sistema.guardarEstadoColas();
                            salir = false;
                            break;
                        default:
                            sistema.guardarEstadoColas();
                            salir = false;
                            break;
                    }
                } else {
                    // Si el usuario cierra el menú, también guardo el estado
                    sistema.guardarEstadoColas();
                    salir = false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error al abrir el sistema: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Yo muestro un estado inicial de bienvenida con las cajas disponibles y sus tipos
    private static void menuEstadoInicial(Controlador sistema) {
        Config config = sistema.getConfigInicial();
        StringBuilder mensajeInicio = new StringBuilder();
        mensajeInicio.append("Banco ").append(config.getNombreBanco()).append("\n\n");
        mensajeInicio.append("Cajas disponibles: ").append(config.getNumCajasAbiertas()).append("\n");
        Caja[] cajas = sistema.getCajasAbiertas();
        for (Caja c : cajas) {
            String tipoCaja = tipoCajaNombre(c.getTipoCaja());
            mensajeInicio.append("Caja - ").append(c.getNumeroCaja()).append(": ").append(tipoCaja).append("\n");
        }
        JOptionPane.showMessageDialog(null, mensajeInicio.toString(), "Bienvenido", JOptionPane.INFORMATION_MESSAGE);
    }

    // Este es el menú principal, con los mismos nombres que me mostraste en la imagen
    private static String seleccionarOpcionesPrincipal() {
        String[] opciones = {
                "Solicitante Tickets",
                "Atiende Tickets",
                "Atiende Reportes",
                "Estado de CAU",
                "Reporte",
                "Tipo de Cambio (CAU)",
                "Salir"
        };
        return (String) JOptionPane.showInputDialog(
                null,
                "Seleccione una opción",
                "Sistema de Gestión",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
    }

    // Yo defino el flujo de creación de tickets desde el menú “Solicitante Tickets”
    private static void menuSolicitante(Controlador sistema) {
        try {
            String nombre = JOptionPane.showInputDialog(null, "¿Cuál es su nombre?", "Ticket nuevo", JOptionPane.QUESTION_MESSAGE);
            if (nombre == null || nombre.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Debe ingresar el nombre, este no puede ser vacío.");
                return;
            }

            String id = JOptionPane.showInputDialog(null, "Ingrese su identificación", "Ticket nuevo", JOptionPane.QUESTION_MESSAGE);
            if (id == null || id.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "La identificación no puede estar vacía.");
                return;
            }

            String edadtxt = JOptionPane.showInputDialog(null, "¿Cuál es su edad?", "Ticket nuevo", JOptionPane.QUESTION_MESSAGE);
            if (edadtxt == null || edadtxt.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "La edad no puede estar vacía.");
                return;
            }
            int edad;
            try {
                edad = Integer.parseInt(edadtxt);
                if (edad <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(null, "La edad no es válida.");
                return;
            }

            String[] tiposTramite = {
                    "Depósito", "Retiro", "Consulta de Saldo", "Transferencia",
                    "Pago de Servicios", "Apertura de Cuenta", "Cambio de Divisas", "Otro"
            };
            String tramite = (String) JOptionPane.showInputDialog(
                    null,
                    "Seleccione un tipo de trámite",
                    "Sistema de Gestión",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    tiposTramite,
                    tiposTramite[0]
            );
            if (tramite == null) {
                return;
            }

            char tipoTramite = seleccionarTipoTicket(); // Yo pido el tipo para definir la prioridad y la caja
            if (tipoTramite == 0) return;

            Tiquete nuevoTiquete = new Tiquete(nombre, id, edad, tramite, tipoTramite, false, null, null);
            sistema.EnlazarTiqueteCaja(nuevoTiquete);

            // Muestro a qué caja fue asignado y cuántas personas tiene delante
            Caja cajaDestino = cajaAsignada(nuevoTiquete, sistema.getCajasAbiertas());
            if (cajaDestino != null) {
                int enFila = cajaDestino.getColaCaja().CantidadEnFila();
                String msg = "Caja asignada: Caja " + cajaDestino.getNumeroCaja() + " (" + tipoCajaNombre(cajaDestino.getTipoCaja()) + ")\n" +
                        "Personas delante de usted: " + (enFila - 1);
                if (!cajaDestino.IsCajaOcupada() && enFila == 1) {
                    msg += "\nYa es su turno. Por favor diríjase a la caja.";
                }
                JOptionPane.showMessageDialog(null, msg);
            } else {
                JOptionPane.showMessageDialog(null, "No hay caja disponible para el tipo seleccionado.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Se ha dado un error al generar el ticket.");
        }
    }

    // Aquí atiendo tickets manualmente, el usuario elige la caja
    private static void menuAtiendeTickets(Controlador sistema, ReporteService reportes, GrafoComplementos grafo) {
        try {
            Caja[] cajasAtender = sistema.getCajasAbiertas();
            String[] cajasopciones = new String[cajasAtender.length];
            for (int i = 0; i < cajasAtender.length; i++) {
                cajasopciones[i] = "Caja " + cajasAtender[i].getNumeroCaja() + " - " + tipoCajaNombre(cajasAtender[i].getTipoCaja());
            }
            String seleccionCaja = (String) JOptionPane.showInputDialog(
                    null,
                    "Seleccione la caja que se debe atender",
                    "Atender ticket",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    cajasopciones,
                    cajasopciones[0]
            );

            if (seleccionCaja == null) {
                JOptionPane.showMessageDialog(null, "No se seleccionó ninguna caja.");
                return;
            }

            int numCajaSel = Integer.parseInt(seleccionCaja.split(" ")[1]);
            for (Caja c : cajasAtender) {
                if (c.getNumeroCaja() == numCajaSel) {
                    Tiquete atendido = c.atenderCaja();
                    if (atendido != null) {
                        // Registro la atención en reportes
                        reportes.guardarAtencion(c.getNumeroCaja(), atendido);
                        // Muestro recomendaciones del grafo según el trámite
                        StringBuilder msg = new StringBuilder("Se ha atendido el ticket de: " + atendido.getNombre());
                        var sugerencias = grafo.sugerencias(atendido.getTramite());
                        if (!sugerencias.isEmpty()) {
                            msg.append("\n\nRecuerde ofrecer: ");
                            for (String s : sugerencias) msg.append("\n- ").append(s);
                        }
                        JOptionPane.showMessageDialog(null, msg.toString());
                    } else {
                        JOptionPane.showMessageDialog(null, "No hay tickets en la caja seleccionada.");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Se ha dado un error al atender el ticket.");
        }
    }

    // Este menú es un alias semántico del de atender (por si tu profe quiere separar flujo)
    private static void menuAtiendeReportes(Controlador sistema, ReporteService reportes, GrafoComplementos grafo) {
        // Yo reutilizo la misma acción de atender y luego invito a ver reportes
        menuAtiendeTickets(sistema, reportes, grafo);
        int opt = JOptionPane.showConfirmDialog(null, "¿Desea ver el resumen de reportes ahora?", "Reportes", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            reporteos.mostrarReportes();
        }
    }

    // Estado de “CAU”: muestro el estado actual de todas las cajas
    private static void menuEstadoCAU(Controlador sistema) {
        StringBuilder sb = new StringBuilder("Estado de Cajas\n\n");
        for (Caja c : sistema.getCajasAbiertas()) {
            sb.append("Caja ").append(c.getNumeroCaja()).append(" - ").append(tipoCajaNombre(c.getTipoCaja()))
              .append("\nEstado: ").append(c.IsCajaOcupada() ? "Ocupada" : "Libre")
              .append("\nEn cola: ").append(c.getColaCaja().CantidadEnFila()).append("\n\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString(), "Estado de Cajas", JOptionPane.INFORMATION_MESSAGE);
    }

    // Aliases del menú principal “Reporte” y “Tipo de Cambio (CAU)”
    private static void menuReportes() {
        reporteos.mostrarReportes();
    }

    private static void menuTipoCambio() {
        tipoCambioSrv.mostrarTipoCambio();
    }

    // Yo defino el tipo de ticket para las reglas: P (preferencial), R (rápida 1 trámite), N (2+ trámites)
    private static char seleccionarTipoTicket() {
        String[] tipos = {"Preferencial (P)", "Rápida (R) - 1 trámite", "Normal (N) - 2+ trámites"};
        String sel = (String) JOptionPane.showInputDialog(null, "Seleccione el tipo de ticket", "Tipo de Ticket",
                JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]);
        if (sel == null) return 0;
        if (sel.startsWith("Preferencial")) return 'P';
        if (sel.startsWith("Rápida")) return 'R';
        return 'N';
    }

    // Utilidad: encuentro la caja asignada de menor fila para mostrar al usuario su posición
    private static Caja cajaAsignada(Tiquete t, Caja[] cajas) {
        if (cajas == null) return null;
        char tipo = Character.toUpperCase(t.getTipo());
        Caja menor = null; int min = Integer.MAX_VALUE;
        for (Caja c : cajas) {
            if (c.getTipoCaja() == tipo) {
                int enCola = c.getColaCaja().CantidadEnFila();
                if (enCola < min) { min = enCola; menor = c; }
            }
        }
        return menor;
    }

    // Para convertir el tipo de caja a un nombre amigable
    private static String tipoCajaNombre(char t) {
        switch (Character.toUpperCase(t)) {
            case 'P': return "Preferencial";
            case 'R': return "Rapida";
            case 'N': return "Normal";
            default:  return "No Valido";
        }
    }
}
