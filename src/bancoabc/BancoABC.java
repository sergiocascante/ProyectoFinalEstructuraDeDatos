package bancoabc;

import javax.swing.JOptionPane;

public class BancoABC {

    private static ReporteService reporteos = new ReporteService();
    private static TipoCambioService tipoCambioSrv = new TipoCambioService();

    public static void main(String[] args) {
        Login login = new Login();
        Usuario usuario = login.iniciarSesion();
        if (usuario == null) {
            JOptionPane.showMessageDialog(null, "Acceso denegado. Cerrando sistema.");
            return;
        }

        try {
            Controlador sistema = new Controlador();
            sistema.iniciarSistema();

            // Agregar shutdown hook para guardar siempre al cerrar -- Esto lo busque por ni idea que existia, se usa para cerrar seguro.
            
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    sistema.cerrarSistema();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }));

            mostrarEstadoInicial(sistema);

            // implementacion de menu || hay que agregar subprocesos para atender tickets, solicitarlos, atender reportes, las cajas y el tema de tipo cambio.
            boolean salir = true;
            while (salir) {
                String opcion = seleccionarOpcionesPrincipal();
                if (opcion != null) {
                    switch (opcion) {
                        case "Solicitante Tickets":
                            menuSolicitante(sistema); // Implementado sistema de tiquetes, se generan a las cajas que generan una cola cada uno desde el controlador.
                            break;
                        case "Atiende Tickets":
                            menuAtiendeTickets(sistema); // Igualmente implementado, se liga a la caja, que se liga a la cola, la caja verifica el estado de ocupacion tambien.
                            //Importante> Creo que no se salva el status de la caja en atencion cuando salvamos la cola, eso hay que revisarlo.
                            break;
                        case "Atiende Reportes":
                            menuAtiendeReportes(sistema);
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
                            guardarEstadoActual(sistema);
                            salir = false;
                            break;
                        default:
                            guardarEstadoActual(sistema);
                            salir = false;
                            break;
                    }
                } else {
                    guardarEstadoActual(sistema);
                    salir = false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Error al abrir el sistema: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    //Implementado para ver cual es el estado de las cajas y la info basica de ocupacion, creo que ya aqui estamos bien.
    private static void mostrarEstadoInicial(Controlador sistema) {
        Config config = sistema.getConfigInicial();
        StringBuilder sb = new StringBuilder();
        sb.append("Banco ").append(config.getNombreBanco()).append("\n\n");
        sb.append("Cajas disponibles: ").append(config.getNumCajasAbiertas()).append("\n");
        Caja[] cajas = sistema.getCajasAbiertas();
        for (int i = 0; i < cajas.length; i++) {
            Caja c = cajas[i];
            sb.append("Caja - ").append(c.getNumeroCaja())
                    .append(": ").append(tipoCajaNombre(c.getTipoCaja()))
                    .append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString(), "Bienvenido", JOptionPane.INFORMATION_MESSAGE);
    }

    //menu desplegable para opcion de tramites -- Aqui hay que modificar la clase para el tema de que acepte guardar en 2 tramites las cosas que se hicieron en el ticket.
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
                if (edad <= 15) {//Entiendo que la edad no puede ser mayor de 0, pero por lo general el minimo de edad son 16 años
                    JOptionPane.showMessageDialog(null, "La edad no es válida.");
                    return;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(null, "La edad no es válida.");
                return;
            }

            String[] opcionesTramites = {"Uno", "Dos o más"};
            String cantTramites = (String) JOptionPane.showInputDialog(
                    null,
                    "¿Cuántos trámites desea realizar?",
                    "Ticket nuevo",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcionesTramites,
                    opcionesTramites[0]
            );
            if (cantTramites == null) {
                return;
            }

            int discapacidadOpt = JOptionPane.showConfirmDialog(
                    null,
                    "¿Presenta alguna discapacidad?",
                    "Ticket nuevo",
                    JOptionPane.YES_NO_OPTION
            );
            boolean discapacidad = (discapacidadOpt == JOptionPane.YES_OPTION);

            char tipoTramite;
            if (discapacidad) {
                tipoTramite = 'P'; // Preferencial
            } else if (cantTramites.equals("Uno")) {
                tipoTramite = 'R'; // Rápida
            } else {
                tipoTramite = 'N'; // Normal
            }

            String[] tiposTramite = {
                "Depósito", "Retiro", "Consulta de Saldo", "Transferencia",
                "Pago de Servicios", "Apertura de Cuenta", "Cambio de Divisas", "Otro"
            };

            String tramite = "";

            if (cantTramites.equals("Uno")) {
                tramite = (String) JOptionPane.showInputDialog(
                        null, "Seleccione un tipo de trámite", "Sistema de Gestión",
                        JOptionPane.QUESTION_MESSAGE, null, tiposTramite, tiposTramite[0]
                );
                if (tramite == null) {
                    return;
                }
            } else {
                boolean continuarAgregando = true;
                while (continuarAgregando) {
                    String seleccion = (String) JOptionPane.showInputDialog(
                            null,
                            "Seleccione un trámite para agregar:\n(Lleva acumulado: " + tramite + ")",
                            "Selección Múltiple",
                            JOptionPane.QUESTION_MESSAGE, null, tiposTramite, tiposTramite[0]
                    );

                    if (seleccion == null) {
                        return;
                    }

                    if (tramite.equals("")) {
                        tramite = seleccion;
                    } else {
                        tramite = tramite + " - " + seleccion;
                    }

                    int respuesta = JOptionPane.showConfirmDialog(null,
                            "Trámites actuales: " + tramite + "\n¿Desea agregar otro trámite?",
                            "Confirmar", JOptionPane.YES_NO_OPTION);

                    if (respuesta != JOptionPane.YES_OPTION) {
                        continuarAgregando = false;
                    }
                }
            }

            Tiquete nuevoTiquete = new Tiquete(nombre, id, edad, tramite, tipoTramite, false, null, null);
            sistema.EnlazarTiqueteCaja(nuevoTiquete);

            Caja cajaDestino = cajaAsignada(nuevoTiquete, sistema.getCajasAbiertas());
            if (cajaDestino != null) {
                int enFila = cajaDestino.getColaCaja().CantidadEnFila();

                String msg = "Tiquete generado exitosamente.\n"
                        + "Trámites solicitados: " + tramite + "\n"
                        + "Caja asignada: Caja " + cajaDestino.getNumeroCaja() + " (" + tipoCajaNombre(cajaDestino.getTipoCaja()) + ")\n"
                        + "Personas delante de usted: " + (enFila - 1);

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

    private static void menuAtiendeTickets(Controlador sistema) {
        try {
            Caja[] cajasAtender = sistema.getCajasAbiertas();
            String[] cajasopciones = new String[cajasAtender.length];
            for (int i = 0; i < cajasAtender.length; i++) {
                Caja c = cajasAtender[i];
                cajasopciones[i] = "Caja " + c.getNumeroCaja() + " - " + tipoCajaNombre(c.getTipoCaja());
            }

            String seleccionCaja = (String) JOptionPane.showInputDialog(
                    null, "Seleccione la caja que se debe atender", "Atender ticket",
                    JOptionPane.QUESTION_MESSAGE, null, cajasopciones, cajasopciones[0]
            );
            if (seleccionCaja == null) {
                JOptionPane.showMessageDialog(null, "No se seleccionó ninguna caja.");
                return;
            }

            int numCajaSel = Integer.parseInt(seleccionCaja.split(" ")[1]);
            for (int i = 0; i < cajasAtender.length; i++) {
                Caja c = cajasAtender[i];
                if (c.getNumeroCaja() == numCajaSel) {
                    Tiquete atendido = c.atenderCaja();
                    if (atendido != null) {

                        reporteos.guardarAtencion(c.getNumeroCaja(), atendido);

                        StringBuilder msg = new StringBuilder();
                        msg.append("Se ha atendido el ticket de: ").append(atendido.getNombre());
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

    private static void menuAtiendeReportes(Controlador sistema) {
        menuAtiendeTickets(sistema);
        int opt = JOptionPane.showConfirmDialog(null, "¿Desea ver el resumen de reportes ahora?", "Reportes", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            reporteos.mostrarReportes();
        }
    }

    private static void menuEstadoCAU(Controlador sistema) { 
        StringBuilder sb = new StringBuilder("Estado de Cajas\n\n");
        Caja[] cajas = sistema.getCajasAbiertas();
        for (int i = 0; i < cajas.length; i++) {
            Caja c = cajas[i];
            sb.append("Caja ").append(c.getNumeroCaja()).append(" - ").append(tipoCajaNombre(c.getTipoCaja()))
                    .append("\nEstado: ").append(c.IsCajaOcupada() ? "Ocupada" : "Libre")
                    .append("\nEn cola: ").append(c.getColaCaja().CantidadEnFila()).append("\n\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString(), "Estado de Cajas", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void menuReportes() {
        reporteos.mostrarReportes();
    }

    private static void menuTipoCambio() {
        tipoCambioSrv.mostrarTipoCambio();
    }

    private static char seleccionarTipoTicket() {
        String[] tipos = {"Preferencial (P)", "Rápida (R) - 1 trámite", "Normal (N) - 2+ trámites"};
        String sel = (String) JOptionPane.showInputDialog(
                null, "Seleccione el tipo de ticket", "Tipo de Ticket",
                JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]
        );
        if (sel == null) {
            return 0;
        }
        if (sel.startsWith("Preferencial")) {
            return 'P';
        }
        if (sel.startsWith("Rápida")) {
            return 'R';
        }
        return 'N';
    }

    private static Caja cajaAsignada(Tiquete t, Caja[] cajas) {
        if (cajas == null) {
            return null;
        }
        char tipo = Character.toUpperCase(t.getTipo());
        Caja menor = null;
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < cajas.length; i++) {
            Caja c = cajas[i];
            if (c.getTipoCaja() == tipo) {
                int enCola = c.getColaCaja().CantidadEnFila();
                if (enCola < min) {
                    min = enCola;
                    menor = c;
                }
            }
        }
        return menor;
    }

    private static String tipoCajaNombre(char t) {
        char u = Character.toUpperCase(t);
        if (u == 'P') {
            return "Preferencial";
        }
        if (u == 'R') {
            return "Rapida";
        }
        if (u == 'N') {
            return "Normal";
        }
        return "No Valido";
    }

    private static void guardarEstadoActual(Controlador sistema) {
        try {
            //Falta implementar sistema de guardado de colas desde el controlador.
            sistema.cerrarSistema();
            //implementado. - Isaac
        } catch (Exception e) {
        }
    }
}
