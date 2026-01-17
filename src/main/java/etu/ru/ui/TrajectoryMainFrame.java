package etu.ru.ui;

import etu.ru.model.Trajectory;
import etu.ru.model.TrajectoryPoint;
import etu.ru.model.TrajectorySourceFile;
import etu.ru.service.TrajectoryFileService;
import etu.ru.service.TrajectoryParser;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class TrajectoryMainFrame extends JFrame {
    private final TrajectoryFileService fileService = new TrajectoryFileService();
    private final DefaultListModel<OpenedTrajectory> catalogModel = new DefaultListModel<>();
    private final JList<OpenedTrajectory> catalogList = new JList<>(catalogModel);
    private final JTextArea fileContentArea = new JTextArea();
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel catalogPathLabel = new JLabel("Каталог: -", SwingConstants.LEFT);
    private final JLabel filePathLabel = new JLabel("Файл: -", SwingConstants.LEFT);

    private final List<Path> recentFiles = new ArrayList<>();
    private JMenu recentMenu;

    public TrajectoryMainFrame() {
        super("Траектории");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setLayout(new BorderLayout());

        setJMenuBar(buildMenuBar());
        add(buildContentPanel(), BorderLayout.CENTER);

        configureCatalogList();
        configureTable();
        applySavedWindowBounds();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                saveWindowBounds();
            }
        });
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem openItem = new JMenuItem("Открыть...");
        openItem.addActionListener(event -> openFile());
        fileMenu.add(openItem);

        JMenuItem saveItem = new JMenuItem("Сохранить");
        saveItem.addActionListener(event -> saveSelected());
        fileMenu.add(saveItem);

        recentMenu = new JMenu("Открыть недавние");
        refreshRecentMenu();
        fileMenu.add(recentMenu);

        JMenuItem closeItem = new JMenuItem("Закрыть");
        closeItem.addActionListener(event -> closeSelected());
        fileMenu.add(closeItem);

        JMenuItem closeAllItem = new JMenuItem("Закрыть все");
        closeAllItem.addActionListener(event -> closeAll());
        fileMenu.add(closeAllItem);

        JMenu settingsMenu = new JMenu("Настройки");
        JMenuItem saveWindowItem = new JMenuItem("Сохранить положение окон");
        saveWindowItem.addActionListener(event -> {
            saveWindowBounds();
            JOptionPane.showMessageDialog(this, "Положение окна сохранено.", "Настройки", JOptionPane.INFORMATION_MESSAGE);
        });
        settingsMenu.add(saveWindowItem);

        menuBar.add(fileMenu);
        menuBar.add(settingsMenu);
        return menuBar;
    }

    private JPanel buildContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JSplitPane horizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        horizontalSplit.setResizeWeight(0.25);

        JPanel leftPanel = new JPanel(new BorderLayout(0, 6));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        leftPanel.add(buildCatalogPanel(), BorderLayout.CENTER);

        JPanel filePanel = new JPanel(new BorderLayout(0, 6));
        filePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        filePanel.add(filePathLabel, BorderLayout.NORTH);
        filePanel.add(new JScrollPane(fileContentArea), BorderLayout.CENTER);

        JSplitPane leftSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, leftPanel, filePanel);
        leftSplit.setResizeWeight(0.55);

        JPanel rightPanel = new JPanel(new BorderLayout(0, 6));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 8));

        JPanel tablePanel = new JPanel(new BorderLayout(0, 6));
        JLabel tableLabel = new JLabel("Таблица", SwingConstants.LEFT);
        tablePanel.add(tableLabel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel graphPanel = new JPanel(new BorderLayout());
        JLabel graphLabel = new JLabel("График", SwingConstants.LEFT);
        graphPanel.add(graphLabel, BorderLayout.NORTH);
        JLabel graphPlaceholder = new JLabel("Графики не подключены", SwingConstants.CENTER);
        graphPlaceholder.setBorder(BorderFactory.createDashedBorder(null));
        graphPanel.add(graphPlaceholder, BorderLayout.CENTER);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, graphPanel);
        rightSplit.setResizeWeight(0.55);

        rightPanel.add(rightSplit, BorderLayout.CENTER);

        horizontalSplit.setLeftComponent(leftSplit);
        horizontalSplit.setRightComponent(rightPanel);

        panel.add(horizontalSplit, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        JLabel title = new JLabel("Каталог", SwingConstants.LEFT);
        header.add(title, BorderLayout.NORTH);
        header.add(catalogPathLabel, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(new JScrollPane(catalogList), BorderLayout.CENTER);
        return panel;
    }

    private void configureCatalogList() {
        catalogList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catalogList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                java.awt.Component component = super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );
                if (value instanceof OpenedTrajectory) {
                    setText(((OpenedTrajectory) value).getDisplayName());
                }
                return component;
            }
        });
        catalogList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSelection();
            }
        });
    }

    private void configureTable() {
        tableModel.setColumnIdentifiers(new Object[]{
                "T, с", "X, м", "Y, м", "Z, м", "Vx, м/с", "Vy, м/с", "Vz, м/с"
        });
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setFillsViewportHeight(true);
    }

    private void openFile() {
        JFileChooser chooser = createTxtChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        try {
            TrajectorySourceFile sourceFile = fileService.open(path);
            Trajectory trajectory = TrajectoryParser.parse(fileService.asString(sourceFile), path);
            OpenedTrajectory opened = new OpenedTrajectory(path, sourceFile, trajectory);
            catalogModel.addElement(opened);
            catalogList.setSelectedValue(opened, true);
            registerRecentFile(path);
        } catch (IOException | IllegalArgumentException ex) {
            showError("Не удалось открыть файл: " + ex.getMessage());
        }
    }

    private void closeSelected() {
        int index = catalogList.getSelectedIndex();
        if (index < 0) {
            return;
        }
        catalogModel.remove(index);
        if (!catalogModel.isEmpty()) {
            catalogList.setSelectedIndex(Math.min(index, catalogModel.size() - 1));
        } else {
            clearViews();
        }
    }

    private void closeAll() {
        catalogModel.clear();
        clearViews();
    }

    private void saveSelected() {
        int index = catalogList.getSelectedIndex();
        if (index < 0) {
            showError("Нет выбранного файла для сохранения.");
            return;
        }
        OpenedTrajectory selected = catalogModel.getElementAt(index);
        Path path = selected.getPath();
        String content = fileContentArea.getText();
        try {
            TrajectorySourceFile sourceFile = fileService.save(path, content);
            Trajectory trajectory = TrajectoryParser.parse(content, path);
            OpenedTrajectory updated = new OpenedTrajectory(path, sourceFile, trajectory);
            catalogModel.set(index, updated);
            catalogList.setSelectedIndex(index);
            System.out.println("Файл сохранен: " + path.toAbsolutePath());
        } catch (IOException | IllegalArgumentException ex) {
            showError("Не удалось сохранить файл: " + ex.getMessage());
        }
    }

    private void updateSelection() {
        OpenedTrajectory selected = catalogList.getSelectedValue();
        if (selected == null) {
            clearViews();
            return;
        }
        catalogPathLabel.setText("Каталог: " + selected.getPath().getParent());
        filePathLabel.setText("Файл: " + selected.getPath().toAbsolutePath());
        fileContentArea.setText(fileService.asString(selected.getSourceFile()));
        updateTable(selected.getTrajectory());
        setTitle("Траектории — " + selected.getDisplayName());
    }

    private void updateTable(Trajectory trajectory) {
        tableModel.setRowCount(0);
        for (TrajectoryPoint point : trajectory.getPoints()) {
            tableModel.addRow(new Object[]{
                    point.getT(),
                    point.getX(),
                    point.getY(),
                    point.getZ(),
                    point.getDeltaX(),
                    point.getDeltaY(),
                    point.getDeltaZ()
            });
        }
    }

    private void clearViews() {
        catalogPathLabel.setText("Каталог: -");
        filePathLabel.setText("Файл: -");
        fileContentArea.setText("");
        tableModel.setRowCount(0);
        setTitle("Траектории");
    }

    private void registerRecentFile(Path path) {
        recentFiles.remove(path);
        recentFiles.add(0, path);
        while (recentFiles.size() > 5) {
            recentFiles.remove(recentFiles.size() - 1);
        }
        refreshRecentMenu();
    }

    private void refreshRecentMenu() {
        if (recentMenu == null) {
            return;
        }
        recentMenu.removeAll();
        if (recentFiles.isEmpty()) {
            JMenuItem empty = new JMenuItem("Нет данных");
            empty.setEnabled(false);
            recentMenu.add(empty);
            return;
        }
        for (Path path : recentFiles) {
            JMenuItem item = new JMenuItem(path.getFileName().toString());
            item.addActionListener(event -> openRecent(path));
            recentMenu.add(item);
        }
    }

    private void openRecent(Path path) {
        try {
            TrajectorySourceFile sourceFile = fileService.open(path);
            Trajectory trajectory = TrajectoryParser.parse(fileService.asString(sourceFile), path);
            OpenedTrajectory opened = new OpenedTrajectory(path, sourceFile, trajectory);
            catalogModel.addElement(opened);
            catalogList.setSelectedValue(opened, true);
        } catch (IOException | IllegalArgumentException ex) {
            showError("Не удалось открыть файл: " + ex.getMessage());
        }
    }

    private JFileChooser createTxtChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        return chooser;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private void applySavedWindowBounds() {
        Preferences prefs = Preferences.userNodeForPackage(TrajectoryMainFrame.class);
        int width = prefs.getInt("window.width", 1200);
        int height = prefs.getInt("window.height", 800);
        int x = prefs.getInt("window.x", -1);
        int y = prefs.getInt("window.y", -1);
        setSize(width, height);
        if (x >= 0 && y >= 0) {
            setLocation(x, y);
        } else {
            setLocationRelativeTo(null);
        }
    }

    private void saveWindowBounds() {
        Preferences prefs = Preferences.userNodeForPackage(TrajectoryMainFrame.class);
        prefs.putInt("window.width", getWidth());
        prefs.putInt("window.height", getHeight());
        prefs.putInt("window.x", getX());
        prefs.putInt("window.y", getY());
    }

    private static class OpenedTrajectory {
        private final Path path;
        private final TrajectorySourceFile sourceFile;
        private final Trajectory trajectory;

        private OpenedTrajectory(Path path, TrajectorySourceFile sourceFile, Trajectory trajectory) {
            this.path = path;
            this.sourceFile = sourceFile;
            this.trajectory = trajectory;
        }

        private Path getPath() {
            return path;
        }

        private TrajectorySourceFile getSourceFile() {
            return sourceFile;
        }

        private Trajectory getTrajectory() {
            return trajectory;
        }

        private String getDisplayName() {
            return path.getFileName().toString();
        }
    }
}
