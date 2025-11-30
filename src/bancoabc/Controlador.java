
package bancoabc;

import java.io.IOException;

public class Controlador {

    private Config configInicial;
    private Caja[] cajasAbiertas;
    private GestorArchivosSalvados configGuardada = new GestorArchivosSalvados();
    
    public void iniciarSistema() throws IOException {
        this.configInicial = CargarConfig();
        aperturarCajas();
        cargarColasGuardadas(); // Añadido para generar cargado de colas - Isaac
    }

    //Agregado metodo de cierre de sistema para guardarcolas.

    public void cerrarSistema() throws IOException {
        configGuardada.guardarColas(cajasAbiertas);
    }

    //Ahora ocupo enlazar las colas guardas al inicio sistema también


    public void cargarColasGuardadas() throws IOException {
        //voy anadir antes de cargar el if exist que ya cree en el gestor.
        if (configGuardada.colasCreadas()) {
            configGuardada.cargarColas(cajasAbiertas); // El metodo ya lo scriptee en el gestor, solo lo llamo
        }
    }

    public Config CargarConfig() throws IOException {
        if (configGuardada.configCreada()) {
            return configGuardada.cargar();
        } else {
            Config c = new Config().crearInicial();
            configGuardada.guardar(c);
            return c;
        }
    }

    public void aperturarCajas() {
        int n = configInicial.getNumCajasAbiertas();
        cajasAbiertas = new Caja[n];
        char[] tipos = configInicial.getTiposCajas();
        for (int i = 0; i < n; i++) {
            int numeroCaja = i + 1;
            Caja caja = new Caja(numeroCaja);
            caja.setTipoCaja(tipos[i]);
            cajasAbiertas[i] = caja;
        }
    }

    public void EnlazarTiqueteCaja(Tiquete t) {
        Caja cajaDestino = SeleccionarFilaCaja(t);
        if (cajaDestino != null) {
            cajaDestino.cajaEncolar(t);
        }
    }

    private Caja SeleccionarFilaCaja(Tiquete t) {
        char tipoTicket = Character.toUpperCase((t.getTipo()));
        Caja menorFila = null;
        int minAux = Integer.MAX_VALUE;

        for (Caja c : cajasAbiertas) {

            if (tipoTicket == 'P' || tipoTicket == 'R') {
                if (c.getTipoCaja() == tipoTicket) {
                    return c;
                }
            }

            if (tipoTicket == 'N' && c.getTipoCaja() == 'N') {
                int ticketsEnCola = c.getColaCaja().CantidadEnFila();
                if (ticketsEnCola < minAux) {
                    minAux = ticketsEnCola;
                    menorFila = c;
                }
            }
        }
        return menorFila;
    }

    //Agregado -- El inicio de colas ahora se hace desde el gestor de guardados
    //Se agrego codigo en este lado para que se peuda gestionar de esa forma.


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
