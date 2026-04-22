package geometry;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Главная панель для отрисовки, управления мышью и алгоритма решения.
 * Реализует входные и выходные потоки данных согласно диаграмме.
 */
public class DrawingPanel extends JPanel {
    // Константы
    private static final int MODE_POINTS = 0;
    private static final int MODE_RECTANGLE = 1;
    private static final int MAX_POINTS = 10000; // Лимит точек

    // Состояние данных
    private final List<Point2D> points = new ArrayList<>();
    private Rectangle rectangle = null;
    private final CoordinateTransformer transformer = new CoordinateTransformer();

    // Результаты решения (Выходные данные)
    private Point2D solutionP1, solutionP2;
    private Point2D solutionI1, solutionI2;
    private double maxLength = 0.0;

    // Состояние UI
    private Point lastDragPoint = null;
    private int mode = MODE_POINTS;

    // Состояние построения прямоугольника
    private Point2D rectPointA, rectPointB;
    private int rectStep = 0;

    public DrawingPanel() {
        setBackground(Color.WHITE);
        setupMouse();
        transformer.setPanelSize(800, 600);
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ====================

    /**
     * Округление до сотых (для вывода в интерфейс)
     */
    private double round(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private String formatNum(double val) {
        return String.format(Locale.US, "%.2f", val);
    }

    private void showLimitWarning() {
        JOptionPane.showMessageDialog(this,
                "Достигнут лимит в " + MAX_POINTS + " точек.\n" +
                        "Удалите часть точек или очистите всё.",
                "Лимит точек", JOptionPane.WARNING_MESSAGE);
    }

    // ==================== МЫШЬ И ВВОД ====================

    private void setupMouse() {
        MouseAdapter handler = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) handleLeftClick(e.getPoint());
            }
            @Override public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    lastDragPoint = e.getPoint();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    lastDragPoint = null;
                    setCursor(Cursor.getDefaultCursor());
                }
            }
            @Override public void mouseDragged(MouseEvent e) {
                if (lastDragPoint != null && SwingUtilities.isRightMouseButton(e)) {
                    Point2D from = transformer.convertScreenToMath(lastDragPoint);
                    Point2D to = transformer.convertScreenToMath(e.getPoint());
                    transformer.applyPan(from.xCoordinate - to.xCoordinate,
                            from.yCoordinate - to.yCoordinate);
                    lastDragPoint = e.getPoint();
                    repaint();
                }
            }
            @Override public void mouseWheelMoved(MouseWheelEvent e) {
                double factor = e.getPreciseWheelRotation() > 0 ? 1.1 : 0.9;
                transformer.applyZoom(factor);
                repaint();
            }
        };
        addMouseListener(handler);
        addMouseMotionListener(handler);
        addMouseWheelListener(handler);
    }

    private void handleLeftClick(Point screenPoint) {
        // Проверка лимита
        if (points.size() >= MAX_POINTS) {
            showLimitWarning();
            return;
        }

        Point2D mathPoint = transformer.convertScreenToMath(screenPoint);
        // Округляем координаты при вводе мышью
        mathPoint = new Point2D(round(mathPoint.xCoordinate), round(mathPoint.yCoordinate));

        if (mode == MODE_POINTS) {
            points.add(mathPoint);
            clearSolution();
            repaint();
        } else if (mode == MODE_RECTANGLE) {
            handleRectangleStep(mathPoint);
        }
    }

    private void handleRectangleStep(Point2D p) {
        switch (rectStep) {
            case 0: rectPointA = p; rectStep = 1; break;
            case 1:
                if (p.calculateDistanceTo(rectPointA) < 1e-9) return;
                rectPointB = p; rectStep = 2; break;
            case 2:
                try {
                    rectangle = new Rectangle(rectPointA, rectPointB, p);
                    clearSolution();
                    mode = MODE_POINTS; rectStep = 0;
                    rectPointA = null; rectPointB = null;
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
                break;
        }
        repaint();
    }

    // ==================== ПУБЛИЧНЫЕ МЕТОДЫ (API) ====================

    public void setModePoints() {
        mode = MODE_POINTS; resetRectangleState(); repaint();
    }

    public void setModeRectangle() {
        mode = MODE_RECTANGLE; resetRectangleState(); repaint();
    }

    private void resetRectangleState() {
        rectStep = 0; rectPointA = null; rectPointB = null;
    }

    public boolean addPoint(Point2D p) {
        if (p == null || points.size() >= MAX_POINTS) {
            if (points.size() >= MAX_POINTS) showLimitWarning();
            return false;
        }
        points.add(new Point2D(round(p.xCoordinate), round(p.yCoordinate)));
        clearSolution(); repaint(); return true;
    }

    /**
     * Добавляет список точек. Возвращает количество реально добавленных.
     */
    public int addPoints(List<Point2D> newPoints) {
        if (newPoints == null || newPoints.isEmpty()) return 0;
        int added = 0;
        int slotsLeft = MAX_POINTS - points.size();
        for (Point2D p : newPoints) {
            if (added >= slotsLeft) break;
            if (p != null) {
                points.add(new Point2D(round(p.xCoordinate), round(p.yCoordinate)));
                added++;
            }
        }
        clearSolution(); repaint();
        return added;
    }

    public void setRectangle(Point2D a, Point2D b, Point2D p) {
        try {
            rectangle = new Rectangle(
                    new Point2D(round(a.xCoordinate), round(a.yCoordinate)),
                    new Point2D(round(b.xCoordinate), round(b.yCoordinate)),
                    new Point2D(round(p.xCoordinate), round(p.yCoordinate))
            );
            clearSolution(); mode = MODE_POINTS; resetRectangleState(); repaint();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void clearPoints() { points.clear(); clearSolution(); repaint(); }
    public void clearRectangle() { rectangle = null; clearSolution(); resetRectangleState(); repaint(); }
    public void clearAll() {
        points.clear(); rectangle = null; clearSolution();
        resetRectangleState(); mode = MODE_POINTS; repaint();
    }

    private void clearSolution() {
        solutionP1 = solutionP2 = solutionI1 = solutionI2 = null; maxLength = 0.0;
    }

    public int getPointsCount() { return points.size(); }
    public boolean hasRectangle() { return rectangle != null; }

    // ==================== АЛГОРИТМ РЕШЕНИЯ ====================

    public void solve() {
        if (points.size() < 2 || rectangle == null) {
            JOptionPane.showMessageDialog(this, "Нужно минимум 2 точки и прямоугольник",
                    "Недостаточно данных", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double bestLength = -1;
        Point2D bestP1 = null, bestP2 = null, bestI1 = null, bestI2 = null;

        // Перебор всех пар точек (O(N^2))
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {
                try {
                    Line2D line = new Line2D(points.get(i), points.get(j));
                    List<Point2D> intersections = rectangle.findAllIntersectionsWithLine(line);

                    if (intersections.size() >= 2) {
                        double len = intersections.get(0).calculateDistanceTo(intersections.get(1));
                        if (len > bestLength) {
                            bestLength = len;
                            bestP1 = points.get(i); bestP2 = points.get(j);
                            bestI1 = intersections.get(0); bestI2 = intersections.get(1);
                        }
                    }
                } catch (IllegalArgumentException ignored) {
                    // Игнорируем совпадающие точки в цикле
                }
            }
        }

        if (bestLength >= 0) {
            solutionP1 = bestP1; solutionP2 = bestP2;
            solutionI1 = bestI1; solutionI2 = bestI2;
            maxLength = bestLength;
            JOptionPane.showMessageDialog(this,
                    String.format(Locale.US, "Максимальная длина: %.2f", maxLength),
                    "Решение", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Ни одна прямая не пересекает прямоугольник",
                    "Результат", JOptionPane.INFORMATION_MESSAGE);
        }
        repaint();
    }

    // ==================== ОТРИСОВКА (RENDERING) ====================

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        transformer.setPanelSize(getWidth(), getHeight());

        drawGrid(g2);
        drawRectangle(g2);
        drawTempRectPoints(g2);
        drawPoints(g2);
        drawSolution(g2);
        drawStatus(g2);
    }

    private void drawGrid(Graphics2D g) {
        drawGridLines(g); drawAxes(g); drawGridLabels(g);
    }

    private void drawGridLines(Graphics2D g) {
        g.setColor(new Color(220, 220, 240));
        g.setStroke(new BasicStroke(0.5f));
        double step = transformer.calculateGridStep();
        double startX = Math.floor(transformer.getMinX() / step) * step;
        double startY = Math.floor(transformer.getMinY() / step) * step;
        for (double x = startX; x <= transformer.getMaxX(); x += step) {
            if (Math.abs(x) < 1e-9) continue;
            Point p = transformer.convertMathToScreen(new Point2D(x, 0));
            g.drawLine(p.x, 0, p.x, getHeight());
        }
        for (double y = startY; y <= transformer.getMaxY(); y += step) {
            if (Math.abs(y) < 1e-9) continue;
            Point p = transformer.convertMathToScreen(new Point2D(0, y));
            g.drawLine(0, p.y, getWidth(), p.y);
        }
    }

    private void drawAxes(Graphics2D g) {
        g.setColor(new Color(80, 80, 100));
        g.setStroke(new BasicStroke(1.8f));
        Point origin = transformer.convertMathToScreen(new Point2D(0, 0));
        g.drawLine(0, origin.y, getWidth(), origin.y);
        g.drawLine(origin.x, 0, origin.x, getHeight());
    }

    private void drawGridLabels(Graphics2D g) {
        g.setFont(new Font("Arial", Font.BOLD, 12));
        Point origin = transformer.convertMathToScreen(new Point2D(0, 0));
        g.setColor(new Color(60, 60, 80));
        g.drawString("X", getWidth() - 15, origin.y - 5);
        g.drawString("Y", origin.x + 8, 15);
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.drawString("0", origin.x + 5, origin.y + 15);

        double step = transformer.calculateGridStep();
        double startX = Math.floor(transformer.getMinX() / step) * step;
        double startY = Math.floor(transformer.getMinY() / step) * step;

        for (double x = startX; x <= transformer.getMaxX(); x += step) {
            if (Math.abs(x) < step / 2) continue;
            Point p = transformer.convertMathToScreen(new Point2D(x, 0));
            if (p.x > 20 && p.x < getWidth() - 20)
                g.drawString(formatNum(x), p.x + 3, origin.y + 15);
        }
        for (double y = startY; y <= transformer.getMaxY(); y += step) {
            if (Math.abs(y) < step / 2) continue;
            Point p = transformer.convertMathToScreen(new Point2D(0, y));
            if (p.y > 15 && p.y < getHeight() - 15)
                g.drawString(formatNum(y), origin.x + 5, p.y - 3);
        }
    }

    private void drawRectangle(Graphics2D g) {
        if (rectangle == null) return;
        g.setColor(Color.BLACK); g.setStroke(new BasicStroke(2f));
        Point2D[] v = rectangle.getVertices();
        Point[] sv = new Point[4];
        for (int i = 0; i < 4; i++) sv[i] = transformer.convertMathToScreen(v[i]);
        for (int i = 0; i < 4; i++) g.drawLine(sv[i].x, sv[i].y, sv[(i+1)%4].x, sv[(i+1)%4].y);
        g.setColor(new Color(0, 100, 255));
        for (int i = 0; i < 4; i++) {
            g.fillOval(sv[i].x - 5, sv[i].y - 5, 10, 10);
            g.setColor(Color.WHITE); g.fillOval(sv[i].x - 2, sv[i].y - 2, 4, 4);
            g.setColor(new Color(0, 100, 255));
        }
    }

    private void drawTempRectPoints(Graphics2D g) {
        if (mode != MODE_RECTANGLE) return;
        g.setColor(Color.ORANGE);
        if (rectPointA != null) drawHighlightedPoint(g, rectPointA, "A");
        if (rectPointB != null) {
            drawHighlightedPoint(g, rectPointB, "B");
            if (rectPointA != null) drawDashedLine(g, rectPointA, rectPointB);
        }
    }

    private void drawHighlightedPoint(Graphics2D g, Point2D p, String label) {
        Point sp = transformer.convertMathToScreen(p);
        g.fillOval(sp.x - 6, sp.y - 6, 12, 12);
        g.setColor(Color.WHITE); g.fillOval(sp.x - 2, sp.y - 2, 4, 4);
        g.setColor(Color.ORANGE);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString(label, sp.x + 10, sp.y - 10);
    }

    private void drawDashedLine(Graphics2D g, Point2D a, Point2D b) {
        Point sa = transformer.convertMathToScreen(a), sb = transformer.convertMathToScreen(b);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[]{5, 5}, 0));
        g.drawLine(sa.x, sa.y, sb.x, sb.y);
    }

    private void drawPoints(Graphics2D g) {
        g.setColor(Color.BLUE);
        int num = 1;
        for (Point2D p : points) {
            Point sp = transformer.convertMathToScreen(p);
            g.fillOval(sp.x - 4, sp.y - 4, 8, 8);

            // Подписи координат (только если точек не слишком много)
            if (points.size() < 200) {
                g.setColor(Color.DARK_GRAY);
                g.setFont(new Font("Arial", Font.PLAIN, 10));
                g.drawString(num + ": (" + formatNum(p.xCoordinate) + ";"
                        + formatNum(p.yCoordinate) + ")", sp.x + 5, sp.y - 5);
                g.setColor(Color.BLUE);
            }
            num++;
        }
    }

    private void drawSolution(Graphics2D g) {
        if (solutionP1 == null) return;
        g.setColor(Color.RED); g.setStroke(new BasicStroke(2f));
        Point s1 = transformer.convertMathToScreen(solutionP1);
        Point s2 = transformer.convertMathToScreen(solutionP2);
        Line2D line = new Line2D(solutionP1, solutionP2);
        Point[] bounds = getLineBoundaries(line);
        if (bounds[0] != null && bounds[1] != null) {
            g.drawLine(bounds[0].x, bounds[0].y, bounds[1].x, bounds[1].y);
        }
        g.setStroke(new BasicStroke(3f));
        g.drawOval(s1.x - 8, s1.y - 8, 16, 16);
        g.drawOval(s2.x - 8, s2.y - 8, 16, 16);
        if (solutionI1 != null) {
            g.setColor(Color.GREEN); g.setStroke(new BasicStroke(3f));
            Point i1 = transformer.convertMathToScreen(solutionI1);
            Point i2 = transformer.convertMathToScreen(solutionI2);
            g.drawLine(i1.x, i1.y, i2.x, i2.y);
            g.setColor(Color.MAGENTA);
            g.fillOval(i1.x - 6, i1.y - 6, 12, 12);
            g.fillOval(i2.x - 6, i2.y - 6, 12, 12);
            g.setColor(Color.WHITE);
            g.fillOval(i1.x - 2, i1.y - 2, 4, 4);
            g.fillOval(i2.x - 2, i2.y - 2, 4, 4);
        }
    }

    private Point[] getLineBoundaries(Line2D line) {
        List<Point> pts = new ArrayList<>();
        double minX = transformer.getMinX(), maxX = transformer.getMaxX();
        double minY = transformer.getMinY(), maxY = transformer.getMaxY();
        Line2D[] bounds = {
                new Line2D(new Point2D(minX, 0), new Point2D(minX, 1)),
                new Line2D(new Point2D(maxX, 0), new Point2D(maxX, 1)),
                new Line2D(new Point2D(0, minY), new Point2D(1, minY)),
                new Line2D(new Point2D(0, maxY), new Point2D(1, maxY))
        };
        for (Line2D bound : bounds) {
            Point2D inter = line.findIntersectionWith(bound);
            if (inter != null && inter.xCoordinate >= minX - 1e-9 && inter.xCoordinate <= maxX + 1e-9
                    && inter.yCoordinate >= minY - 1e-9 && inter.yCoordinate <= maxY + 1e-9) {
                pts.add(transformer.convertMathToScreen(inter));
            }
        }
        Point[] result = new Point[2];
        if (pts.size() >= 2) { result[0] = pts.get(0); result[1] = pts.get(1); }
        return result;
    }

    private void drawStatus(Graphics2D g) {
        g.setColor(new Color(100, 100, 100, 180));
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        String modeText = (mode == MODE_POINTS) ? "Точки" : "Прямоугольник (шаг " + (rectStep+1) + "/3)";
        String status = String.format(Locale.US, "Точек: %d/%d | %s | Макс: %s",
                points.size(), MAX_POINTS,
                rectangle != null ? "Прямоугольник" : "Нет прямоугольника",
                maxLength > 0 ? formatNum(maxLength) : "-");
        g.drawString(status, 10, 20);
        g.drawString("Режим: " + modeText + " | ПКМ - двигать | Колёсико - зум в центр", 10, 40);
    }
}