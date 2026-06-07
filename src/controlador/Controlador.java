package controlador;
import modelo.*;
import vista.Vista;
import controlador.pgnReader;

import java.util.List;

public class Controlador {
    private Tablero tablero;         // Modelo
    private Vista vista;      // Vista
    private pgnReader lectorPgn;     // Lector PGN
    private List<String> movimientos; // Lista de movimientos procesados
    private int indiceMovimiento;
    private String turnoActual;// Índice del movimiento actual

    public Controlador(Tablero tablero, Vista vista, pgnReader lectorPGN) {
        this.tablero = tablero;
        this.vista = vista;
        this.lectorPgn = lectorPGN;
        this.indiceMovimiento = 0;
        this.turnoActual = "negro";
    }

    /**
     * Carga movimientos desde el PGNReader.
     *
     * @param pgnTexto Texto en formato PGN.
     */
    public void cargarMovimientos(String pgnTexto) {
        lectorPgn.leerPgn(pgnTexto);
        movimientos = lectorPgn.getMovimientos();
        indiceMovimiento = 0; // Reiniciar índice para nueva partida
    }

    public Tablero getTablero() {
        return tablero;
    }

    /**
     * Avanza un movimiento de la lista en el tablero.
     *
     * @return True si el movimiento fue exitoso, False si no hay más movimientos.
     */
    public boolean avanzarMovimiento() {
        if (movimientos == null || indiceMovimiento >= movimientos.size()) {
            return false; // No hay más movimientos
        }

        String movimiento = movimientos.get(indiceMovimiento);
        System.out.println("Ejecutando movimiento: " + movimiento);

        // Interpretar y aplicar el movimiento al tablero
        if (aplicarMovimiento(movimiento)) {
            indiceMovimiento++;
            vista.actualizarTablero(); // Actualizar la vista después del movimiento
            return true;
        } else {
            System.err.println("Movimiento inválido: " + movimiento);
            return false;
        }
    }


    /**
     * Reinicia la partida al estado inicial.
     */
    public void reiniciarPartida() {
        tablero = new Tablero(); // Nuevo tablero
        indiceMovimiento = 0;   // Reiniciar índice
        movimientos = null;     // Limpiar movimientos
        turnoActual = "negro";
        vista.actualizarTablero(); // Actualizar vista
    }

    /**
     * Aplica un movimiento en formato PGN al modelo Tablero.
     *
     * @param movimiento Movimiento en formato PGN.
     * @return True si el movimiento fue exitoso, False si no.
     */
    private boolean aplicarMovimiento(String movimiento) {
        // Elimina caracteres adicionales como '+' o '#'
        movimiento = movimiento.replaceAll("[+#]", "");

        try {
            if (movimiento.contains("O-O")) {
                return enrocar("corto");
            } else if (movimiento.contains("O-O-O")) {
                return enrocar("largo");
            } else if (movimiento.contains("x")) {
                return moverPiezaConCaptura(movimiento);
            } else if (movimiento.length() == 2) {
                return moverPiezaSimple(movimiento);
            } else if (movimiento.length() > 2) {
                char piezaChar = movimiento.charAt(0);
                String destino = movimiento.substring(1);
                return moverPiezaConDestino(piezaChar, destino);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean enrocar(String tipo) {
        try {
            String color = turnoActual; // Suponiendo que tienes una variable para el turno ("blanco" o "negro")

            // Intentar el enroque según el tipo especificado
            boolean exito = tablero.intentarEnroque(color, tipo);

            if (exito) {
                System.out.println("Enroque " + tipo + " exitoso para " + color + ".");
                alternarTurno();
            } else {
                System.out.println("No se pudo realizar el enroque " + tipo + " para " + color + ".");
            }
            return exito;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean moverPiezaConCaptura(String movimiento) {
        // Determinar la pieza involucrada en el movimiento (por defecto es peón)
        char tipoPieza = Character.isUpperCase(movimiento.charAt(0)) ? movimiento.charAt(0) : 'P';
        String destino = movimiento.substring(movimiento.length() - 2); // Últimos dos caracteres son el destino
        int filaDestino = convertirFila(destino.charAt(1));
        int columnaDestino = convertirColumna(destino.charAt(0));

        // Si se especifica columna o fila de origen, extraerla (opcional)
        char pistaOrigen = movimiento.length() > 3 ? movimiento.charAt(1) : 0;

        // Buscar todas las piezas posibles que puedan realizar el movimiento
        for (int fila = 0; fila < 8; fila++) {
            for (int columna = 0; columna < 8; columna++) {
                Pieza pieza = tablero.obtenerPieza(fila, columna);
                // Verificar si la pieza es del tipo y color correctos
                if (pieza != null && pieza.getColor().equals(turnoActual) && getCharPieza(pieza) == tipoPieza) {
                    // Verificar pistas de origen
                    if (pistaOrigen != 0 && pistaOrigen != 'x') {
                        if (Character.isDigit(pistaOrigen) && fila != convertirFila(pistaOrigen)) continue; // Fila origen
                        if (Character.isLetter(pistaOrigen) && columna != convertirColumna(pistaOrigen)) continue; // Columna origen
                    }

                    // Verificar si el movimiento es válido
                    if (pieza.movimientoValido(fila, columna, filaDestino, columnaDestino, tablero)) {
                        // Realizar el movimiento
                        tablero.moverPieza(fila, columna, filaDestino, columnaDestino);
                        alternarTurno();
                        return true;
                    }
                }
            }
        }

        // Si ninguna pieza válida pudo realizar el movimiento
        System.err.println("No se encontró una pieza válida para realizar la captura: " + movimiento);
        return false;
    }


    /**
     * Movimiento de una pieza sin especificar tipo (generalmente un peón).
     *
     * @param destino Cadena con la posición destino (e.g., "e4").
     * @return True si el movimiento fue exitoso.
     */
    private boolean moverPiezaSimple(String destino) {
        int fila = convertirFila(destino.charAt(1));
        int columna = convertirColumna(destino.charAt(0));

        // Buscar el peón que corresponde al turno actual
        for (int i = 0; i < 8; i++) {
            Pieza pieza = tablero.obtenerPieza(i, columna);
            if (pieza instanceof Peon && pieza.getColor().equals(turnoActual)) {
                // Validar el movimiento y mover la pieza si es válido
                if (pieza.movimientoValido(i, columna, fila, columna, tablero)) {
                    tablero.moverPieza(i, columna, fila, columna);
                    alternarTurno(); // Cambiar el turno después de mover
                    return true;
                }
            }
        }
        return false; // No se encontró una pieza válida para moverse
    }

    /**
     * Movimiento de una pieza específica.
     *
     * @param piezaChar Tipo de pieza (e.g., 'N' para caballo).
     * @param destino   Posición destino (e.g., "f3").
     * @return True si el movimiento fue exitoso.
     */

    private boolean moverPiezaConDestino(char piezaChar, String destino) {
        int fila = convertirFila(destino.charAt(1));
        int columna = convertirColumna(destino.charAt(0));

        System.out.println("Intentando mover " + piezaChar + " a " + destino + " (" + fila + ", " + columna + ")");

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieza pieza = tablero.obtenerPieza(i, j);

                // Verificar que la pieza no sea nula, que coincida con el carácter y el color del turno actual
                if (pieza != null && getCharPieza(pieza) == piezaChar && pieza.getColor().equals(turnoActual)) {
                    System.out.println("Encontrada pieza " + piezaChar + " en (" + i + ", " + j + ")");

                    // Verificar si el movimiento es válido
                    if (pieza.movimientoValido(i, j, fila, columna, tablero)) {
                        System.out.println("Movimiento válido. Moviendo...");
                        tablero.moverPieza(i, j, fila, columna);
                        alternarTurno();
                        return true;
                    } else {
                        System.out.println("Movimiento inválido para esta pieza.");
                    }
                }
            }
        }

        System.out.println("No se encontró una pieza válida del turno actual para mover.");
        return false;
    }


    private int convertirColumna(char columna) {
        columna = Character.toLowerCase(columna); // Convertir a minúscula
        int indice = columna - 'a';
        if (indice < 0 || indice >= 8) {
            throw new IllegalArgumentException("Columna inválida: " + columna);
        }
        return indice;
    }


    private int convertirFila(char fila) {

        int indice = 8 - (fila - '0');
        if (indice < 0 || indice >= 8) {
            throw new IllegalArgumentException("Fila inválida: " + fila);
        }
        return indice;
    }


    /**
     * Devuelve el carácter asociado a una pieza (e.g., 'N' para caballo).
     *
     * @param pieza Objeto de la clase Pieza.
     * @return Carácter asociado.
     */
    private char getCharPieza(Pieza pieza) {
        if (pieza instanceof Rey) return 'K';
        if (pieza instanceof Reina) return 'Q';
        if (pieza instanceof Torre) return 'R';
        if (pieza instanceof Alfil) return 'B';
        if (pieza instanceof Caballo) return 'N';
        if (pieza instanceof Peon) return 'P';
        return '?';
    }
    private void alternarTurno() {
        turnoActual = turnoActual.equals("negro") ? "blanco" : "negro";
    }
}
