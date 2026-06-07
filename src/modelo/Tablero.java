package modelo;

public class Tablero {
    private Pieza[][] casillas;

    public Tablero() {
        casillas = new Pieza[8][8];
        inicializarTablero();
    }

    private void inicializarTablero() {
        // Inicializa piezas blancas
        casillas[0][0] = new Torre("blanco");
        casillas[0][1] = new Caballo("blanco");
        casillas[0][2] = new Alfil("blanco");
        casillas[0][3] = new Reina("blanco");
        casillas[0][4] = new Rey("blanco");
        casillas[0][5] = new Alfil("blanco");
        casillas[0][6] = new Caballo("blanco");
        casillas[0][7] = new Torre("blanco");
        for (int i = 0; i < 8; i++) {
            casillas[1][i] = new Peon("blanco");
        }

        // Inicializa piezas negras
        casillas[7][0] = new Torre("negro");
        casillas[7][1] = new Caballo("negro");
        casillas[7][2] = new Alfil("negro");
        casillas[7][3] = new Reina("negro");
        casillas[7][4] = new Rey("negro");
        casillas[7][5] = new Alfil("negro");
        casillas[7][6] = new Caballo("negro");
        casillas[7][7] = new Torre("negro");
        for (int i = 0; i < 8; i++) {
            casillas[6][i] = new Peon("negro");
        }
    }

    public boolean moverPieza(int filaInicio, int colInicio, int filaDestino, int colDestino) {
        Pieza pieza = casillas[filaInicio][colInicio];
        if (pieza == null) {
            System.out.println("No hay pieza en la posición inicial.");
            return false;
        }

        if (pieza.movimientoValido(filaInicio, colInicio, filaDestino, colDestino, this)) {
            // Mover la pieza
            casillas[filaDestino][colDestino] = pieza;
            casillas[filaInicio][colInicio] = null;
            pieza.marcarComoMovida();
            return true;
        } else {
            System.out.println("Movimiento inválido.");
            return false;
        }
    }

    public Pieza obtenerPieza(int fila, int columna) {
        return casillas[fila][columna];
    }


    public boolean intentarEnroque(String color, String tipo) {
        int fila = color.equals("blanco") ? 0 : 7;
        Rey rey = (Rey) casillas[fila][4];

        // Verificar que el rey no se haya movido
        if (rey == null || rey.haSidoMovida()) {
            System.out.println("El rey no puede realizar enroque.");
            return false;
        }

        // Verificar enroque corto o largo
        int colReyDestino, colTorreOrigen, colTorreDestino;
        if (tipo.equals("corto")) {
            colReyDestino = 6;
            colTorreOrigen = 7;
            colTorreDestino = 5;
        } else if (tipo.equals("largo")) {
            colReyDestino = 2;
            colTorreOrigen = 0;
            colTorreDestino = 3;
        } else {
            System.out.println("Tipo de enroque inválido.");
            return false;
        }

        // Verificar que la torre no se haya movido
        Torre torre = (Torre) casillas[fila][colTorreOrigen];
        if (torre == null || torre.haSidoMovida()) {
            System.out.println("La torre no puede realizar enroque.");
            return false;
        }

        // Verificar que las casillas entre el rey y la torre estén libres
        if (!verificarEspaciosLibres(fila, colReyDestino)) {
            System.out.println("El camino entre el rey y la torre no está libre.");
            return false;
        }

        // Verificar que ninguna casilla esté bajo ataque
        if (verificarCasillasBajoAtaque(fila, colReyDestino, color)) {
            System.out.println("Una casilla en el camino del enroque está bajo ataque.");
            return false;
        }

        // Realizar el enroque
        return enroqueRey(color, fila, colReyDestino, colTorreOrigen, colTorreDestino);
    }

    private boolean verificarEspaciosLibres(int fila, int colReyDestino) {
        int colInicio = Math.min(4, colReyDestino);
        int colFinal = Math.max(4, colReyDestino);

        for (int col = colInicio + 1; col < colFinal; col++) {
            if (casillas[fila][col] != null) {
                return false;
            }
        }
        return true;
    }

    private boolean verificarCasillasBajoAtaque(int fila, int colReyDestino, String color) {
        int colInicio = Math.min(4, colReyDestino);
        int colFinal = Math.max(4, colReyDestino);

        for (int col = colInicio; col <= colFinal; col++) {
            if (esCasillaBajoAtaque(fila, col, color)) {
                return true;
            }
        }
        return false;
    }

    private boolean enroqueRey(String color, int fila, int colReyDestino, int colTorreOrigen, int colTorreDestino) {
        casillas[fila][colReyDestino] = casillas[fila][4];
        casillas[fila][4] = null;

        casillas[fila][colTorreDestino] = casillas[fila][colTorreOrigen];
        casillas[fila][colTorreOrigen] = null;

        ((Rey) casillas[fila][colReyDestino]).marcarComoMovida();
        ((Torre) casillas[fila][colTorreDestino]).marcarComoMovida();

        return true;
    }

    public boolean esCasillaBajoAtaque(int fila, int columna, String color) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieza pieza = casillas[i][j];
                if (pieza != null && !pieza.getColor().equals(color)) {
                    if (pieza.movimientoValido(i, j, fila, columna, this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
