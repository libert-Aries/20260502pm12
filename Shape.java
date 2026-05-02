import java.awt.*;

public abstract class Shape {
    protected Color color;
    protected float strokeWidth;
    protected int x1, y1, x2, y2;
    protected boolean filled;
    protected Color fillColor;

    public Shape(int x1, int y1, int x2, int y2, Color color, float strokeWidth) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.color = color;
        this.strokeWidth = strokeWidth;
        this.filled = false;
        this.fillColor = Color.WHITE;
    }

    public Shape(int x1, int y1, int x2, int y2, Color color, float strokeWidth, boolean filled, Color fillColor) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.color = color;
        this.strokeWidth = strokeWidth;
        this.filled = filled;
        this.fillColor = fillColor;
    }

    public abstract void draw(Graphics2D g2d);

    public abstract boolean contains(int x, int y);

    public abstract void move(int dx, int dy);

    public abstract void scale(double scaleFactor, int centerX, int centerY);

    public abstract Shape clone();

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public float getStrokeWidth() {
        return strokeWidth;
    }

    public void setStrokeWidth(float strokeWidth) {
        this.strokeWidth = strokeWidth;
    }

    public int getX1() {
        return x1;
    }

    public void setX1(int x1) {
        this.x1 = x1;
    }

    public int getY1() {
        return y1;
    }

    public void setY1(int y1) {
        this.y1 = y1;
    }

    public int getX2() {
        return x2;
    }

    public void setX2(int x2) {
        this.x2 = x2;
    }

    public int getY2() {
        return y2;
    }

    public void setY2(int y2) {
        this.y2 = y2;
    }

    public boolean isFilled() {
        return filled;
    }

    public void setFilled(boolean filled) {
        this.filled = filled;
    }

    public Color getFillColor() {
        return fillColor;
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    public int getCenterX() {
        return (x1 + x2) / 2;
    }

    public int getCenterY() {
        return (y1 + y2) / 2;
    }

    public int getMinX() {
        return Math.min(x1, x2);
    }

    public int getMaxX() {
        return Math.max(x1, x2);
    }

    public int getMinY() {
        return Math.min(y1, y2);
    }

    public int getMaxY() {
        return Math.max(y1, y2);
    }

    public int getWidth() {
        return Math.abs(x2 - x1);
    }

    public int getHeight() {
        return Math.abs(y2 - y1);
    }
}
