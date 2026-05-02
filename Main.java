import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main {
    private static final String APP_TITLE = "简易画板";
    private static final int DEFAULT_WIDTH = 1000;
    private static final int DEFAULT_HEIGHT = 700;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame(APP_TITLE);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        DrawingBoard drawingBoard = new DrawingBoard();
        Toolbar toolbar = new Toolbar(drawingBoard);

        JMenuBar menuBar = createMenuBar(frame, drawingBoard, toolbar);
        frame.setJMenuBar(menuBar);

        JScrollPane scrollPane = new JScrollPane(drawingBoard);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        frame.add(toolbar, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        JLabel statusBar = createStatusBar(drawingBoard);
        frame.add(statusBar, BorderLayout.SOUTH);

        frame.setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        frame.setMinimumSize(new Dimension(800, 600));
        frame.setLocationRelativeTo(null);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (drawingBoard.isModified()) {
                    int result = JOptionPane.showConfirmDialog(frame,
                            "画布内容已修改，是否要保存？", "提示",
                            JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

                    if (result == JOptionPane.YES_OPTION) {
                        drawingBoard.saveAsImage();
                        frame.dispose();
                        System.exit(0);
                    } else if (result == JOptionPane.NO_OPTION) {
                        frame.dispose();
                        System.exit(0);
                    }
                } else {
                    frame.dispose();
                    System.exit(0);
                }
            }
        });

        setupKeyboardShortcuts(frame, drawingBoard, toolbar);

        frame.setVisible(true);
        drawingBoard.requestFocusInWindow();
    }

    private static JMenuBar createMenuBar(JFrame frame, DrawingBoard drawingBoard, Toolbar toolbar) {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("文件(F)");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        JMenuItem saveItem = new JMenuItem("保存图片(S)", KeyEvent.VK_S);
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.saveAsImage();
            }
        });
        fileMenu.add(saveItem);

        JMenuItem loadItem = new JMenuItem("加载图片(L)", KeyEvent.VK_L);
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        loadItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.loadImage();
                toolbar.updateButtonStates();
            }
        });
        fileMenu.add(loadItem);

        fileMenu.addSeparator();

        JMenuItem canvasSizeItem = new JMenuItem("画布大小(C)", KeyEvent.VK_C);
        canvasSizeItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JTextField widthField = new JTextField(String.valueOf(drawingBoard.getCanvasWidth()), 5);
                JTextField heightField = new JTextField(String.valueOf(drawingBoard.getCanvasHeight()), 5);

                JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
                panel.add(new JLabel("宽度:"));
                panel.add(widthField);
                panel.add(new JLabel("高度:"));
                panel.add(heightField);

                int result = JOptionPane.showConfirmDialog(frame, panel, "设置画布大小",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    try {
                        int width = Integer.parseInt(widthField.getText().trim());
                        int height = Integer.parseInt(heightField.getText().trim());

                        if (width <= 0 || height <= 0 || width > 4096 || height > 4096) {
                            JOptionPane.showMessageDialog(frame, "请输入有效的尺寸（1-4096像素）！", "错误", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        drawingBoard.setCanvasSize(width, height);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(frame, "请输入有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        fileMenu.add(canvasSizeItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("退出(X)", KeyEvent.VK_X);
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, KeyEvent.ALT_DOWN_MASK));
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
            }
        });
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("编辑(E)");
        editMenu.setMnemonic(KeyEvent.VK_E);

        JMenuItem undoItem = new JMenuItem("撤销(U)", KeyEvent.VK_U);
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.undo();
                toolbar.updateButtonStates();
            }
        });
        editMenu.add(undoItem);

        JMenuItem redoItem = new JMenuItem("重做(R)", KeyEvent.VK_R);
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, KeyEvent.CTRL_DOWN_MASK));
        redoItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.redo();
                toolbar.updateButtonStates();
            }
        });
        editMenu.add(redoItem);

        editMenu.addSeparator();

        JMenuItem deleteItem = new JMenuItem("删除选中(D)", KeyEvent.VK_D);
        deleteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        deleteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.deleteSelected();
                toolbar.updateButtonStates();
            }
        });
        editMenu.add(deleteItem);

        JMenuItem clearItem = new JMenuItem("清空画布(L)", KeyEvent.VK_L);
        clearItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
        clearItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int result = JOptionPane.showConfirmDialog(frame,
                        "确定要清空画布吗？此操作可撤销。", "确认清空",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.YES_OPTION) {
                    drawingBoard.clearAll();
                    toolbar.updateButtonStates();
                }
            }
        });
        editMenu.add(clearItem);

        JMenu helpMenu = new JMenu("帮助(H)");
        helpMenu.setMnemonic(KeyEvent.VK_H);

        JMenuItem aboutItem = new JMenuItem("关于(A)", KeyEvent.VK_A);
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(frame,
                        "简易画板 v1.0\n\n" +
                        "功能说明：\n" +
                        "• 绘制直线、矩形、圆形等基本图形\n" +
                        "• 选择图形后可移动、缩放、删除\n" +
                        "• 支持撤销/重做操作\n" +
                        "• 可保存为图片、加载图片进行编辑\n" +
                        "• 支持添加文字、填充颜色\n" +
                        "• 可自定义画布大小",
                        "关于",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        helpMenu.add(aboutItem);

        JMenuItem helpItem = new JMenuItem("使用说明(H)", KeyEvent.VK_H);
        helpItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        helpItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(frame,
                        "使用说明：\n\n" +
                        "1. 绘图工具：\n" +
                        "   - 选择：点击图形可选中，拖动画布空白处取消选中\n" +
                        "   - 直线/矩形/圆形：按住鼠标拖动绘制\n" +
                        "   - 文字：点击画布后输入文字\n" +
                        "   - 填充：点击已绘制的图形进行填充\n" +
                        "   - 删除：点击图形进行删除\n\n" +
                        "2. 编辑操作：\n" +
                        "   - 移动图形：选中后拖动\n" +
                        "   - 缩放图形：选中后拖动右下角的控制点\n" +
                        "   - 撤销/重做：点击按钮或使用快捷键 Ctrl+Z / Ctrl+Y\n\n" +
                        "3. 快捷键：\n" +
                        "   - Ctrl+S：保存图片\n" +
                        "   - Ctrl+O：加载图片\n" +
                        "   - Ctrl+Z：撤销\n" +
                        "   - Ctrl+Y：重做\n" +
                        "   - Delete：删除选中图形",
                        "使用说明",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        helpMenu.add(helpItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private static JLabel createStatusBar(DrawingBoard drawingBoard) {
        JLabel statusBar = new JLabel("  就绪 | 提示：选择绘图工具后在画布上拖动鼠标绘制图形");
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
        statusBar.setFont(new Font("宋体", Font.PLAIN, 12));
        statusBar.setPreferredSize(new Dimension(statusBar.getPreferredSize().width, 25));

        MouseMotionAdapter mouseMotionAdapter = new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                statusBar.setText(String.format("  坐标: (%d, %d) | 画布大小: %d×%d",
                        e.getX(), e.getY(),
                        drawingBoard.getCanvasWidth(), drawingBoard.getCanvasHeight()));
            }
        };

        drawingBoard.addMouseMotionListener(mouseMotionAdapter);

        return statusBar;
    }

    private static void setupKeyboardShortcuts(JFrame frame, DrawingBoard drawingBoard, Toolbar toolbar) {
        InputMap inputMap = frame.getRootPane().getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap actionMap = frame.getRootPane().getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteSelected");
        actionMap.put("deleteSelected", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.deleteSelected();
                toolbar.updateButtonStates();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "deleteSelected2");
        actionMap.put("deleteSelected2", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.deleteSelected();
                toolbar.updateButtonStates();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "deselectAll");
        actionMap.put("deselectAll", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.setCurrentTool(DrawingBoard.ToolType.SELECT);
                drawingBoard.repaint();
            }
        });
    }
}
