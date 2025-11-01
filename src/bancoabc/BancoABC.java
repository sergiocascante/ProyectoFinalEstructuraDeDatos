package bancoabc;

import javax.swing.JOptionPane;
import java.io.*;

public class BancoABC {


    public static void main(String[] args) {
       
        
        //configuro la interfaz a prueba de errores para seleccionar opciones, llamo a las funciones solicitar ticket y atender tiquetes para poder generarlos.
        try{
            Controlador sistema = new Controlador();
            sistema.iniciarSistema();
            
            InicioPrograma(sistema);
           
            boolean salir = true;
            
            while(salir){
                String opcion = SeleccionarOpciones();
                
                if (opcion != null){
                    switch(opcion){
                        case "Solicitar Ticket":
                            SolicitudTicket(sistema);
                            break;
                        case "Atender Tiquetes":
                            //AtenderTiquetes(sistema);
                            break;
                        case "Estado de Cajas":
                            //mostrarEstadoCajas(sistema);
                            break;
                        case "Salir":
                            salir = false;
                            break;
                    }  
                } else {
                    salir = false;
                }
            }
        } catch (Exception e){
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,"Error al abrir el sistema: " + e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
            

    }
    
    
   // Se crea un mensaje de bienvenida que incluya los valores preseleccionados o guardados en el config con el fin de dar a entender al usuario las opciones iniciales y prioridades. 
   public static void InicioPrograma(Controlador sistema){
       Config config = sistema.getConfigInicial();
       StringBuilder mensajeInicio = new StringBuilder();
       mensajeInicio.append("Banco ").append(config.getNombreBanco()).append("\n\n");
       mensajeInicio.append("Cajas disponibles: ").append(config.getNumCajasAbiertas()).append("\n");
       
       Caja[] cajas = sistema.getCajasAbiertas();
       for (Caja c : cajas){
           String tipoCaja = tipoCajaNombre(c.getTipoCaja());
           mensajeInicio.append("Caja - ").append(c.getNumeroCaja()).append(": ").append(tipoCaja).append("\n");
       }
       
       JOptionPane.showMessageDialog(null, mensajeInicio.toString(),"",JOptionPane.INFORMATION_MESSAGE);
       
   }
   
   //Ahora voy a crear el menu de opciones disponibles, lo hago por separado con el fin de hacerlo dinamico para el futuro poder agregar o borrar clases dependiendo.
   
   public static String SeleccionarOpciones(){
       String[] opciones = {
       "Solicitar Ticket",
       "Atender Tiquetes",
       "Estado de Cajas",
       "Salir"};

       return (String) JOptionPane.showInputDialog(null, "Seleccione una opción", "Sistema de Gestion", 
JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
   }
       
   // Esta clase la genero solamente para poder traer el tipo de 
   public static String tipoCajaNombre(char t){
       switch (Character.toUpperCase(t)){
           case 'P': 
               return "Preferencial";
           case 'R': 
               return "Rapida";
           case 'N': 
               return "Normal";
           default : 
               return "No Valido";
       }
   }
    
   public static void SolicitudTicket(Controlador sistema){
       
       
       //primero voy a solicitar los datos del ticket que ocupo que el usuario me de, hay otros datos que se van asignar posteriormente.
       try{
           String nombre = JOptionPane.showInternalInputDialog(null, "¿Cuál es su nombre?","Ticket nuevo",JOptionPane.QUESTION_MESSAGE);
           
           if (nombre == null || nombre.trim().isEmpty()){
               JOptionPane.showMessageDialog(null, "Debe ingresar el nombre, este no puede ser vacío.");
               return;
           }
           
           String edadtxt = JOptionPane.showInternalInputDialog(null, "¿Cuál es su edad?","Ticket nuevo",JOptionPane.QUESTION_MESSAGE);
           
           if (edadtxt == null || edadtxt.trim().isEmpty()){
               JOptionPane.showMessageDialog(null, "La edad no puede estar vacia.");
               return;
           } 
           // por si acaso de excepciones fatales mejor valido de una vez en el catch que el formato sea valido para no generar un null exception en el futuro.
           int edad;
           try{
               edad = Integer.parseInt(edadtxt);
               if(edad <= 0){
                   throw new NumberFormatException();
                   
               }
           } catch(NumberFormatException nfe){
               JOptionPane.showMessageDialog(null, "La edad no es valida.");
               return;
               
           }
           
           //Voy a generar otro arreglo para meter todas las opciones de tramite en el input dialog.
           
           String[] tiposTramite = {
            "Depósito",
            "Retiro", 
            "Consulta de Saldo",
            "Transferencia",
            "Pago de Servicios",
            "Apertura de Cuenta",
            "Otro"
            };
           
           String tramite = (String) JOptionPane.showInputDialog(null, "Seleccione un tipo de tramite", "Sistema de Gestion", 
JOptionPane.QUESTION_MESSAGE, null, tiposTramite, tiposTramite[0]);
           
            if(tramite ==  null){
                return;
            }
            
            char tipoTramite = 'N';
            
            Tiquete nuevoTiquete = new Tiquete(nombre,"0",edad,tramite,tipoTramite,false);
            sistema.EnlazarTiqueteCaja(nuevoTiquete);
            
            JOptionPane.showMessageDialog(null, "Se ha generado un nuevo ticket exitosamente");
           
       } catch(Exception e){
               JOptionPane.showMessageDialog(null, "Se ha dado un error al generar el ticket.");
               return;           
       }
       
       
   }
}
