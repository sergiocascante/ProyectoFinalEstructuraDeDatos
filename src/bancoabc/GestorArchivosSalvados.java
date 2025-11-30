package bancoabc;
import java.io.*;
import java.util.Properties;
import java.time.LocalDateTime;

public class GestorArchivosSalvados {

    //Ahora que ocupo implementar una segunda salvada de files para la parte de colas, tenog que cambiasr las variables
    //definidas dentro de FILE NAME para que sean propias de cada clase.
    public String FILE_NAME_CONFIG = "prod.txt";
    public String FILE_NAME_COLAS = "Colas.txt";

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
                                 .append(t.getHoraLlegada()).append(",")
                                 .append(t.getHoraAtendido()).append(";");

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
                    if(infoTiquete.length < 7){
                        //Tiene que haber minimo 7 partes en el arreglo.
                        continue;
                    }
                    String tiqueteNombre = infoTiquete[0];
                    String tiqueteId = infoTiquete[1];
                    int tiqueteEdad = Integer.parseInt(infoTiquete[2]);
                    String tiqueteTramite = infoTiquete[3];
                    char tiqueteTipo = infoTiquete[4].charAt(0);
                    
                    //Agregue esta verificacion por que el codigo estaba generando errores de parseo, asi ya no los geenra.
                    LocalDateTime tiqueteHoraLlegada = null;
                    LocalDateTime tiqueteHoraAtendido = null;
                    
                    if (infoTiquete[5] != null && !infoTiquete[5].equals("null") && !infoTiquete[5].trim().isEmpty()) {
                        tiqueteHoraLlegada = LocalDateTime.parse(infoTiquete[5]);
                    }
                    
                    if (infoTiquete[6] != null && !infoTiquete[6].equals("null") && !infoTiquete[6].trim().isEmpty()) {
                        tiqueteHoraAtendido = LocalDateTime.parse(infoTiquete[6]);
                    }
                    
                    Tiquete t = new Tiquete(tiqueteNombre, tiqueteId, tiqueteEdad, tiqueteTramite, tiqueteTipo, false, tiqueteHoraAtendido, tiqueteHoraLlegada);
                    c.getColaCaja().NuevoTicket(t);
                }
            }           
        }
    }    
        
}
