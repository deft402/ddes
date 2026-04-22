package geometry;

import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.geom.NoninvertibleTransformException;

/**
 * Преобразует координаты между математической и экранной системами.
 * Зум всегда относительно центра экрана.
 */
public class CoordinateTransformer {
    private static final double MIN_STEP_SIZE = 0.1; // Минимальный размер клетки
    private static final double MAX_RANGE = 10000.0;

    private double visibleMinX = -500.0, visibleMaxX = 500.0;
    private double visibleMinY = -400.0, visibleMaxY = 600.0;
    private int panelWidth = 800, panelHeight = 600;

    private AffineTransform mathToScreen = new AffineTransform();
    private AffineTransform screenToMath = new AffineTransform();

    public void setPanelSize(int width, int height) {
        this.panelWidth = width;
        this.panelHeight = height;
        updateTransforms();
    }

    private void updateTransforms() {
        mathToScreen = new AffineTransform();
        mathToScreen.translate(0, panelHeight);
        mathToScreen.scale(panelWidth / (visibleMaxX - visibleMinX),
                -panelHeight / (visibleMaxY - visibleMinY));
        mathToScreen.translate(-visibleMinX, -visibleMinY);
        try {
            screenToMath = mathToScreen.createInverse();
        } catch (NoninvertibleTransformException e) {
            e.printStackTrace();
        }
    }

    public Point convertMathToScreen(Point2D mathPoint) {
        java.awt.geom.Point2D.Double src = new java.awt.geom.Point2D.Double(
                mathPoint.xCoordinate, mathPoint.yCoordinate);
        java.awt.geom.Point2D.Double dst = new java.awt.geom.Point2D.Double();
        mathToScreen.transform(src, dst);
        return new Point((int) dst.x, (int) dst.y);
    }

    public Point2D convertScreenToMath(Point screenPoint) {
        java.awt.geom.Point2D.Double src = new java.awt.geom.Point2D.Double(
                screenPoint.x, screenPoint.y);
        java.awt.geom.Point2D.Double dst = new java.awt.geom.Point2D.Double();
        screenToMath.transform(src, dst);
        return new Point2D(dst.x, dst.y);
    }

    /**
     * Масштабирование всегда относительно ЦЕНТРА экрана
     */
    public void applyZoom(double factor) {
        Point center = new Point(panelWidth / 2, panelHeight / 2);
        Point2D mathCenter = convertScreenToMath(center);

        double newRangeX = (visibleMaxX - visibleMinX) / factor;
        double newRangeY = (visibleMaxY - visibleMinY) / factor;

        if (newRangeX > MAX_RANGE || newRangeY > MAX_RANGE) return;

        // ПРОВЕРКА: Не станет ли клетка меньше 0.1?
        // Рассчитываем будущий шаг сетки
        double futureStepX = calculateNiceStep(newRangeX);
        double futureStepY = calculateNiceStep(newRangeY);

        if (futureStepX < MIN_STEP_SIZE || futureStepY < MIN_STEP_SIZE) {
            return; // Блокируем зум, если слишком мелко
        }

        visibleMinX = mathCenter.xCoordinate - newRangeX / 2;
        visibleMaxX = mathCenter.xCoordinate + newRangeX / 2;
        visibleMinY = mathCenter.yCoordinate - newRangeY / 2;
        visibleMaxY = mathCenter.yCoordinate + newRangeY / 2;

        updateTransforms();
    }

    public void applyPan(double deltaX, double deltaY) {
        visibleMinX += deltaX; visibleMaxX += deltaX;
        visibleMinY += deltaY; visibleMaxY += deltaY;
        updateTransforms();
    }

    /**
     * Улучшенный алгоритм расчета шага (1, 2, 5), чтобы сетка была частой и приятной
     */
    public double calculateGridStep() {
        return calculateNiceStep(visibleMaxX - visibleMinX);
    }

    private double calculateNiceStep(double range) {
        double targetLines = 10.0; // Хотим около 10 линий по ширине
        double roughStep = range / targetLines;
        double magnitude = Math.pow(10, Math.floor(Math.log10(roughStep)));
        double fraction = roughStep / magnitude;

        double niceFraction;
        if (fraction < 1.5) niceFraction = 1;
        else if (fraction < 3) niceFraction = 2;
        else if (fraction < 7) niceFraction = 5;
        else niceFraction = 10;

        return niceFraction * magnitude;
    }

    public double getMinX() { return visibleMinX; }
    public double getMaxX() { return visibleMaxX; }
    public double getMinY() { return visibleMinY; }
    public double getMaxY() { return visibleMaxY; }
}