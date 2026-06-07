package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import modelo.*;
import controlador.*;

public class Vista extends JFrame {

    private JPanel tableroPanel;
    private JButton avanzarMovimientoBtn;
    private JButton reiniciarBtn;
    private JButton cargarPgnBtn;
    private JTextArea pgnTextArea;
    private JLabel[][] casillas;

    private Controlador controlador; // Controlador para manejar la lógica

    public Vista() {
        setTitle("Ajedrez");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());

        // Crear el modelo y el controlador
        Tablero tablero = new Tablero();
        pgnReader pgnReader = new pgnReader();
        controlador = new Controlador(tablero, this, pgnReader);

        inicializarVista();

        setVisible(true);
    }

    // Inicializa los componentes de la vista
    private void inicializarVista() {
        // Crear el tablero visual
        tableroPanel = new JPanel();
        tableroPanel.setLayout(new GridLayout(8, 8));
        casillas = new JLabel[8][8];

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                JLabel casilla = new JLabel();
                casilla.setHorizontalAlignment(SwingConstants.CENTER);
                casilla.setOpaque(true);
                casilla.setBackground((i + j) % 2 == 0 ? Color.WHITE : Color.GRAY);
                casilla.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                casillas[i][j] = casilla;
                tableroPanel.add(casilla);
            }
        }

        actualizarTablero();

        // Área de texto para el PGN
        pgnTextArea = new JTextArea(5, 20);
        pgnTextArea.setLineWrap(true);
        pgnTextArea.setWrapStyleWord(true);
        JScrollPane pgnScrollPane = new JScrollPane(pgnTextArea);

        // Botones
        JPanel botonesPanel = new JPanel();
        botonesPanel.setLayout(new FlowLayout());

        cargarPgnBtn = new JButton("Cargar PGN");
        cargarPgnBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarMovimientos();
            }
        });

        avanzarMovimientoBtn = new JButton("Avanzar Movimiento");
        avanzarMovimientoBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                avanzarMovimiento();
            }
        });

        reiniciarBtn = new JButton("Reiniciar");
        reiniciarBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reiniciarPartida();
            }
        });

        botonesPanel.add(cargarPgnBtn);
        botonesPanel.add(avanzarMovimientoBtn);
        botonesPanel.add(reiniciarBtn);

        // Panel principal
        JPanel principalPanel = new JPanel();
        principalPanel.setLayout(new BorderLayout());
        principalPanel.add(tableroPanel, BorderLayout.CENTER);
        principalPanel.add(botonesPanel, BorderLayout.SOUTH);

        add(principalPanel, BorderLayout.CENTER);
        add(pgnScrollPane, BorderLayout.EAST);
    }

    // Actualiza la vista del tablero según el estado actual
    public void actualizarTablero() {
        Tablero tablero = controlador.getTablero(); // Obtener el estado actual del tablero
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieza pieza = tablero.obtenerPieza(i, j);
                if (pieza != null) {
                    casillas[i][j].setText(getSimboloPieza(pieza));
                } else {
                    casillas[i][j].setText("");
                }
            }
        }
    }

    // Devuelve un símbolo unicode o texto representando la pieza
    private String getSimboloPieza(Pieza pieza) {
        String color = pieza.getColor();
        if (pieza instanceof Rey) return color.equals("blanco") ? "♔" : "♚";
        if (pieza instanceof Reina) return color.equals("blanco") ? "♕" : "♛";
        if (pieza instanceof Torre) return color.equals("blanco") ? "♖" : "♜";
        if (pieza instanceof Alfil) return color.equals("blanco") ? "♗" : "♝";
        if (pieza instanceof Caballo) return color.equals("blanco") ? "♘" : "♞";
        if (pieza instanceof Peon) return color.equals("blanco") ? "♙" : "♟";
        return "?";
    }

    // Lógica para cargar movimientos desde el texto del PGN
    private void cargarMovimientos() {
        String pgnTexto = pgnTextArea.getText().trim();
        if (pgnTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, introduce texto PGN.");
            return;
        }

        controlador.cargarMovimientos(pgnTexto); // Pasar los movimientos al controlador
        JOptionPane.showMessageDialog(this, "Movimientos cargados correctamente.");
    }

    // Lógica para avanzar un movimiento
    private void avanzarMovimiento() {
        if (!controlador.avanzarMovimiento()) {
            JOptionPane.showMessageDialog(this, "No hay más movimientos por avanzar.");
        }
    }
 
    // Reinicia la partida al estado inicial
    private void reiniciarPartida() {
        controlador.reiniciarPartida();
        actualizarTablero();
        pgnTextArea.setText("");
    }

    public static void main(String[] args) {
        new Vista();
    }
}
