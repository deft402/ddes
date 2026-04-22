package geometry;

import java.util.ArrayList;
import java.util.List;

/**
 * Прямоугольник с гарантированно прямыми углами.
 * Строится по двум вершинам стороны и точке на противоположной стороне.
 */
public class Rectangle {
    private static final double EPSILON = 1e-9;

    private final Point2D[] vertexArray = new Point2D[4];
    private final Line2D[] edgeArray = new Line2D[4];

    public Rectangle(Point2D a, Point2D b, Point2D p) {
        validateInput(a, b, p);
        buildWithRightAngles(a, b, p);
        buildEdges();
    }

    private void validateInput(Point2D a, Point2D b, Point2D p) {
        if (a == null || b == null || p == null) {
            throw new IllegalArgumentException("Точки не могут быть null");
        }
        if (a.calculateDistanceTo(b) < EPSILON) {
            throw new IllegalArgumentException("Вершины стороны не могут совпадать");
        }
        double cross = (b.xCoordinate - a.xCoordinate) * (p.yCoordinate - a.yCoordinate)
                - (b.yCoordinate - a.yCoordinate) * (p.xCoordinate - a.xCoordinate);
        if (Math.abs(cross) < EPSILON) {
            throw new IllegalArgumentException("Точка не должна лежать на прямой AB");
        }
    }

    private void buildWithRightAngles(Point2D a, Point2D b, Point2D p) {
        Line2D lineAB = new Line2D(a, b);

        // Параллельная через P
        double parallelC = -(lineAB.getA() * p.xCoordinate + lineAB.getB() * p.yCoordinate);
        Line2D lineParallel = new Line2D(lineAB.getA(), lineAB.getB(), parallelC);

        // Перпендикуляры через A и B
        double perpA = lineAB.getB();
        double perpB = -lineAB.getA();

        Line2D perpThroughA = createPerpendicular(perpA, perpB, a);
        Line2D perpThroughB = createPerpendicular(perpA, perpB, b);

        Point2D d = perpThroughA.findIntersectionWith(lineParallel);
        Point2D c = perpThroughB.findIntersectionWith(lineParallel);

        if (d == null || c == null) {
            throw new IllegalArgumentException("Не удалось построить прямоугольник");
        }

        vertexArray[0] = a;
        vertexArray[1] = b;
        vertexArray[2] = c;
        vertexArray[3] = d;
    }

    private Line2D createPerpendicular(double a, double b, Point2D through) {
        double c = -(a * through.xCoordinate + b * through.yCoordinate);
        return new Line2D(a, b, c);
    }

    private void buildEdges() {
        for (int i = 0; i < 4; i++) {
            edgeArray[i] = new Line2D(vertexArray[i], vertexArray[(i + 1) % 4]);
        }
    }

    private boolean isPointOnSegment(Point2D point, Point2D start, Point2D end) {
        double minX = Math.min(start.xCoordinate, end.xCoordinate) - EPSILON;
        double maxX = Math.max(start.xCoordinate, end.xCoordinate) + EPSILON;
        double minY = Math.min(start.yCoordinate, end.yCoordinate) - EPSILON;
        double maxY = Math.max(start.yCoordinate, end.yCoordinate) + EPSILON;
        return point.xCoordinate >= minX && point.xCoordinate <= maxX
                && point.yCoordinate >= minY && point.yCoordinate <= maxY;
    }

    public List<Point2D> findAllIntersectionsWithLine(Line2D target) {
        List<Point2D> result = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Point2D inter = target.findIntersectionWith(edgeArray[i]);
            if (inter != null && isPointOnSegment(inter, vertexArray[i], vertexArray[(i+1)%4])) {
                if (!isDuplicate(inter, result)) {
                    result.add(inter);
                }
            }
        }
        return result;
    }

    private boolean isDuplicate(Point2D point, List<Point2D> existing) {
        for (Point2D e : existing) {
            if (e.calculateDistanceTo(point) < EPSILON) return true;
        }
        return false;
    }

    public Point2D[] getVertices() {
        return vertexArray;
    }
}