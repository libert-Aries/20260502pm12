import java.awt.*;

public class Rectangle extends Shape {
    public Rectangle(int x1, int y1, int x2, int y2, Color color, float strokeWidth) {
        super(x1, y1, x2, y2, color, strokeWidth);
    }

    public Rectangle(int x1, int y1, int x2, int y2, Color color, float strokeWidth, boolean filled, Color fillColor) {
        super(x1, y1, x2, y2, color, strokeWidth, filled, fillColor);
    }

    @Override
    public void draw(Graphics2D g2d) {
        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        if (filled) {
            g2d.setColor(fillColor);
            g2d.fillRect(x, y, width, height);
        }

        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawRect(x, y, width, height);
    }

    @Override
    public boolean contains(int x, int y) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);

        int tolerance = (int) Math.max(strokeWidth / 2, 5);

        if (filled) {
            return x >= minX - tolerance && x <= maxX + tolerance &&
                   y >= minY - tolerance && y <= maxY + tolerance;
        } else {
            boolean onLeftEdge = x >= minX - tolerance && x <= minX + tolerance &&
                                 y >= minY && y <= maxY;
            boolean onRightEdge = x >= maxX - tolerance && x <= maxX + tolerance &&
                                  y >= minY && y <= maxY;
            boolean onTopEdge = y >= minY - tolerance && y <= minY + tolerance &&
                                x >= minX && x <= maxX;
            boolean onBottomEdge = y >= maxY - tolerance && y <= maxY + tolerance &&
                                   x >= minX && x <= maxX;

            return onLeftEdge || onRightEdge || onTopEdge || onBottomEdge;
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
        return new Rectangle(x1, y1, x2, y2, color, strokeWidth, filled, fillColor);
    }
}
