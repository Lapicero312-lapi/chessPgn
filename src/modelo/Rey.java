package modelo;

public class Rey extends Pieza {
    public Rey(String color) {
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
        if (!haSidoMovida() && difFila == 0 && difCol == 2) {
            // Verificar que no haya piezas entre el Rey y la Torre, y que no estén en jaque
            // Comprobar las condiciones para el enroque (más detalles se verían en el tablero)
            Pieza torre = tablero.obtenerPieza(filaInicio, colInicio == 0 ? 0 : 7);
            if (torre != null && torre instanceof Torre && !torre.haSidoMovida()) {
                // Verificar que no haya piezas en el camino
                int pasoColumna = colInicio < colDestino ? 1 : -1;
                for (int c = colInicio + pasoColumna; c != colDestino; c += pasoColumna) {
                    if (tablero.obtenerPieza(filaInicio, c) != null) {
                        return false; // Hay una pieza bloqueando el enroque
                    }
                }
                return true;
            }
        }

        // Movimiento normal del Rey (una casilla en cualquier dirección)
        return difFila <= 1 && difCol <= 1;
    }
}