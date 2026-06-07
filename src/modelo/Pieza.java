package modelo;

    public abstract class Pieza {
        protected String color;
        protected boolean movido;
        public Pieza(String color) {
            this.color = color;
            this.movido = false;
        }

        public String getColor() {
            return color;
        }

        public boolean haSidoMovida() {
            return movido;
        }

        // Método que marca la pieza como movida
        public void marcarComoMovida() {
            this.movido = true;
        }

        // Método abstracto para validar movimientos
        public abstract boolean movimientoValido(int filaInicio, int colInicio, int filaDestino, int colDestino, Tablero tablero);
    }

