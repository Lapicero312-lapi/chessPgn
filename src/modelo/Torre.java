package modelo;

public class Torre extends Pieza {
    public Torre(String color) {
        super(color);
    }

    @Override
    public void marcarComoMovida() {
        super.marcarComoMovida(); // Llamada al método de la clase base (Pieza)
    }

    // Verifica si el peón ha sido movido
    public boolean haSidoMovida() {
        return super.haSidoMovida(); // Retorna el estado del atributo 'movido' de la clase base
    }

    @Override
    public boolean movimientoValido(int filaInicio, int colInicio, int filaDestino, int colDestino, Tablero tablero) {
        int difFila = Math.abs(filaDestino - filaInicio);
        int difCol = Math.abs(colDestino - colInicio);

        // Enroque (movimiento especial)
        if (!haSidoMovida() && filaInicio == filaDestino && difCol == 4) {
            // Verificar que no haya piezas entre el Rey y la Torre
            int pasoColumna = colInicio < colDestino ? 1 : -1;
            for (int c = colInicio + pasoColumna; c != colDestino; c += pasoColumna) {
                if (tablero.obtenerPieza(filaInicio, c) != null) {
                    return false; // Hay una pieza bloqueando el enroque
                }
            }
            return true;
        }

        // Movimiento normal de la Torre (en línea recta)
        return filaInicio == filaDestino || colInicio == colDestino;
    }
}