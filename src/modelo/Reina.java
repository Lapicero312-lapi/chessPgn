package modelo;

public class Reina extends Pieza {
    public Reina(String color) {
        super(color);
    }

    @Override
    public boolean movimientoValido(int filaInicio, int colInicio, int filaDestino, int colDestino, Tablero tablero) {
        int difFila = Math.abs(filaDestino - filaInicio);
        int difCol = Math.abs(colDestino - colInicio);

        // Movimiento válido: diagonal, horizontal o vertical
        if (!(difFila == difCol || filaInicio == filaDestino || colInicio == colDestino)) {
            return false;
        }

        // Verificar si hay piezas bloqueando el camino
        if (!caminoDespejado(filaInicio, colInicio, filaDestino, colDestino, tablero)) {
            return false;
        }

        // Verificar si el destino está vacío o tiene una pieza del color contrario
        Pieza piezaDestino = tablero.obtenerPieza(filaDestino, colDestino);
        return piezaDestino == null || !piezaDestino.getColor().equals(this.getColor());
    }

    /**
     * Verifica que el camino esté despejado entre la posición inicial y final.
     *
     * @param filaInicio Fila inicial.
     * @param colInicio  Columna inicial.
     * @param filaDestino Fila destino.
     * @param colDestino  Columna destino.
     * @param tablero     Tablero actual.
     * @return True si el camino está despejado, False si hay piezas bloqueando.
     */
    private boolean caminoDespejado(int filaInicio, int colInicio, int filaDestino, int colDestino, Tablero tablero) {
        int incFila = Integer.signum(filaDestino - filaInicio); // Incremento en filas
        int incCol = Integer.signum(colDestino - colInicio);   // Incremento en columnas

        int fila = filaInicio + incFila;
        int col = colInicio + incCol;

        while (fila != filaDestino || col != colDestino) {
            if (tablero.obtenerPieza(fila, col) != null) {
                return false; // Hay una pieza bloqueando el camino
            }
            fila += incFila;
            col += incCol;
        }

        return true; // El camino está despejado
    }
}
