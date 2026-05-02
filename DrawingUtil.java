import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class DrawingUtil {
    private Stack<List<Shape>> undoStack;
    private Stack<List<Shape>> redoStack;
    private int maxHistorySize;

    public DrawingUtil() {
        undoStack = new Stack<>();
        redoStack = new Stack<>();
        maxHistorySize = 50;
    }

    public void saveState(List<Shape> shapes) {
        List<Shape> shapesCopy = new ArrayList<>();
        for (Shape shape : shapes) {
            shapesCopy.add(shape.clone());
        }

        undoStack.push(shapesCopy);
        redoStack.clear();

        if (undoStack.size() > maxHistorySize) {
            undoStack.remove(0);
        }
    }

    public List<Shape> undo(List<Shape> currentShapes) {
        if (!undoStack.isEmpty()) {
            List<Shape> currentCopy = new ArrayList<>();
            for (Shape shape : currentShapes) {
                currentCopy.add(shape.clone());
            }
            redoStack.push(currentCopy);

            return undoStack.pop();
        }
        return currentShapes;
    }

    public List<Shape> redo(List<Shape> currentShapes) {
        if (!redoStack.isEmpty()) {
            List<Shape> currentCopy = new ArrayList<>();
            for (Shape shape : currentShapes) {
                currentCopy.add(shape.clone());
            }
            undoStack.push(currentCopy);

            return redoStack.pop();
        }
        return currentShapes;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void clearHistory() {
        undoStack.clear();
        redoStack.clear();
    }

    public static boolean saveAsImage(Component component, int width, int height) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存图片");
        fileChooser.setSelectedFile(new File("drawing.png"));

        String[] extensions = {"png", "jpg", "jpeg", "bmp", "gif"};
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG 图片 (*.png)", "png"));
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("JPEG 图片 (*.jpg, *.jpeg)", "jpg", "jpeg"));
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("BMP 图片 (*.bmp)", "bmp"));
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("GIF 图片 (*.gif)", "gif"));

        int result = fileChooser.showSaveDialog(component);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String format = getFormatFromExtension(file);

            try {
                BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = image.createGraphics();
                g2d.setColor(Color.WHITE);
                g2d.fillRect(0, 0, width, height);

                component.printAll(g2d);
                g2d.dispose();

                if (format.equals("jpg") || format.equals("jpeg")) {
                    BufferedImage rgbImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = rgbImage.createGraphics();
                    g.setColor(Color.WHITE);
                    g.fillRect(0, 0, width, height);
                    g.drawImage(image, 0, 0, null);
                    g.dispose();
                    ImageIO.write(rgbImage, format, file);
                } else {
                    ImageIO.write(image, format, file);
                }

                JOptionPane.showMessageDialog(component, "图片保存成功！", "保存成功", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } catch (IOException e) {
                JOptionPane.showMessageDialog(component, "保存图片失败：" + e.getMessage(), "保存错误", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }

    private static String getFormatFromExtension(File file) {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "jpg";
        } else if (name.endsWith(".png")) {
            return "png";
        } else if (name.endsWith(".bmp")) {
            return "bmp";
        } else if (name.endsWith(".gif")) {
            return "gif";
        }
        return "png";
    }

    public static BufferedImage loadImage(Component component) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择图片");

        String[] extensions = {"png", "jpg", "jpeg", "bmp", "gif"};
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("图片文件 (*.png, *.jpg, *.jpeg, *.bmp, *.gif)", extensions));

        int result = fileChooser.showOpenDialog(component);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                BufferedImage image = ImageIO.read(file);
                if (image == null) {
                    JOptionPane.showMessageDialog(component, "无法读取图片文件，请选择有效的图片格式。", "加载错误", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                return image;
            } catch (IOException e) {
                JOptionPane.showMessageDialog(component, "加载图片失败：" + e.getMessage(), "加载错误", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    public static List<Shape> convertImageToShapes(BufferedImage image, int startX, int startY) {
        List<Shape> shapes = new ArrayList<>();
        int width = image.getWidth();
        int height = image.getHeight();

        int step = 3;
        for (int y = 0; y < height; y += step) {
            for (int x = 0; x < width; x += step) {
                int pixel = image.getRGB(x, y);
                int alpha = (pixel >> 24) & 0xff;
                if (alpha < 128) continue;

                int red = (pixel >> 16) & 0xff;
                int green = (pixel >> 8) & 0xff;
                int blue = pixel & 0xff;

                Color color = new Color(red, green, blue);

                Rectangle rect = new Rectangle(
                        startX + x,
                        startY + y,
                        startX + x + step,
                        startY + y + step,
                        color,
                        1.0f,
                        true,
                        color
                );
                shapes.add(rect);
            }
        }

        return shapes;
    }

    public static Shape createFilledShape(Shape originalShape, Color fillColor) {
        Shape newShape = originalShape.clone();
        newShape.setFilled(true);
        newShape.setFillColor(fillColor);
        return newShape;
    }

    public static int getMaxHistorySize() {
        return 50;
    }

    public void setMaxHistorySize(int maxHistorySize) {
        this.maxHistorySize = maxHistorySize;
    }
}
