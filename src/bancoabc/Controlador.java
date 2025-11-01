// Esta clase la creamos para que controle todo el proceso inicial del proyecto, que inicie las clases y las verifique 
//y genere todo los datos previos que tienen que darse para poder funcionar correctamente.
package bancoabc;

import java.io.IOException;
import javax.swing.JOptionPane;

public class Controlador {
    
    //seteo primeramente el controlador que es como un "consola de sistema" donde se busca inicializar el proces abriendo las cajas, y trayendo la config.
    
    private Config configInicial;
    private Caja[] cajasAbiertas;
    private GestorArchivosSalvados configGuardada =  new GestorArchivosSalvados();
    
    
    //primeor busco asignar la config al inicio de sistema y abrir las cajas por la cantidad esta es una funcion que esta mas abajo, busca llamar de la config la cantidad y tipos de cajas
    // para setearlas inicialmente.
    
    public void iniciarSistema() throws IOException{
        this.configInicial = CargarConfig();
        
        aperturarCajas();
    }
    
    //este metodo se genero para poder llamar las configs que se han creado.
    
    public Config CargarConfig() throws IOException{
       if(configGuardada.configCreada()){
           return configGuardada.cargar();
       } else {
           Config c = new Config().crearInicial();
           configGuardada.guardar(c);
           return c;
       }
        
    }
    
    //esta misma se creo para poder desde la configuracion inicial crear las cajas dentro del arreglo de cajas.
    
    public void aperturarCajas(){
        int n = configInicial.getNumCajasAbiertas();
        cajasAbiertas = new Caja[n];
        char[] tipos = configInicial.getTiposCajas();
        for(int i = 0;i<n;i++){
            int numeroCaja = i+1;
            Caja caja = new Caja(numeroCaja);
            caja.setTipoCaja(tipos[i]);
            cajasAbiertas[i] = caja;
        }
        
    }
    
    
    public void EnlazarTiqueteCaja(Tiquete t){
        Caja cajaDestino = SeleccionarFilaCaja(t);
        cajaDestino.cajaEncolar(t);
    }
    
    private Caja SeleccionarFilaCaja(Tiquete t){
        char tipoTicket = Character.toUpperCase((t.getTipo()));
        Caja menorFila =null;
        int minAux = Integer.MAX_VALUE;
        for(Caja c : cajasAbiertas) {
            if(c.getTipoCaja()==tipoTicket){
                int ticketsEnCola = c.getColaCaja().CantidadEnFila();
                if(ticketsEnCola < minAux){
                    minAux = ticketsEnCola;
                     menorFila = c;
                }    
               } 
        }
        return menorFila;
    }

    public Config getConfigInicial() {
        return configInicial;
    }

    public void setConfigInicial(Config configInicial) {
        this.configInicial = configInicial;
    }

    public Caja[] getCajasAbiertas() {
        return cajasAbiertas;
    }

    public void setCajasAbiertas(Caja[] cajasAbiertas) {
        this.cajasAbiertas = cajasAbiertas;
    }
    
}
