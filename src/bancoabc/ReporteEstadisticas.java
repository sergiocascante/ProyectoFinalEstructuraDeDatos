package bancoabc;

import javax.swing.JOptionPane;

public class ReporteEstadisticas {

    //ocupamos cargar los datos de los tickets que se guardaron, se deben reiniciar para asegurarse que todo funcione bien, en este caso los tickets atendidos
    //se guardan en reportes y deben poder jalarse para poder utilizarse aqui.
    public void mostrarEstadisticas() {
        GestorArchivosSalvados gestor = new GestorArchivosSalvados();
        String[][] atenciones = gestor.cargarReportes();

        if (atenciones == null || atenciones.length == 0) {
            JOptionPane.showMessageDialog(null, "No hay atenciones registradas.");
            return;
        }

        //primero tenemos que definir maximo de cajas, las dejamos dinamicas en al config
        //entonces esto varia dependiendo de la config de cajas
        int maxCaja = 0;
        for (int i = 0; i < atenciones.length; i++) {
            int numCaja = Integer.parseInt(atenciones[i][0]);
            if (numCaja > maxCaja) {
                maxCaja = numCaja;
            }
        }

        //vamos a generar el guardado de las estadisticas de cada caja
        EstadisticasCaja[] stats = new EstadisticasCaja[maxCaja + 1];
        for (int i = 0; i < stats.length; i++) {
            stats[i] = new EstadisticasCaja(i);
        }

        int totalClientes = 0;
        long tiempoGeneral = 0;

        for (int i = 0; i < atenciones.length; i++) {
            int numCaja = Integer.parseInt(atenciones[i][0]);

            long tiempo = Long.parseLong(atenciones[i][9]);

            stats[numCaja].agregarCliente(tiempo);

            totalClientes++;
            tiempoGeneral += tiempo;
        }

        int cajaMasClientes = -1;
        int maxClientes = 0;
        for (int i = 0; i < stats.length; i++) {
            if (stats[i].getClientesAtendidos() > maxClientes) {
                maxClientes = stats[i].getClientesAtendidos();


                cajaMasClientes = i;
            }
        }

        int cajaMejorPromedio = -1;
        double mejorPromedio = Double.MAX_VALUE;
        for (int i = 0; i < stats.length; i++) {

            if (stats[i].getClientesAtendidos() > 0 && stats[i].getTiempoPromedio() < mejorPromedio) {
                mejorPromedio = stats[i].getTiempoPromedio();

                cajaMejorPromedio = i;
            }
        }

        double promedioGeneral = totalClientes > 0 ? (double) tiempoGeneral / totalClientes : 0;

        StringBuilder sb = new StringBuilder();
        sb.append("ESTADÍSTICAS DE ATENCIÓN\n\n");

        sb.append("1. Caja con más clientes: ");
        if (cajaMasClientes >= 0) {
            sb.append("Caja ").append(cajaMasClientes).append(" (").append(maxClientes).append(" clientes)\n\n");
        } else {

            sb.append("Sin datos\n\n");
        }

        sb.append("2. Total clientes atendidos: ").append(totalClientes).append("\n\n");

        sb.append("3. Mejor tiempo promedio: ");

        if (cajaMejorPromedio >= 0) {
            sb.append("Caja ").append(cajaMejorPromedio).append(" (").append(formatoTiempo(mejorPromedio)).append(")\n\n");
        } else {
            sb.append("Sin datos\n\n");

        }

        sb.append("4. Promedio general: ").append(formatoTiempo(promedioGeneral)).append("\n\n");

        sb.append("Detalle:\n");
        for (int i = 0; i < stats.length; i++) {
            if (stats[i].getClientesAtendidos() > 0) {
                
                sb.append("Caja ").append(i).append(": ")
                  .append(stats[i].getClientesAtendidos()).append(" clientes - ")
                  .append(formatoTiempo(stats[i].getTiempoPromedio())).append("\n");
            }
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    private String formatoTiempo(double seg) {
        if (seg < 60) {
            return String.format("%.2f seg", seg);
        } else if (seg < 3600) {
            return String.format("%.2f min", seg / 60);

            
        } else {
            return String.format("%.2f hrs", seg / 3600);
        }
    }
}
