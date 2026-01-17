package etu.ru;

import etu.ru.ui.TrajectoryMainFrame;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TrajectoryMainFrame frame = new TrajectoryMainFrame();
            frame.setVisible(true);
        });
    }
}
