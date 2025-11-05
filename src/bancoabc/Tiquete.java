package bancoabc;
import java.time.LocalDateTime;

public class Tiquete {

    //queda pendiente la asignacion de hora atendido y hora de llegada.
    private String nombre;
    private String id;
    private int edad;
    private String tramite;
    private char tipo;
    private boolean status;
    private LocalDateTime horaLlegada;
    private LocalDateTime horaAtendido;

    //constructor regular.

    public Tiquete(String nombre, String id, int edad, String tramite, char tipo, boolean status, LocalDateTime horaAtendido, LocalDateTime horaLlegada) {
        this.nombre = nombre;
        this.id = id;
        this.edad = edad;
        this.tramite = tramite;
        this.tipo = tipo;
        this.status = status;
        this.horaLlegada = LocalDateTime.now();
        this.horaAtendido = null;
    }

    //getter y setter

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getTramite() {
        return tramite;
    }

    public void setTramite(String tramite) {
        this.tramite = tramite;
    }

    public char getTipo() {
        return tipo;
    }

    public void setTipo(char tipo) {
        this.tipo = tipo;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
    public LocalDateTime getHoraLlegada() {
        return horaLlegada;
    }
    public void setHoraLlegada(LocalDateTime horaLlegada) {
        this.horaLlegada = horaLlegada;
    }
    public LocalDateTime getHoraAtendido() {
        return horaAtendido;
    }
    public void setHoraAtendido(LocalDateTime horaAtendido) {
        this.horaAtendido = horaAtendido;
    }
    
    

    @Override
    public String toString() {
        return "Tiquete{" + "nombre=" + nombre + ", id=" + id + ", edad=" + edad + ", tramite=" + tramite + ", tipo=" + tipo + '}';
    }
    
    
}

