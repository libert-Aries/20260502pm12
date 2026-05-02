import java.awt.*;

public class Circle extends Shape {
    public Circle(int x1, int y1, int x2, int y2, Color color, float strokeWidth) {
        super(x1, y1, x2, y2, color, strokeWidth);
    }

    public Circle(int x1, int y1, int x2, int y2, Color color, float strokeWidth, boolean filled, Color fillColor) {
        super(x1, y1, x2, y2, color, strokeWidth, filled, fillColor);
    }

    public int getCenterX() {
        return x1;
    }

    public int getCenterY() {
        return y1;
    }

    public int getRadius() {
        int dx = x2 - x1;
        int dy = y2 - y1;
        return (int) Math.sqrt(dx * dx + dy * dy);
    }

    private void setRadius(int radius) {
        x2 = x1 + radius;
        y2 = y1;
    }

    @Override
    public void draw(Graphics2D g2d) {
        int radius = getRadius();
        int x = x1 - radius;
        int y = y1 - radius;
        int diameter = 2 * radius;

        if (filled) {
            g2d.setColor(fillColor);
            g2d.fillOval(x, y, diameter, diameter);
        }

        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawOval(x, y, diameter, diameter);
    }

    @Override
    public boolean contains(int x, int y) {
        int centerX = getCenterX();
        int centerY = getCenterY();
        int radius = getRadius();
        int tolerance = (int) Math.max(strokeWidth / 2, 5);

        double distance = Math.sqrt((x - centerX) * (x - centerX) + (y - centerY) * (y - centerY));

        if (filled) {
            return distance <= radius + tolerance;
        } else {
            return Math.abs(distance - radius) <= tolerance;
        }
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
        int currentRadius = getRadius();
        int newRadius = (int) (currentRadius * scaleFactor);

        double dx = x1 - centerX;
        double dy = y1 - centerY;

        x1 = (int) (centerX + dx * scaleFactor);
        y1 = (int) (centerY + dy * scaleFactor);
        setRadius(newRadius);
    }

    @Override
    public Shape clone() {
        return new Circle(x1, y1, x2, y2, color, strokeWidth, filled, fillColor);
    }
}
