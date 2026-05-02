import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class DrawingBoard extends JPanel implements MouseListener, MouseMotionListener {
    public enum ToolType {
        SELECT, LINE, RECTANGLE, CIRCLE, TEXT, FILL, ERASER
    }

    public enum MouseAction {
        NONE, DRAWING, MOVING, SCALING
    }

    private List<Shape> shapes;
    private ToolType currentTool;
    private Color currentColor;
    private Color currentFillColor;
    private float currentStrokeWidth;
    private String currentFontName;
    private int currentFontSize;

    private Shape selectedShape;
    private int selectedShapeIndex;

    private int startX, startY;
    private int lastX, lastY;
    private MouseAction currentAction;

    private DrawingUtil drawingUtil;
    private boolean isModified;

    private Color backgroundColor;
    private int canvasWidth;
    private int canvasHeight;

    public DrawingBoard() {
        shapes = new ArrayList<>();
        currentTool = ToolType.RECTANGLE;
        currentColor = Color.BLACK;
        currentFillColor = Color.LIGHT_GRAY;
        currentStrokeWidth = 3.0f;
        currentFontName = "宋体";
        currentFontSize = 24;

        selectedShape = null;
        selectedShapeIndex = -1;
        currentAction = MouseAction.NONE;

        drawingUtil = new DrawingUtil();
        isModified = false;

        backgroundColor = Color.WHITE;
        canvasWidth = 800;
        canvasHeight = 600;

        setBackground(backgroundColor);
        setPreferredSize(new Dimension(canvasWidth, canvasHeight));
        addMouseListener(this);
        addMouseMotionListener(this);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (Shape shape : shapes) {
            shape.draw(g2d);
        }

        if (selectedShape != null) {
            drawSelectionHandles(g2d);
        }

        if (currentAction == MouseAction.DRAWING && currentTool != ToolType.SELECT && currentTool != ToolType.TEXT) {
            drawPreviewShape(g2d);
        }
    }

    private void drawSelectionHandles(Graphics2D g2d) {
        g2d.setColor(Color.BLUE);
        g2d.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));

        int minX = selectedShape.getMinX();
        int maxX = selectedShape.getMaxX();
        int minY = selectedShape.getMinY();
        int maxY = selectedShape.getMaxY();

        g2d.drawRect(minX - 5, minY - 5, maxX - minX + 10, maxY - minY + 10);

        int handleSize = 10;
        int handleX = maxX - handleSize / 2;
        int handleY = maxY - handleSize / 2;

        g2d.setColor(Color.WHITE);
        g2d.fillRect(handleX, handleY, handleSize, handleSize);
        g2d.setColor(Color.BLUE);
        g2d.drawRect(handleX, handleY, handleSize, handleSize);
    }

    private void drawPreviewShape(Graphics2D g2d) {
        g2d.setColor(currentColor);
        g2d.setStroke(new BasicStroke(currentStrokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (currentTool) {
            case LINE:
                g2d.drawLine(startX, startY, lastX, lastY);
                break;
            case RECTANGLE:
                int x = Math.min(startX, lastX);
                int y = Math.min(startY, lastY);
                int width = Math.abs(lastX - startX);
                int height = Math.abs(lastY - startY);
                g2d.drawRect(x, y, width, height);
                break;
            case CIRCLE:
                int radius = (int) Math.sqrt(Math.pow(lastX - startX, 2) + Math.pow(lastY - startY, 2));
                int ovalX = startX - radius;
                int ovalY = startY - radius;
                int diameter = 2 * radius;
                g2d.drawOval(ovalX, ovalY, diameter, diameter);
                break;
            default:
                break;
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        startX = e.getX();
        startY = e.getY();
        lastX = startX;
        lastY = startY;

        if (currentTool == ToolType.SELECT) {
            Shape clickedShape = findShapeAt(startX, startY);
            if (clickedShape != null) {
                if (selectedShape != clickedShape) {
                    selectedShape = clickedShape;
                    selectedShapeIndex = shapes.indexOf(clickedShape);
                }
                saveStateBeforeAction();
                currentAction = MouseAction.MOVING;
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            } else if (isOnResizeHandle(startX, startY)) {
                saveStateBeforeAction();
                currentAction = MouseAction.SCALING;
                setCursor(Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR));
            } else {
                selectedShape = null;
                selectedShapeIndex = -1;
                currentAction = MouseAction.NONE;
                setCursor(Cursor.getDefaultCursor());
            }
            repaint();
        } else if (currentTool == ToolType.TEXT) {
            String text = JOptionPane.showInputDialog(this, "请输入文字：", "添加文字", JOptionPane.QUESTION_MESSAGE);
            if (text != null && !text.trim().isEmpty()) {
                saveStateBeforeAction();
                TextShape textShape = new TextShape(startX, startY, text, currentColor, currentFontName, currentFontSize);
                shapes.add(textShape);
                isModified = true;
                repaint();
            }
        } else if (currentTool == ToolType.FILL) {
            Shape clickedShape = findShapeAt(startX, startY);
            if (clickedShape != null) {
                saveStateBeforeAction();
                clickedShape.setFilled(true);
                clickedShape.setFillColor(currentFillColor);
                isModified = true;
                repaint();
            }
        } else if (currentTool == ToolType.ERASER) {
            Shape clickedShape = findShapeAt(startX, startY);
            if (clickedShape != null) {
                saveStateBeforeAction();
                shapes.remove(clickedShape);
                if (selectedShape == clickedShape) {
                    selectedShape = null;
                    selectedShapeIndex = -1;
                }
                isModified = true;
                repaint();
            }
        } else {
            currentAction = MouseAction.DRAWING;
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        int endX = e.getX();
        int endY = e.getY();

        if (currentAction == MouseAction.DRAWING) {
            if (Math.abs(endX - startX) > 5 || Math.abs(endY - startY) > 5) {
                saveStateBeforeAction();
                addShape(endX, endY);
                isModified = true;
            }
        } else if (currentAction == MouseAction.MOVING || currentAction == MouseAction.SCALING) {
            isModified = true;
        }

        currentAction = MouseAction.NONE;
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        int currentX = e.getX();
        int currentY = e.getY();

        if (currentAction == MouseAction.DRAWING) {
            lastX = currentX;
            lastY = currentY;
            repaint();
        } else if (currentAction == MouseAction.MOVING && selectedShape != null) {
            int dx = currentX - lastX;
            int dy = currentY - lastY;
            selectedShape.move(dx, dy);
            lastX = currentX;
            lastY = currentY;
            repaint();
        } else if (currentAction == MouseAction.SCALING && selectedShape != null) {
            double scaleX = 1.0 + (currentX - lastX) / 100.0;
            double scaleY = 1.0 + (currentY - lastY) / 100.0;
            double scaleFactor = Math.max(0.5, Math.min(2.0, (scaleX + scaleY) / 2));

            int centerX = selectedShape.getCenterX();
            int centerY = selectedShape.getCenterY();
            selectedShape.scale(scaleFactor, centerX, centerY);

            lastX = currentX;
            lastY = currentY;
            repaint();
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        if (currentTool == ToolType.SELECT) {
            if (selectedShape != null && isOnResizeHandle(x, y)) {
                setCursor(Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR));
            } else if (findShapeAt(x, y) != null) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            } else {
                setCursor(Cursor.getDefaultCursor());
            }
        } else if (currentTool == ToolType.TEXT) {
            setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        } else {
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        }
    }

    private Shape findShapeAt(int x, int y) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            Shape shape = shapes.get(i);
            if (shape.contains(x, y)) {
                return shape;
            }
        }
        return null;
    }

    private boolean isOnResizeHandle(int x, int y) {
        if (selectedShape == null) return false;

        int minX = selectedShape.getMinX();
        int maxX = selectedShape.getMaxX();
        int minY = selectedShape.getMinY();
        int maxY = selectedShape.getMaxY();

        int handleSize = 10;
        int handleX = maxX - handleSize/2;
        int handleY = maxY - handleSize/2;

        return x >= handleX - 5 && x <= handleX + handleSize + 5 &&
               y >= handleY - 5 && y <= handleY + handleSize + 5;
    }

    private void addShape(int endX, int endY) {
        Shape newShape = null;

        switch (currentTool) {
            case LINE:
                newShape = new Line(startX, startY, endX, endY, currentColor, currentStrokeWidth);
                break;
            case RECTANGLE:
                newShape = new Rectangle(startX, startY, endX, endY, currentColor, currentStrokeWidth);
                break;
            case CIRCLE:
                newShape = new Circle(startX, startY, endX, endY, currentColor, currentStrokeWidth);
                break;
            default:
                break;
        }

        if (newShape != null) {
            shapes.add(newShape);
            selectedShape = newShape;
            selectedShapeIndex = shapes.size() - 1;
        }
    }

    private void saveStateBeforeAction() {
        drawingUtil.saveState(new ArrayList<>(shapes));
    }

    public void undo() {
        if (drawingUtil.canUndo()) {
            shapes = drawingUtil.undo(shapes);
            selectedShape = null;
            selectedShapeIndex = -1;
            repaint();
        }
    }

    public void redo() {
        if (drawingUtil.canRedo()) {
            shapes = drawingUtil.redo(shapes);
            selectedShape = null;
            selectedShapeIndex = -1;
            repaint();
        }
    }

    public boolean canUndo() {
        return drawingUtil.canUndo();
    }

    public boolean canRedo() {
        return drawingUtil.canRedo();
    }

    public void clearAll() {
        if (!shapes.isEmpty()) {
            saveStateBeforeAction();
            shapes.clear();
            selectedShape = null;
            selectedShapeIndex = -1;
            isModified = true;
            repaint();
        }
    }

    public void deleteSelected() {
        if (selectedShape != null) {
            saveStateBeforeAction();
            shapes.remove(selectedShape);
            selectedShape = null;
            selectedShapeIndex = -1;
            isModified = true;
            repaint();
        }
    }

    public void saveAsImage() {
        DrawingUtil.saveAsImage(this, getWidth(), getHeight());
    }

    public void loadImage() {
        BufferedImage image = DrawingUtil.loadImage(this);
        if (image != null) {
            int result = JOptionPane.showConfirmDialog(this,
                    "加载图片将清空当前画布，是否继续？", "确认",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (result == JOptionPane.YES_OPTION) {
                saveStateBeforeAction();
                shapes.clear();

                int startX = 50;
                int startY = 50;

                int maxWidth = canvasWidth - 100;
                int maxHeight = canvasHeight - 100;
                double scale = 1.0;

                if (image.getWidth() > maxWidth) {
                    scale = (double) maxWidth / image.getWidth();
                }
                if (image.getHeight() * scale > maxHeight) {
                    scale = (double) maxHeight / image.getHeight();
                }

                int scaledWidth = (int) (image.getWidth() * scale);
                int scaledHeight = (int) (image.getHeight() * scale);

                BufferedImage scaledImage = new BufferedImage(scaledWidth, scaledHeight, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = scaledImage.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.drawImage(image, 0, 0, scaledWidth, scaledHeight, null);
                g2d.dispose();

                List<Shape> imageShapes = DrawingUtil.convertImageToShapes(scaledImage, startX, startY);
                shapes.addAll(imageShapes);

                selectedShape = null;
                selectedShapeIndex = -1;
                isModified = true;
                repaint();

                JOptionPane.showMessageDialog(this, "图片加载成功！共 " + imageShapes.size() + " 个图形元素。",
                        "加载成功", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    public void setCanvasSize(int width, int height) {
        this.canvasWidth = width;
        this.canvasHeight = height;
        setPreferredSize(new Dimension(width, height));
        revalidate();
        repaint();
    }

    public int getCanvasWidth() {
        return canvasWidth;
    }

    public int getCanvasHeight() {
        return canvasHeight;
    }

    public ToolType getCurrentTool() {
        return currentTool;
    }

    public void setCurrentTool(ToolType currentTool) {
        this.currentTool = currentTool;
        if (currentTool != ToolType.SELECT) {
            selectedShape = null;
            selectedShapeIndex = -1;
            repaint();
        }
    }

    public Color getCurrentColor() {
        return currentColor;
    }

    public void setCurrentColor(Color currentColor) {
        this.currentColor = currentColor;
    }

    public Color getCurrentFillColor() {
        return currentFillColor;
    }

    public void setCurrentFillColor(Color currentFillColor) {
        this.currentFillColor = currentFillColor;
    }

    public float getCurrentStrokeWidth() {
        return currentStrokeWidth;
    }

    public void setCurrentStrokeWidth(float currentStrokeWidth) {
        this.currentStrokeWidth = currentStrokeWidth;
    }

    public String getCurrentFontName() {
        return currentFontName;
    }

    public void setCurrentFontName(String currentFontName) {
        this.currentFontName = currentFontName;
    }

    public int getCurrentFontSize() {
        return currentFontSize;
    }

    public void setCurrentFontSize(int currentFontSize) {
        this.currentFontSize = currentFontSize;
    }

    public boolean isModified() {
        return isModified;
    }

    public void setModified(boolean modified) {
        isModified = modified;
    }

    public Shape getSelectedShape() {
        return selectedShape;
    }

    public boolean hasSelectedShape() {
        return selectedShape != null;
    }

    public boolean applyColorToSelected(Color color) {
        if (selectedShape != null) {
            saveStateBeforeAction();
            selectedShape.setColor(color);
            isModified = true;
            repaint();
            return true;
        }
        return false;
    }

    public boolean applyStrokeWidthToSelected(float strokeWidth) {
        if (selectedShape != null) {
            saveStateBeforeAction();
            selectedShape.setStrokeWidth(strokeWidth);
            isModified = true;
            repaint();
            return true;
        }
        return false;
    }

    public boolean applyFillColorToSelected(Color fillColor) {
        if (selectedShape != null) {
            saveStateBeforeAction();
            selectedShape.setFilled(true);
            selectedShape.setFillColor(fillColor);
            isModified = true;
            repaint();
            return true;
        }
        return false;
    }

    public boolean setSelectedShapeFilled(boolean filled) {
        if (selectedShape != null) {
            saveStateBeforeAction();
            selectedShape.setFilled(filled);
            isModified = true;
            repaint();
            return true;
        }
        return false;
    }

    public boolean editSelectedText() {
        if (selectedShape != null && selectedShape instanceof TextShape) {
            TextShape textShape = (TextShape) selectedShape;
            String currentText = textShape.getText();
            String newText = (String) JOptionPane.showInputDialog(this, "请输入文字：", "编辑文字",
                    JOptionPane.QUESTION_MESSAGE, null, null, currentText);
            if (newText != null && !newText.trim().isEmpty()) {
                saveStateBeforeAction();
                textShape.setText(newText);
                isModified = true;
                repaint();
                return true;
            }
        }
        return false;
    }

    public boolean applyFontToSelected(String fontName, int fontSize) {
        if (selectedShape != null && selectedShape instanceof TextShape) {
            saveStateBeforeAction();
            TextShape textShape = (TextShape) selectedShape;
            if (fontName != null) {
                textShape.setFontName(fontName);
            }
            if (fontSize > 0) {
                textShape.setFontSize(fontSize);
            }
            isModified = true;
            repaint();
            return true;
        }
        return false;
    }
}
