
package bancoabc;
import java.io.*;
import java.util.Properties;


public class GestorArchivosSalvados {
    
    
    //aqui se utiliza properties para importar la config desde el txt. en caso de que no exista primero se trata de generar, si si existe se puede cargar desde los archivos guardados.
    
    public String FILE_NAME = "prod.txt";
    
    public  boolean configCreada(){
        return new File(FILE_NAME).exists();
    }
    
    public void guardar(Config c) throws IOException{
        Properties p = new Properties();
        
        p.setProperty("Banco",c.getNombreBanco());
        p.setProperty("NumeroCajas",String.valueOf(c.getNumCajasAbiertas()));
        p.setProperty("TiposCajas", new String(c.getTiposCajas()));
        try(FileOutputStream fos = new FileOutputStream(FILE_NAME)){
            p.store(fos, "Configuracion base del banco");
        }
    }
    
    public Config cargar() throws IOException{
        FileInputStream fis = new FileInputStream(FILE_NAME);
        Properties p = new Properties();

        p.load(fis);

        Config c  = new Config();
        c.setNombreBanco(p.getProperty("Banco"));
        c.setNumCajasAbiertas(Integer.parseInt(p.getProperty("NumeroCajas")));
        
        String stringCajas = p.getProperty("TiposCajas");
        c.setTiposCajas(stringCajas.toCharArray());
        return c;
    }
    
}
