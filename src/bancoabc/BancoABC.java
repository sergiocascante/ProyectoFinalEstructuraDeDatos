package bancoabc;

import javax.swing.JOptionPane;

public class BancoABC {

    private static ReporteEstadisticas reporteEstadisticas = new ReporteEstadisticas();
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

            // Agregue esto para la salida segura por si lo cierran por fuera de la opcion "salir" que igual guarde la caja
            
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
                        case "Estado de CAU":
                            menuEstadoCAU(sistema); // Este ya está finalizado completamente.
                            break;
                        case "Reporte":
                            menuReportes(); // Actualizado - usa reporteEstadisticas con guardado centralizado.
                            break;
                        case "Tipo de Cambio (CAU)": 
                            menuTipoCambio();  //este esta perfecto.
                            break;
                        case "Salir":
                            guardarEstadoActual(sistema); //guardado automático implementado.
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
            boolean preferencialEdad = false;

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
                } else if (edad >= 65) {
                    preferencialEdad = true;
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
            if (discapacidad || preferencialEdad) {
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

            Tiquete nuevoTiquete = new Tiquete(nombre, id, edad, tramite, tipoTramite);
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

            //La idea seria que aparezca un menu de scroll como el que usamos en el menu general entonces voy a cargar
            //la variable con todas las cajas abiertas y luego que el usuario seleccione cual quiere atender.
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

            //Actualizada - Ahora una vez que se atiende el ticket, de una te genera la opcion de poder
            //ver las estadisticas del sistema, no como antes que se generaban solamente con una segunda funcion 
            //de asistencia.

            int numCajaSel = Integer.parseInt(seleccionCaja.split(" ")[1]);
            for (int i = 0; i < cajasAtender.length; i++) {
                Caja c = cajasAtender[i];
                if (c.getNumeroCaja() == numCajaSel) {
                    Tiquete atendido = c.atenderCaja();
                    if (atendido != null) {

                        StringBuilder msg = new StringBuilder(); //Es mas facil manipular esto utilziando stringbuilder


                        msg.append("Ticket atendido: ").append(atendido.getNombre()).append("\n");
                        msg.append("Tiempo de espera: ").append(atendido.getTiempoEspera()).append(" segundos"); //Esta estadistica no la estamos guardando, solo se a;adio para darle mas info al usuario.
                        JOptionPane.showMessageDialog(null, msg.toString());
                        
                        int opt = JOptionPane.showConfirmDialog(null, "¿Desea ver las estadísticas ahora?", "Reportes", JOptionPane.YES_NO_OPTION);

                        //Ahora si, una vez que se realiza la seleccio de si se quiere ver el reporte entonces
                        //se despliega o no la info.
                        if (opt == JOptionPane.YES_OPTION) {
                            reporteEstadisticas.mostrarEstadisticas();
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "No hay tickets en la caja seleccionada.");
                    }
                }
            }
        } catch (Exception e) {

            JOptionPane.showMessageDialog(null, "Error al atender el ticket.");
        }
    }

    //Estado de cajas del sistema, este si se visualiza bastante bien.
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
        reporteEstadisticas.mostrarEstadisticas();
    }

    private static void menuTipoCambio() {
        tipoCambioSrv.mostrarTipoCambio();
    }

    //Implementada - Se busca la caja de menor cola y se le asigna el ticket, solo aplica realmente para las cajas normales por que las R y P solo tienen 1.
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

    //Mini funcion para buscar la clase de la caja, en base al codigo generado.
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
            //Sistema de guardado de colas implementado desde el controlador - Isaac
            sistema.cerrarSistema();
        } catch (Exception e) {
        }
    }
}
