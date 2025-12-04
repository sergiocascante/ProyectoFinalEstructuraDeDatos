package bancoabc;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

public class Tiquete {

    private String nombre;
    private String id;
    private int edad;
    private String tramite;
    private char tipo; // P: Preferencial, R: Rápida (1 trámite), N: Normal (2+ trámites)
    private boolean status; // true si fue atendido
    private LocalDateTime horaLlegada;
    private LocalDateTime horaAtendido;
    private long tiempoEspera; // añadido adicional - la idea sería calcular el tiempo promedio para las estadísticas de tiquetes luego.

    //voy a generar un static por que aplica para todos por igual, con el datetimeformatter
    //este es un a;adido para hacer que se vea mas presentable el reporte de llegada y atencion

    private static final DateTimeFormatter formateado = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public Tiquete(String nombre, String id, int edad, String tramite, char tipo) {
        this.nombre = nombre;
        this.id = id;
        this.edad = edad;
        this.tramite = tramite;
        this.tipo = tipo;
        this.status = false;
        this.horaLlegada = LocalDateTime.now();
        this.horaAtendido = null;
        this.tiempoEspera = 0;
    }


    // Agregado adicional - para estad´siticas, añadido metodología para poder agarrar la duración en segundos y reportarla
    //también hay que agregar metodos para leer como fecha natural la hora de llegada y atención
    //y guardar un ajuste para el tiempo de espera, también tiene que guardarse un registro
    //de tickets atendidos.

    public void finalizarEspera() {
        this.horaAtendido = LocalDateTime.now();
        this.tiempoEspera = getTiempoEspera();
        this.status = true;
    }

    public long getTiempoEspera(){
        if (horaLlegada != null && horaAtendido != null){
            return Duration.between(horaLlegada, horaAtendido).getSeconds();
        }
        return 0;
    }

    //voy con formatos para jalar las horas y que sean visibles en un mejor formato para el usuario final

    public String strHoraLlegada(){
        if (horaLlegada == null){
            return "No disponible";
        }
        return horaLlegada.format(formateado);
    }

    public String strHoraAtendido(){
        if (horaAtendido == null){
            return "No disponible";
        }
        return horaAtendido.format(formateado);
    }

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

    public void setHoraAtendido(LocalDateTime horaAtendido) {
        this.horaAtendido = horaAtendido;
    }

    public LocalDateTime getHoraAtendido() {
        return horaAtendido;
    }

    @Override
    public String toString() {
        return "Tiquete{" + "nombre=" + nombre + ", id=" + id + ", edad=" + edad + ", tramite=" + tramite + ", tipo=" + tipo + '}';
    }
}
