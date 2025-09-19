import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class JuegoPanel extends JPanel implements ActionListener {

    static final int ANCHO = 600;
    static final int ALTO = 600;
    static final int TAM_CASILLA = 25;
    static final int TOTAL_CASILLAS = (ANCHO * ALTO) / (TAM_CASILLA * TAM_CASILLA);

    final int[] x = new int[TOTAL_CASILLAS];
    final int[] y = new int[TOTAL_CASILLAS];


    int partesSerpiente = 3;
    int manzanaX;
    int manzanaY;
    int puntos = 0;
    int vidas = 3; // 🔥 número de vidas


    char direccion = 'R';
    boolean corriendo = false;
    boolean pausado = false; // 🔥 controla si el juego está en pausa

    Timer timer;
    Random random;

    // Imagen de fondo (la textura de la serpiente)
    Image background;

    public JuegoPanel(Image background) {
        if (background != null) {
            // 🔥 Escalar imagen a tamaño del tablero
            this.background = background.getScaledInstance(ANCHO, ALTO, Image.SCALE_SMOOTH);
        } else {
            this.background = null;
        }

        random = new Random();
        this.setPreferredSize(new Dimension(ANCHO, ALTO));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MiKeyAdapter());
        iniciarJuego();
    }


    public void iniciarJuego() {
        nuevaManzana();
        corriendo = true;
        timer = new Timer(150, this);
        timer.start();
    }

    public void nuevaManzana() {
        manzanaX = random.nextInt(ANCHO / TAM_CASILLA) * TAM_CASILLA;
        manzanaY = random.nextInt(ALTO / TAM_CASILLA) * TAM_CASILLA;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 🔥 Pintamos todo de negro (tapamos el mapa completo)
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, ANCHO, ALTO);

        dibujar(g);
    }

    public void dibujar(Graphics g) {
        if (corriendo) {
            // Dibujar la manzana
            g.setColor(Color.RED);
            g.fillOval(manzanaX, manzanaY, TAM_CASILLA, TAM_CASILLA);

            // Dibujar la serpiente con textura de la imagen
            for (int i = 0; i < partesSerpiente; i++) {
                if (background != null) {
                    g.drawImage(
                            background,
                            x[i], y[i], x[i] + TAM_CASILLA, y[i] + TAM_CASILLA, // destino
                            x[i], y[i], x[i] + TAM_CASILLA, y[i] + TAM_CASILLA, // fuente
                            this
                    );
                    if (pausado) {
                        g.setColor(Color.YELLOW);
                        g.setFont(new Font("Arial", Font.BOLD, 40));
                        g.drawString("PAUSA", ANCHO / 2 - 80, ALTO / 2);
                    }

                } else {
                    g.setColor(i == 0 ? Color.GREEN : new Color(45, 180, 0));
                    g.fillRect(x[i], y[i], TAM_CASILLA, TAM_CASILLA);
                }
            }

            // Dibujar puntaje
            // 🔥 Mostrar vidas
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Puntos: " + puntos, 10, 20);
            g.drawString("Vidas: " + vidas, ANCHO - 100, 20);


        } else {
            gameOver(g);
        }
    }

    public void mover() {
        for (int i = partesSerpiente; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direccion) {
            case 'U': y[0] -= TAM_CASILLA; break;
            case 'D': y[0] += TAM_CASILLA; break;
            case 'L': x[0] -= TAM_CASILLA; break;
            case 'R': x[0] += TAM_CASILLA; break;
        }
    }

    public void checarManzana() {
        if (x[0] == manzanaX && y[0] == manzanaY) {
            partesSerpiente++;
            puntos++;
            nuevaManzana();
        }
    }
    private void reiniciarPosicion() {
        // reubicar cabeza
        x[0] = ANCHO / 2;
        y[0] = ALTO / 2;

        // reubicar el resto de segmentos alrededor de la cabeza
        for (int i = 1; i < partesSerpiente; i++) {
            x[i] = x[0] - (i * TAM_CASILLA);
            y[i] = y[0];
        }

        direccion = 'R'; // empezar hacia la derecha
        nuevaManzana();
    }

    private void reiniciarRonda() {
        partesSerpiente = 3;
        direccion = 'R';
        for (int i = 0; i < TOTAL_CASILLAS; i++) {
            x[i] = 0;
            y[i] = 0;
        }
        x[0] = 100; // posición inicial
        y[0] = 100;
        nuevaManzana();
    }


    public void checarColisiones() {
        boolean perdio = false;

        // Colisión con el cuerpo
        for (int i = partesSerpiente; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                perdio = true;
            }
        }

        // Colisión con bordes
        if (x[0] < 0 || x[0] >= ANCHO || y[0] < 0 || y[0] >= ALTO) {
            perdio = true;
        }

        if (perdio) {
            vidas--; // 🔥 perder vida
            if (vidas > 0) {
                reiniciarPosicion(); // ahora solo reubicar, no resetear tamaño
            } else {
                corriendo = false;
                timer.stop();
            }
        }
    }



    public void gameOver(Graphics g) {
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("GAME OVER", ANCHO / 4, ALTO / 2);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Puntos: " + puntos, ANCHO / 2 - 40, ALTO / 2 + 40);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (corriendo && !pausado) {
            mover();
            checarManzana();
            checarColisiones();
        }
        repaint();
    }


    public class MiKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direccion != 'R' && !pausado) direccion = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direccion != 'L' && !pausado) direccion = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if (direccion != 'D' && !pausado) direccion = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direccion != 'U' && !pausado) direccion = 'D';
                    break;
                case KeyEvent.VK_SPACE:
                    pausado = !pausado; // 🔥 alternar pausa
                    break;
            }
        }
    }

}
