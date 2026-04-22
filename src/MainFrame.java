package geometry;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Locale;

/**
 * Главное окно приложения с меню управления.
 */
public class MainFrame extends JFrame {
    private static final int MAX_POINTS = 10000;
    private final DrawingPanel drawingPanel = new DrawingPanel();

    public MainFrame() {
        super("Максимальный отрезок в прямоугольнике");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 800);
        setLocationRelativeTo(null);
        add(drawingPanel, BorderLayout.CENTER);
        createApplicationMenu();
    }

    private void createApplicationMenu() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createExitButton());
        menuBar.add(createFileMenu());
        menuBar.add(createMouseMenu());
        menuBar.add(createManualMenu());
        menuBar.add(createClearMenu());
        menuBar.add(createSolveMenu());
        setJMenuBar(menuBar);
    }

    private JButton createExitButton() {
        JButton exit = new JButton("Выход");
        exit.addActionListener(e -> System.exit(0));
        return exit;
    }

    private JMenu createFileMenu() {
        JMenu file = new JMenu("Файл");
        JMenuItem loadPts = new JMenuItem("Загрузить точки из файла...");
        loadPts.addActionListener(e -> loadPointsFromFile());
        JMenuItem loadRect = new JMenuItem("Загрузить прямоугольник из файла...");
        loadRect.addActionListener(e -> loadRectangleFromFile());
        file.add(loadPts); file.add(loadRect);
        return file;
    }

    private JMenu createMouseMenu() {
        JMenu mouse = new JMenu("Ввод мышью");
        JMenuItem ptsMode = new JMenuItem("Режим: Добавление точек");
        ptsMode.addActionListener(e -> drawingPanel.setModePoints());
        JMenuItem rectMode = new JMenuItem("Режим: Построение прямоугольника");
        rectMode.addActionListener(e -> drawingPanel.setModeRectangle());
        mouse.add(ptsMode); mouse.add(rectMode);
        return mouse;
    }

    private JMenu createManualMenu() {
        JMenu manual = new JMenu("Ввод вручную");
        JMenuItem manualPts = new JMenuItem("Добавить точки...");
        manualPts.addActionListener(e -> showManualPointsDialog());
        JMenuItem manualRect = new JMenuItem("Задать прямоугольник...");
        manualRect.addActionListener(e -> showManualRectangleDialog());
        manual.add(manualPts); manual.add(manualRect);
        return manual;
    }

    private JMenu createClearMenu() {
        JMenu clear = new JMenu("Очистка");
        JMenuItem clearPts = new JMenuItem("Очистить точки");
        clearPts.addActionListener(e -> drawingPanel.clearPoints());
        JMenuItem clearRect = new JMenuItem("Очистить прямоугольник");
        clearRect.addActionListener(e -> drawingPanel.clearRectangle());
        JMenuItem clearAll = new JMenuItem("Очистить всё");
        clearAll.addActionListener(e -> drawingPanel.clearAll());
        clear.add(clearPts); clear.add(clearRect);
        clear.addSeparator(); clear.add(clearAll);
        return clear;
    }

    private JMenu createSolveMenu() {
        JMenu solve = new JMenu("Решение");
        JMenuItem solveItem = new JMenuItem("Найти максимальный отрезок");
        solveItem.addActionListener(e -> drawingPanel.solve());
        solve.add(solveItem);
        return solve;
    }

    // ==================== ДИАЛОГИ И ЗАГРУЗКА ====================

    private void showManualPointsDialog() {
        if (drawingPanel.getPointsCount() >= MAX_POINTS) {
            JOptionPane.showMessageDialog(this, "Достигнут лимит точек.", "Лимит", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextArea textArea = new JTextArea(10, 30);
        textArea.setText("Введите координаты точек (каждая с новой строки):\n");
        textArea.append("Формат: x y\nПример:\n100 200\n300 400\n-150 350\n");
        JScrollPane scroll = new JScrollPane(textArea);
        int result = JOptionPane.showConfirmDialog(this, scroll, "Ввод точек вручную", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                List<Point2D> parsedPoints = parsePointsFromText(textArea.getText());
                if (!parsedPoints.isEmpty()) {
                    int added = drawingPanel.addPoints(parsedPoints);
                    JOptionPane.showMessageDialog(this, "Успешно добавлено " + added + " точек.", "Результат", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка ввода.", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private List<Point2D> parsePointsFromText(String input) {
        List<Point2D> result = new ArrayList<>();
        Scanner scanner = new Scanner(input);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || line.startsWith("Введите") || line.startsWith("Формат") || line.startsWith("Пример")) continue;
            String[] parts = line.replace(',', '.').split("\\s+");
            if (parts.length >= 2) {
                try {
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    result.add(new Point2D(x, y));
                } catch (NumberFormatException ignored) {}
            }
        }
        return result;
    }

    private void showManualRectangleDialog() {
        JTextField ax = new JTextField("0", 8), ay = new JTextField("0", 8);
        JTextField bx = new JTextField("200", 8), by = new JTextField("0", 8);
        JTextField px = new JTextField("100", 8), py = new JTextField("150", 8);
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        addLabeledField(panel, gbc, "Вершина A:", ax, ay, 0);
        addLabeledField(panel, gbc, "Вершина B:", bx, by, 1);
        addLabeledField(panel, gbc, "Точка на противоположной:", px, py, 2);

        int result = JOptionPane.showConfirmDialog(this, panel, "Ввод прямоугольника вручную", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Point2D a = parseField(ax, ay);
                Point2D b = parseField(bx, by);
                Point2D p = parseField(px, py);
                drawingPanel.setRectangle(a, b, p);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Введите корректные числа во все поля.", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Point2D parseField(JTextField fx, JTextField fy) throws NumberFormatException {
        double x = Double.parseDouble(fx.getText().trim().replace(',', '.'));
        double y = Double.parseDouble(fy.getText().trim().replace(',', '.'));
        return new Point2D(x, y);
    }

    private void addLabeledField(JPanel panel, GridBagConstraints gbc, String label, JTextField fx, JTextField fy, int row) {
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; panel.add(new JLabel("X:"), gbc); gbc.gridx = 2; panel.add(fx, gbc);
        gbc.gridx = 3; panel.add(new JLabel("Y:"), gbc); gbc.gridx = 4; panel.add(fy, gbc);
    }

    private void loadPointsFromFile() {
        JFileChooser chooser = new JFileChooser(".");
        chooser.setDialogTitle("Выберите файл с точками");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (file == null || !file.exists() || !file.canRead()) {
            JOptionPane.showMessageDialog(this, "Файл не найден или недоступен.", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Point2D> loadedPoints = new ArrayList<>();
        int slotsLeft = MAX_POINTS - drawingPanel.getPointsCount();

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine() && loadedPoints.size() < slotsLeft) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.replace(',', '.').split("\\s+");
                if (parts.length >= 2) {
                    try {
                        double x = Double.parseDouble(parts[0]);
                        double y = Double.parseDouble(parts[1]);
                        loadedPoints.add(new Point2D(x, y));
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка чтения файла.", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (loadedPoints.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Файл не содержит корректных данных.", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int added = drawingPanel.addPoints(loadedPoints);
        JOptionPane.showMessageDialog(this, "Успешно добавлено " + added + " точек.", "Результат", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadRectangleFromFile() {
        JFileChooser chooser = new JFileChooser(".");
        chooser.setDialogTitle("Выберите файл с прямоугольником");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (file == null || !file.exists() || !file.canRead()) {
            JOptionPane.showMessageDialog(this, "Файл не найден или недоступен.", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            scanner.useLocale(Locale.US);

            List<String> lines = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty() && !line.startsWith("#")) lines.add(line);
            }

            if (lines.size() != 3) {
                JOptionPane.showMessageDialog(this, "Некорректный формат файла. Требуется ровно 3 строки с координатами.", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double[] coords = new double[6];
            for (int i = 0; i < 3; i++) {
                String[] parts = lines.get(i).replace(',', '.').split("\\s+");
                if (parts.length < 2) throw new NumberFormatException();
                coords[i * 2] = Double.parseDouble(parts[0]);
                coords[i * 2 + 1] = Double.parseDouble(parts[1]);
            }

            drawingPanel.setRectangle(new Point2D(coords[0], coords[1]), new Point2D(coords[2], coords[3]), new Point2D(coords[4], coords[5]));
            JOptionPane.showMessageDialog(this, "Прямоугольник загружен.", "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка чтения файла или некорректные числа.", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}