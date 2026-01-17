package etu.ru;

import etu.ru.ui.TrajectoryDialog;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Trajectory");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            TrajectoryDialog dialog = new TrajectoryDialog(frame);
            dialog.setVisible(true);
        });
    }
}
