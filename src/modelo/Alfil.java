package modelo;

public class Alfil extends Pieza {
    public Alfil(String color) {
        super(color);
    }

    @Override
    public boolean movimientoValido(int filaOrigen, int columnaOrigen, int filaDestino, int columnaDestino, Tablero tablero) {
        System.out.println("Intentando mover de (" + filaOrigen + ", " + columnaOrigen + ") a (" + filaDestino + ", " + columnaDestino + ")");

        int diferenciaFila = Math.abs(filaDestino - filaOrigen);
        int diferenciaColumna = Math.abs(columnaDestino - columnaOrigen);

        if (diferenciaFila != diferenciaColumna) {
            System.out.println("Movimiento no diagonal.");
            return false;
        }

        int incrementoFila = (filaDestino > filaOrigen) ? 1 : -1;
        int incrementoColumna = (columnaDestino > columnaOrigen) ? 1 : -1;

        int fila = filaOrigen + incrementoFila;
        int columna = columnaOrigen + incrementoColumna;

        while (fila != filaDestino || columna != columnaDestino) {
            System.out.println("Verificando casilla (" + fila + ", " + columna + ")");
            if (fila < 0 || fila >= 8 || columna < 0 || columna >= 8) {
                System.out.println("Coordenada fuera de los límites.");
                return false;
            }
            if (tablero.obtenerPieza(fila, columna) != null) {
                System.out.println("Camino bloqueado en (" + fila + ", " + columna + ")");
                return false;
            }
            fila += incrementoFila;
            columna += incrementoColumna;
        }

        Pieza piezaDestino = tablero.obtenerPieza(filaDestino, columnaDestino);
        if (piezaDestino == null) {
            return true;
        } else {
            return !piezaDestino.getColor().equals(this.getColor());
        }
    }


}