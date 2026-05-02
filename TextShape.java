import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;

public class TextShape extends Shape {
    private String text;
    private Font font;
    private int fontSize;
    private String fontName;

    public TextShape(int x, int y, String text, Color color, String fontName, int fontSize) {
        super(x, y, x, y, color, 1.0f);
        this.text = text;
        this.fontName = fontName;
        this.fontSize = fontSize;
        this.font = new Font(fontName, Font.PLAIN, fontSize);
    }

    @Override
    public void draw(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.setFont(font);
        g2d.drawString(text, x1, y1);
    }

    @Override
    public boolean contains(int x, int y) {
        FontRenderContext frc = new FontRenderContext(null, true, true);
        Rectangle2D bounds = font.getStringBounds(text, frc);

        int textX = x1;
        int textY = y1 - (int) bounds.getHeight();
        int textWidth = (int) bounds.getWidth();
        int textHeight = (int) bounds.getHeight();

        return x >= textX - 5 && x <= textX + textWidth + 5 &&
               y >= textY - 5 && y <= textY + textHeight + 5;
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
        fontSize = (int) (fontSize * scaleFactor);
        font = new Font(fontName, Font.PLAIN, fontSize);
    }

    @Override
    public Shape clone() {
        return new TextShape(x1, y1, text, color, fontName, fontSize);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Font getFont() {
        return font;
    }

    public void setFont(Font font) {
        this.font = font;
        this.fontName = font.getFontName();
        this.fontSize = font.getSize();
    }

    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
        this.font = new Font(fontName, Font.PLAIN, fontSize);
    }

    public String getFontName() {
        return fontName;
    }

    public void setFontName(String fontName) {
        this.fontName = fontName;
        this.font = new Font(fontName, Font.PLAIN, fontSize);
    }
}
