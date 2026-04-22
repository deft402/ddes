package geometry;

/**
 * Представляет точку на декартовой плоскости с вещественными координатами.
 */
public class Point2D {
    public final double xCoordinate;
    public final double yCoordinate;

    public Point2D(double xCoordinate, double yCoordinate) {
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
    }

    /** Вычисляет евклидово расстояние до другой точки */
    public double calculateDistanceTo(Point2D otherPoint) {
        double deltaX = this.xCoordinate - otherPoint.xCoordinate;
        double deltaY = this.yCoordinate - otherPoint.yCoordinate;
        return Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    }

    /** Сравнивает точки с заданной точностью (эпсилон) */
    public boolean equalsWithEpsilon(Point2D otherPoint, double epsilon) {
        if (otherPoint == null) return false;
        return calculateDistanceTo(otherPoint) < epsilon;
    }

    @Override
    public String toString() {
        return String.format("(%.3f, %.3f)", xCoordinate, yCoordinate);
    }
}