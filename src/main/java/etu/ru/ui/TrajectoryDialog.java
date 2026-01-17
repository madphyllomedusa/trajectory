package etu.ru.ui;

import etu.ru.model.Trajectory;
import etu.ru.model.TrajectorySourceFile;
import etu.ru.service.TrajectoryFileService;
import etu.ru.service.TrajectoryParser;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Path;

public class TrajectoryDialog extends JDialog {
    private final TrajectoryFileService fileService = new TrajectoryFileService();
    private final JTextArea textArea = new JTextArea();
    private final JLabel fileLabel = new JLabel("Файл: не выбран", SwingConstants.LEFT);

    private Path currentPath;
    private TrajectorySourceFile currentSourceFile;

    public TrajectoryDialog(JFrame owner) {
        super(owner, "Работа с траекторией", true);
        setPreferredSize(new Dimension(800, 500));
        setLayout(new BorderLayout(8, 8));

        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        header.add(fileLabel, BorderLayout.CENTER);
        header.add(createButtonPanel(), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        textArea.setTabSize(2);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));

        JButton openButton = new JButton("Открыть");
        openButton.addActionListener(event -> openFile());
        panel.add(openButton);

        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(event -> saveFile());
        panel.add(saveButton);

        JButton renameButton = new JButton("Переименовать");
        renameButton.addActionListener(event -> renameFile());
        panel.add(renameButton);

        JButton parseButton = new JButton("Парсить");
        parseButton.addActionListener(event -> parseTrajectory());
        panel.add(parseButton);

        return panel;
    }

    private void openFile() {
        JFileChooser chooser = createTxtChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        try {
            currentSourceFile = fileService.open(path);
            currentPath = path;
            textArea.setText(fileService.asString(currentSourceFile));
            updateFileLabel();
        } catch (IOException ex) {
            showError("Не удалось открыть файл: " + ex.getMessage());
        }
    }

    private void saveFile() {
        try {
            if (currentPath == null) {
                JFileChooser chooser = createTxtChooser();
                if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                    return;
                }
                currentPath = ensureTxtExtension(chooser.getSelectedFile().toPath());
            }
            currentSourceFile = fileService.save(currentPath, textArea.getText());
            updateFileLabel();
        } catch (IOException ex) {
            showError("Не удалось сохранить файл: " + ex.getMessage());
        }
    }

    private void renameFile() {
        if (currentPath == null) {
            showError("Сначала откройте файл.");
            return;
        }
        String newName = JOptionPane.showInputDialog(this, "Новое имя файла:", currentPath.getFileName().toString());
        if (newName == null || newName.trim().isEmpty()) {
            return;
        }
        try {
            String normalized = newName.trim();
            if (!normalized.toLowerCase().endsWith(".txt")) {
                normalized = normalized + ".txt";
            }
            currentPath = fileService.rename(currentPath, normalized);
            currentSourceFile = fileService.open(currentPath);
            updateFileLabel();
        } catch (IOException ex) {
            showError("Не удалось переименовать файл: " + ex.getMessage());
        }
    }

    private void parseTrajectory() {
        String content = textArea.getText();
        if (content.trim().isEmpty()) {
            showError("Нет данных для парсинга.");
            return;
        }
        try {
            Trajectory trajectory = TrajectoryParser.parse(content, currentPath);
            trajectory.setTrajectorySourceFile(currentSourceFile);
            String message = "Точек: " + trajectory.getPoints().size()
                    + "\nИмя: " + trajectory.getName()
                    + "\nID: " + trajectory.getId();
            JOptionPane.showMessageDialog(this, message, "Парсинг выполнен", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            showError("Ошибка парсинга: " + ex.getMessage());
        }
    }

    private JFileChooser createTxtChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        return chooser;
    }

    private Path ensureTxtExtension(Path path) {
        String name = path.getFileName().toString();
        if (name.toLowerCase().endsWith(".txt")) {
            return path;
        }
        return path.resolveSibling(name + ".txt");
    }

    private void updateFileLabel() {
        if (currentPath == null) {
            fileLabel.setText("Файл: не выбран");
        } else {
            fileLabel.setText("Файл: " + currentPath.toAbsolutePath());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
