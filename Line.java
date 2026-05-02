import java.awt.*;
import java.awt.geom.Line2D;

public class Line extends Shape {
    public Line(int x1, int y1, int x2, int y2, Color color, float strokeWidth) {
        super(x1, y1, x2, y2, color, strokeWidth);
    }

    public Line(int x1, int y1, int x2, int y2, Color color, float strokeWidth, boolean filled, Color fillColor) {
        super(x1, y1, x2, y2, color, strokeWidth, filled, fillColor);
    }

    @Override
    public void draw(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawLine(x1, y1, x2, y2);
    }

    @Override
    public boolean contains(int x, int y) {
        double distance = Line2D.ptSegDist(x1, y1, x2, y2, x, y);
        return distance <= Math.max(strokeWidth / 2, 5);
    }

    @Override
    public void move(int dx, int dy) {
        x1 += dx;
        y1 += dy;
        x2 += dx;
        y2 += dy;
    }

    @Override
    public void scale(double scaleFactor, int centerX, int centerY) {
        double dx1 = x1 - centerX;
        double dy1 = y1 - centerY;
        double dx2 = x2 - centerX;
        double dy2 = y2 - centerY;

        x1 = (int) (centerX + dx1 * scaleFactor);
        y1 = (int) (centerY + dy1 * scaleFactor);
        x2 = (int) (centerX + dx2 * scaleFactor);
        y2 = (int) (centerY + dy2 * scaleFactor);
    }

    @Override
    public Shape clone() {
        return new Line(x1, y1, x2, y2, color, strokeWidth, filled, fillColor);
    }
}
