import javax.swing.*;
import java.awt.*;

public class SnakeGame {
    public static void main(String[] args) {
        // 🔥 Selector de imagen
        JFileChooser fileChooser = new JFileChooser();
        Image background = null;
        if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            background = new ImageIcon(fileChooser.getSelectedFile().getAbsolutePath()).getImage();
        }

        JFrame ventana = new JFrame("Juego Snake 🐍");
        JuegoPanel panel = new JuegoPanel(background);

        ventana.add(panel);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setResizable(false);
        ventana.pack();
        ventana.setVisible(true);
        ventana.setLocationRelativeTo(null);
    }
}
