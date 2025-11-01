
package bancoabc;
import javax.swing.JOptionPane;

public class Config {
  
    private String nombreBanco;
    private int numCajasAbiertas;
    private char[] tiposCajas;
    
    //La config busca almacenar las variables de inicio del flujo o bien crearlas, si no existen lo primero que vamos a generar son metodologias para crearlas.
    //En este caso solicitandole al usuario final los datos que hacen falta y generando el tipo de caja siempre siendo la 1 la preferencial la 2 la rapida y el resto las normales.
    
    public Config crearInicial(){
        
        Config c = new Config();

        //Para evitar que creashee el software al iniciar si los valores son nulos, voy a crear valores preseleccionados para despues cambiar.

        c.nombreBanco = "Banco ABC";
        c.numCajasAbiertas = 3;
        c.tiposCajas = gTiposCajas(3);

        //voy a aplicar una mejora de validacion para que los datos no se ingresen vacios o nulos generando un crash.

        String nombreBanco = solicitarNombre();
        if (nombreBanco != null){
            c.nombreBanco = nombreBanco;
        }
        int numCajasTest = solicitarNumCajas();
        if (numCajasTest > 0){
            c.numCajasAbiertas = numCajasTest;
            c.tiposCajas = gTiposCajas(c.numCajasAbiertas);

        }
        return c;
    
    }
    
    public String solicitarNombre(){
        String nombre = "No seteado";
        boolean valorValido = false;


        while (!valorValido){

            String validarNombre = JOptionPane.showInputDialog(null, "Ingrese el nombre del banco que desea setear");

            if (validarNombre == null){
                JOptionPane.showMessageDialog(null, "Operación cancelada. No se ha ingresado un nombre.");
                return nombre;
            }

            if (validarNombre.trim().isEmpty() || validarNombre.trim().isBlank()){
                JOptionPane.showMessageDialog(null, "No se ha ingresado un valor, por favor ingrese el nombre que desea");
                return nombre;
            } else {
                valorValido = true;
                nombre = validarNombre.trim();
            }
            
        }
        return nombre;
    }
    
    public int solicitarNumCajas(){
        String cantidadCajasStr;
        int cantidadCajas = 3;
        boolean valorValido = false;
        
        while(!valorValido){
            try{
                cantidadCajasStr = JOptionPane.showInputDialog(null, "Ingrese el número de cajas a abrir (mínimo 3)");
                if (cantidadCajasStr == null){
                    return cantidadCajas;
                }
                int numcantidadCajas = Integer.parseInt(cantidadCajasStr);

                if (numcantidadCajas<3){
                    JOptionPane.showMessageDialog(null, "El numero minimo de cajas para abrir son 3");
                } else { 
                    valorValido = true;
                    cantidadCajas = numcantidadCajas;
                }
                
            } catch (NumberFormatException  e){
                JOptionPane.showMessageDialog(null,"El numero es invalido");
            }
        }
        
        return cantidadCajas;
        
    }   
    
    private char[] gTiposCajas(int n){
        char[] tipos = new char[n];
        for(int i = 0; i < n; i++){
            int indiceCja = i+1;
            if(indiceCja == 1) tipos[i] = 'P';
            else if(indiceCja==2) tipos[i] = 'R';
            else tipos[i] = 'N';
        }
        return tipos;
    }
    
    //getters y setters default.
    
    public String getNombreBanco() {
        return nombreBanco;
    }

    public void setNombreBanco(String nombreBanco) {
        this.nombreBanco = nombreBanco;
    }

    public int getNumCajasAbiertas() {
        return numCajasAbiertas;
    }

    public void setNumCajasAbiertas(int numCajasAbiertas) {
        this.numCajasAbiertas = numCajasAbiertas;
    }

    public char[] getTiposCajas() {
        return tiposCajas;
    }

    public void setTiposCajas(char[] tiposCajas) {
        this.tiposCajas = tiposCajas;
    }

    // este es un getter que es difere te alos otros y lo que busca es traer o enviar el tama;o y mientros del arreglo para los tipos de cajas al archivo de guardado.
    public Character getTipoCaja(int indiceCaja){
        if (tiposCajas == null || indiceCaja < 0 || indiceCaja>=tiposCajas.length){
            return null;
        }
        return tiposCajas[indiceCaja];
        
    }
    
    
}
