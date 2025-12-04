package bancoabc;
import java.io.*;
import java.util.Properties;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GestorArchivosSalvados {

    //Ahora que ocupo implementar una segunda salvada de files para la parte de colas, tenog que cambiasr las variables
    //definidas dentro de FILE NAME para que sean propias de cada clase.
    public String FILE_NAME_CONFIG = "prod.txt";
    public String FILE_NAME_COLAS = "Colas.txt";
    //a;ado una nueva seccion de reportes
    public String FILE_NAME_REPORTES = "Reportes.txt";

    //a;adido 04/12/25 - Agregado para generar guardado de reporte.
    //no peudo utilizar properties para esta por que ocupo mantener el buffer
    //de los datos anteriores y a;adir nuevos.

    public void guardarReportes(int numCaja, char TipoCaja, Tiquete t){
        //ocupo generar un buffer del printwriter para poder mantener datos y no sobreescribirlos

        try(FileWriter fw = new FileWriter(FILE_NAME_REPORTES,true);
            BufferedWriter bw = new BufferedWriter(fw);
            PrintWriter out = new PrintWriter(bw)){

            StringBuilder nuevoReporte = new StringBuilder();
            nuevoReporte.append(numCaja).append(",")
                        .append(TipoCaja).append(",")
                        .append(t.getNombre()).append(",")
                        .append(t.getId()).append(",")
                        .append(t.getEdad()).append(",")
                        .append(t.getTramite()).append(",")
                        .append(t.getTipo()).append(",")
                        .append(t.strHoraLlegada()).append(",")
                        .append(t.strHoraAtendido()).append(",")
                        .append(t.getTiempoEspera()).append("\n");

            out.print(nuevoReporte.toString());
        }catch(IOException e){
            System.out.println("Error al guardar reporte: " + e.getMessage());
        }
    }

    //ahora tengo que establecer una metodologia para leer los reportes
    //no puedo jalarlas como properties para atras
    public String[][] cargarReportes(){
        File archivoReportes = new File(FILE_NAME_REPORTES);
        //primero voy a definir la cantidad de lineas que tienen que importarse
        //chequeando existe un reporte de archivos.
        if (!archivoReportes.exists()) {
            return new String[0][];
        }

        int lineas = 0;
        try(FileReader fr = new FileReader(archivoReportes);
            BufferedReader br = new BufferedReader(fr)){

            while(br.readLine() != null){
                lineas++;
            }
        } catch (IOException e) {
            System.out.println("Error al leer el archivo de reportes: " + e.getMessage());
            return new String[0][];
        }
        //ahora que tengo la cantidad de lineas en el buffer voy a crearlo 
        //y llenarlo.
        String[][] reportes = new String[lineas][];

        try(
            FileReader fr = new FileReader(archivoReportes);
            BufferedReader br = new BufferedReader(fr)){

            String linea;
            int indice = 0;

            while((linea = br.readLine()) != null){
                reportes[indice] = linea.split(",");
                indice++;
            }

        } catch (IOException e) {
            System.out.println("Error al leer el archivo de reportes: " + e.getMessage());
            return new String[0][];
        }

        return reportes;
    }

    public void limpiarReportes(){
        try(PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME_REPORTES))){
            pw.print("");
        } catch (IOException e) {
            System.out.println("Error al limpiar el archivo de reportes: " + e.getMessage());
        }          
    }


    public boolean configCreada(){ 
        //La verificacion de existencia es para definir de si se debe crear o 
        // no en el config una nueva configuracion.
        //IMPORTANTE> ACTUALIZAR PRUEBA - QUEDO COMO PEPITO.
        return new File(FILE_NAME_CONFIG).exists(); 
    }

    //voy a una verificacion de si el archivo existe en colasguardadas.

    public boolean colasCreadas(){
        
        return new File(FILE_NAME_COLAS).exists();
    }

    public void guardar(Config c) throws IOException{
        Properties p = new Properties();
        p.setProperty("Banco", c.getNombreBanco());
        p.setProperty("NumeroCajas", String.valueOf(c.getNumCajasAbiertas()));
        p.setProperty("TiposCajas", new String(c.getTiposCajas()));
        try(FileOutputStream fos = new FileOutputStream(FILE_NAME_CONFIG)){
            p.store(fos, "Configuracion base del banco");
        }
    }

    public Config cargar() throws IOException{
        FileInputStream fis = new FileInputStream(FILE_NAME_CONFIG);
        Properties p = new Properties();
        p.load(fis);
        Config c  = new Config();
        c.setNombreBanco(p.getProperty("Banco"));
        c.setNumCajasAbiertas(Integer.parseInt(p.getProperty("NumeroCajas")));
        String stringCajas = p.getProperty("TiposCajas");
        c.setTiposCajas(stringCajas.toCharArray());
        return c;
    }

    //Adicional - Salvo las colas para poder mantener la persistencia del sistema
    
    public void guardarColas(Caja[] cajas) throws IOException{
        
        Properties p = new Properties();

        for(Caja c : cajas){
            
            //Como puedo ver el primer nodo si el codigo guarda directamente 
            // la referencia a verprimero, no nodo? necesito ir uno por uno 
            // recorriendo el arreglo.
            Nodo aux = c.getColaCaja().verPrimerNodo();

            StringBuilder tiquetePorGuardar = new StringBuilder();

            //La idea seria que el tiquete se agrupe dentro de una misma linea, por eso es mejor hacerlo con string builder o cargarlo manual
            //con r = "" + tiquete1 + "," + tiquete2 + "," + tiquete3 + ";" 
            //separo datos del tiquete en , y datos entrew tiquetes con ;
            while(aux !=null){
                Tiquete t = aux.getDatoTiquete();
                tiquetePorGuardar.append(t.getNombre()).append(",")
                                 .append(t.getId()).append(",")
                                 .append(t.getEdad()).append(",")
                                 .append(t.getTramite()).append(",")
                                 .append(t.getTipo()).append(",")
                                 .append(t.strHoraLlegada()).append(";");

                aux = aux.getSiguiente();
            }
            p.setProperty("Caja" + c.getNumeroCaja(), tiquetePorGuardar.toString());
        }

        try(FileOutputStream fos = new FileOutputStream(FILE_NAME_COLAS)){
            p.store(fos, "Colas guardadas del banco");
        } 
    }

    //Adicional (No se ha implentado los llamados al metodo para esto) - Cargar las colas
    //Igualmente el sistema debe poder cargar las colas que estaban anteriormente
    //al cierre, entonces eso es lo que hace el cargar.

    public void cargarColas(Caja[] cajas) throws IOException{
    
        //Igual que hicimos en config, con la property que guardamos toca volver a cargarla.
        //Y utilizar los separadores que definimos para volver a crear los tiquetes.
        
        //Este fileinputstream no deberia llevar un try catch tambien????? -- Corregido -Isaac

        try(FileInputStream fis = new FileInputStream(FILE_NAME_COLAS)){
            Properties p = new Properties();
            p.load(fis);

            for (Caja c : cajas){
                String colasGuardadas = p.getProperty("Caja" + c.getNumeroCaja());

                if(colasGuardadas == null  || colasGuardadas.isEmpty()){
                
                    continue; //La cola no tiene nada entonces no se le carga nada -
                    //esta prevision la creamos en caso de que se cambie la config y se abran
                    //mas cajas que las que habian guardas, eso haria que se tuviera que cambiar la config
                    
                }

                String[] tiqueteStr = colasGuardadas.split(";");
                for(String ts : tiqueteStr){
                    if(ts.isEmpty() || ts.isBlank()) continue;
                    String[] infoTiquete = ts.split(",");
                    if(infoTiquete.length < 6){
                        //Tiene que haber minimo 7 partes en el arreglo.
                        //actualizado a 8 para guardar las horas y el estado
                        continue;
                    }
                    String tiqueteNombre = infoTiquete[0];
                    String tiqueteId = infoTiquete[1];
                    int tiqueteEdad = Integer.parseInt(infoTiquete[2]);
                    String tiqueteTramite = infoTiquete[3];
                    char tiqueteTipo = infoTiquete[4].charAt(0);
                    String horaLlegadaStr = infoTiquete[5];

                    Tiquete t = new Tiquete(tiqueteNombre, tiqueteId, tiqueteEdad, tiqueteTramite, tiqueteTipo);

                    if(!horaLlegadaStr.isEmpty()){
                        try{
                            DateTimeFormatter formateo = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                            LocalDateTime horaLlegada = LocalDateTime.parse(horaLlegadaStr, formateo);
                            t.setHoraLlegada(horaLlegada);
                        } catch (Exception e){
                            System.out.println("Error al parsear la hora de llegada del tiquete: " + e.getMessage());
                        }
                    }
                                        
                    c.getColaCaja().NuevoTicket(t);
                }
            }           
        }
    }    
        
}
