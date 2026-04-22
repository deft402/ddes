package geometry;

/**
 * Прямая в виде общего уравнения: Ax + By + C = 0
 */
public class Line2D {
    private static final double EPSILON = 1e-9;

    private final double coefficientA;
    private final double coefficientB;
    private final double coefficientC;

    /** Создаёт прямую через две точки */
    public Line2D(Point2D firstPoint, Point2D secondPoint) {
        if (firstPoint.calculateDistanceTo(secondPoint) < EPSILON) {
            throw new IllegalArgumentException("Точки не могут совпадать");
        }
        this.coefficientA = secondPoint.yCoordinate - firstPoint.yCoordinate;
        this.coefficientB = firstPoint.xCoordinate - secondPoint.xCoordinate;
        this.coefficientC = secondPoint.xCoordinate * firstPoint.yCoordinate
                - firstPoint.xCoordinate * secondPoint.yCoordinate;
    }

    /** Создаёт прямую по коэффициентам */
    public Line2D(double a, double b, double c) {
        this.coefficientA = a;
        this.coefficientB = b;
        this.coefficientC = c;
    }

    public double getA() { return coefficientA; }
    public double getB() { return coefficientB; }
    public double getC() { return coefficientC; }

    /** Находит пересечение с другой прямой (null если параллельны) */
    public Point2D findIntersectionWith(Line2D other) {
        double determinant = coefficientA * other.coefficientB
                - other.coefficientA * coefficientB;

        if (Math.abs(determinant) < EPSILON) {
            return null;
        }

        double x = (coefficientB * other.coefficientC
                - other.coefficientB * coefficientC) / determinant;
        double y = (other.coefficientA * coefficientC
                - coefficientA * other.coefficientC) / determinant;

        return new Point2D(x, y);
    }
}