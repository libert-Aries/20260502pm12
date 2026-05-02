import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Toolbar extends JToolBar {
    private DrawingBoard drawingBoard;

    private JToggleButton selectButton;
    private JToggleButton lineButton;
    private JToggleButton rectButton;
    private JToggleButton circleButton;
    private JToggleButton textButton;
    private JToggleButton fillButton;
    private JToggleButton eraserButton;
    private ButtonGroup toolGroup;

    private JButton strokeColorButton;
    private JButton fillColorButton;
    private JComboBox<String> strokeWidthComboBox;
    private JComboBox<String> fontComboBox;
    private JComboBox<String> fontSizeComboBox;

    private JButton undoButton;
    private JButton redoButton;
    private JButton clearButton;
    private JButton deleteButton;

    private JButton saveButton;
    private JButton loadButton;
    private JButton canvasSizeButton;

    private Color currentStrokeColor;
    private Color currentFillColor;

    private String[] fontNames;
    private static final String[] STROKE_WIDTHS = {"1", "2", "3", "4", "5", "8", "10", "15", "20"};
    private static final String[] FONT_SIZES = {"12", "14", "16", "18", "20", "24", "28", "32", "36", "48", "64"};

    private static final Color[] COMMON_COLORS = {
            Color.BLACK, Color.WHITE, Color.GRAY, Color.DARK_GRAY, Color.LIGHT_GRAY,
            Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.CYAN, Color.MAGENTA,
            Color.ORANGE, Color.PINK, new Color(128, 0, 128), new Color(0, 128, 128),
            new Color(128, 128, 0), new Color(165, 42, 42), new Color(0, 100, 0),
            new Color(70, 130, 180), new Color(255, 215, 0)
    };

    public Toolbar(DrawingBoard drawingBoard) {
        this.drawingBoard = drawingBoard;
        this.currentStrokeColor = Color.BLACK;
        this.currentFillColor = Color.LIGHT_GRAY;

        setFloatable(false);
        setBorderPainted(true);
        setBorder(new EmptyBorder(5, 5, 5, 5));

        fontNames = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();

        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));

        createToolButtons();
        createSeparator();
        createColorButtons();
        createSeparator();
        createStrokeWidthCombo();
        createSeparator();
        createFontControls();
        createSeparator();
        createEditButtons();
        createSeparator();
        createFileButtons();
    }

    private void createSeparator() {
        addSeparator(new Dimension(10, getHeight()));
    }

    private void createToolButtons() {
        toolGroup = new ButtonGroup();

        selectButton = createToolButton("选择", "SELECT");
        lineButton = createToolButton("直线", "LINE");
        rectButton = createToolButton("矩形", "RECTANGLE");
        circleButton = createToolButton("圆形", "CIRCLE");
        textButton = createToolButton("文字", "TEXT");
        fillButton = createToolButton("填充", "FILL");
        eraserButton = createToolButton("删除", "ERASER");

        add(selectButton);
        add(lineButton);
        add(rectButton);
        add(circleButton);
        add(textButton);
        add(fillButton);
        add(eraserButton);

        rectButton.setSelected(true);
    }

    private JToggleButton createToolButton(String text, String toolType) {
        JToggleButton button = new JToggleButton(text);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(60, 30));
        button.setFont(new Font("宋体", Font.PLAIN, 12));
        toolGroup.add(button);

        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch (toolType) {
                    case "SELECT":
                        drawingBoard.setCurrentTool(DrawingBoard.ToolType.SELECT);
                        break;
                    case "LINE":
                        drawingBoard.setCurrentTool(DrawingBoard.ToolType.LINE);
                        break;
                    case "RECTANGLE":
                        drawingBoard.setCurrentTool(DrawingBoard.ToolType.RECTANGLE);
                        break;
                    case "CIRCLE":
                        drawingBoard.setCurrentTool(DrawingBoard.ToolType.CIRCLE);
                        break;
                    case "TEXT":
                        drawingBoard.setCurrentTool(DrawingBoard.ToolType.TEXT);
                        break;
                    case "FILL":
                        drawingBoard.setCurrentTool(DrawingBoard.ToolType.FILL);
                        break;
                    case "ERASER":
                        drawingBoard.setCurrentTool(DrawingBoard.ToolType.ERASER);
                        break;
                }
            }
        });

        return button;
    }

    private void createColorButtons() {
        strokeColorButton = new JButton("线条颜色");
        strokeColorButton.setPreferredSize(new Dimension(80, 30));
        strokeColorButton.setFont(new Font("宋体", Font.PLAIN, 12));
        strokeColorButton.setFocusPainted(false);
        strokeColorButton.setBackground(currentStrokeColor);
        strokeColorButton.setForeground(getContrastColor(currentStrokeColor));
        strokeColorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color newColor = showColorDialog("选择线条颜色", currentStrokeColor);
                if (newColor != null) {
                    currentStrokeColor = newColor;
                    strokeColorButton.setBackground(currentStrokeColor);
                    strokeColorButton.setForeground(getContrastColor(currentStrokeColor));

                    if (drawingBoard.hasSelectedShape()) {
                        int result = JOptionPane.showConfirmDialog(drawingBoard,
                                "是否将颜色应用到选中的图形？\n\n" +
                                "• 点击\"是\"：应用到选中图形\n" +
                                "• 点击\"否\"：仅设置默认颜色",
                                "应用颜色",
                                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                        if (result == JOptionPane.YES_OPTION) {
                            drawingBoard.applyColorToSelected(currentStrokeColor);
                            updateButtonStates();
                        } else {
                            drawingBoard.setCurrentColor(currentStrokeColor);
                        }
                    } else {
                        drawingBoard.setCurrentColor(currentStrokeColor);
                    }
                }
            }
        });

        fillColorButton = new JButton("填充颜色");
        fillColorButton.setPreferredSize(new Dimension(80, 30));
        fillColorButton.setFont(new Font("宋体", Font.PLAIN, 12));
        fillColorButton.setFocusPainted(false);
        fillColorButton.setBackground(currentFillColor);
        fillColorButton.setForeground(getContrastColor(currentFillColor));
        fillColorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color newColor = showColorDialog("选择填充颜色", currentFillColor);
                if (newColor != null) {
                    currentFillColor = newColor;
                    fillColorButton.setBackground(currentFillColor);
                    fillColorButton.setForeground(getContrastColor(currentFillColor));

                    if (drawingBoard.hasSelectedShape()) {
                        int result = JOptionPane.showConfirmDialog(drawingBoard,
                                "是否将填充颜色应用到选中的图形？\n\n" +
                                "• 点击\"是\"：应用到选中图形\n" +
                                "• 点击\"否\"：仅设置默认填充颜色",
                                "应用填充颜色",
                                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                        if (result == JOptionPane.YES_OPTION) {
                            drawingBoard.applyFillColorToSelected(currentFillColor);
                            updateButtonStates();
                        } else {
                            drawingBoard.setCurrentFillColor(currentFillColor);
                        }
                    } else {
                        drawingBoard.setCurrentFillColor(currentFillColor);
                    }
                }
            }
        });

        add(strokeColorButton);
        add(fillColorButton);
    }

    private Color getContrastColor(Color color) {
        int brightness = (color.getRed() * 299 + color.getGreen() * 587 + color.getBlue() * 114) / 1000;
        return brightness > 128 ? Color.BLACK : Color.WHITE;
    }

    private Color showColorDialog(String title, Color initialColor) {
        JPanel colorPanel = new JPanel(new GridLayout(4, 5, 5, 5));
        ButtonGroup colorGroup = new ButtonGroup();
        JRadioButton[] colorButtons = new JRadioButton[COMMON_COLORS.length];
        JRadioButton customButton = new JRadioButton("自定义");

        for (int i = 0; i < COMMON_COLORS.length; i++) {
            final Color color = COMMON_COLORS[i];
            colorButtons[i] = new JRadioButton();
            colorButtons[i].setOpaque(true);
            colorButtons[i].setBackground(color);
            colorButtons[i].setPreferredSize(new Dimension(30, 30));
            colorGroup.add(colorButtons[i]);
            colorPanel.add(colorButtons[i]);

            if (color.equals(initialColor)) {
                colorButtons[i].setSelected(true);
            }
        }

        colorGroup.add(customButton);

        JColorChooser colorChooser = new JColorChooser(initialColor);
        colorChooser.setBorder(BorderFactory.createTitledBorder("自定义颜色"));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel commonPanel = new JPanel(new BorderLayout());
        commonPanel.setBorder(BorderFactory.createTitledBorder("常用颜色"));
        commonPanel.add(colorPanel, BorderLayout.CENTER);
        panel.add(commonPanel, BorderLayout.NORTH);

        panel.add(colorChooser, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            for (int i = 0; i < colorButtons.length; i++) {
                if (colorButtons[i].isSelected()) {
                    return COMMON_COLORS[i];
                }
            }
            return colorChooser.getColor();
        }

        return null;
    }

    private void createStrokeWidthCombo() {
        JLabel label = new JLabel("线条粗细:");
        label.setFont(new Font("宋体", Font.PLAIN, 12));

        strokeWidthComboBox = new JComboBox<>(STROKE_WIDTHS);
        strokeWidthComboBox.setSelectedItem("3");
        strokeWidthComboBox.setPreferredSize(new Dimension(50, 25));
        strokeWidthComboBox.setFont(new Font("宋体", Font.PLAIN, 12));
        strokeWidthComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = (String) strokeWidthComboBox.getSelectedItem();
                if (selected != null) {
                    float width = Float.parseFloat(selected);

                    if (drawingBoard.hasSelectedShape()) {
                        int result = JOptionPane.showConfirmDialog(drawingBoard,
                                "是否将粗细应用到选中的图形？\n\n" +
                                "• 点击\"是\"：应用到选中图形\n" +
                                "• 点击\"否\"：仅设置默认粗细",
                                "应用线条粗细",
                                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                        if (result == JOptionPane.YES_OPTION) {
                            drawingBoard.applyStrokeWidthToSelected(width);
                            updateButtonStates();
                        } else {
                            drawingBoard.setCurrentStrokeWidth(width);
                        }
                    } else {
                        drawingBoard.setCurrentStrokeWidth(width);
                    }
                }
            }
        });

        add(label);
        add(strokeWidthComboBox);
    }

    private void createFontControls() {
        JLabel fontLabel = new JLabel("字体:");
        fontLabel.setFont(new Font("宋体", Font.PLAIN, 12));

        fontComboBox = new JComboBox<>(fontNames);
        fontComboBox.setSelectedItem("宋体");
        fontComboBox.setPreferredSize(new Dimension(100, 25));
        fontComboBox.setFont(new Font("宋体", Font.PLAIN, 12));
        fontComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = (String) fontComboBox.getSelectedItem();
                if (selected != null) {
                    Shape selectedShape = drawingBoard.getSelectedShape();
                    if (selectedShape != null && selectedShape instanceof TextShape) {
                        int result = JOptionPane.showConfirmDialog(drawingBoard,
                                "是否将字体应用到选中的文字？\n\n" +
                                "• 点击\"是\"：应用到选中文字\n" +
                                "• 点击\"否\"：仅设置默认字体",
                                "应用字体",
                                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                        if (result == JOptionPane.YES_OPTION) {
                            drawingBoard.applyFontToSelected(selected, -1);
                            updateButtonStates();
                        } else {
                            drawingBoard.setCurrentFontName(selected);
                        }
                    } else {
                        drawingBoard.setCurrentFontName(selected);
                    }
                }
            }
        });

        JLabel sizeLabel = new JLabel("字号:");
        sizeLabel.setFont(new Font("宋体", Font.PLAIN, 12));

        fontSizeComboBox = new JComboBox<>(FONT_SIZES);
        fontSizeComboBox.setSelectedItem("24");
        fontSizeComboBox.setPreferredSize(new Dimension(60, 25));
        fontSizeComboBox.setFont(new Font("宋体", Font.PLAIN, 12));
        fontSizeComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = (String) fontSizeComboBox.getSelectedItem();
                if (selected != null) {
                    int size = Integer.parseInt(selected);
                    Shape selectedShape = drawingBoard.getSelectedShape();
                    if (selectedShape != null && selectedShape instanceof TextShape) {
                        int result = JOptionPane.showConfirmDialog(drawingBoard,
                                "是否将字号应用到选中的文字？\n\n" +
                                "• 点击\"是\"：应用到选中文字\n" +
                                "• 点击\"否\"：仅设置默认字号",
                                "应用字号",
                                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                        if (result == JOptionPane.YES_OPTION) {
                            drawingBoard.applyFontToSelected(null, size);
                            updateButtonStates();
                        } else {
                            drawingBoard.setCurrentFontSize(size);
                        }
                    } else {
                        drawingBoard.setCurrentFontSize(size);
                    }
                }
            }
        });

        JButton editTextButton = new JButton("编辑文字");
        editTextButton.setPreferredSize(new Dimension(80, 30));
        editTextButton.setFont(new Font("宋体", Font.PLAIN, 12));
        editTextButton.setFocusPainted(false);
        editTextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Shape selectedShape = drawingBoard.getSelectedShape();
                if (selectedShape != null && selectedShape instanceof TextShape) {
                    drawingBoard.editSelectedText();
                    updateButtonStates();
                } else {
                    JOptionPane.showMessageDialog(drawingBoard,
                            "请先选择一个文字图形！",
                            "提示",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        add(fontLabel);
        add(fontComboBox);
        add(sizeLabel);
        add(fontSizeComboBox);
        add(editTextButton);
    }

    private void createEditButtons() {
        undoButton = new JButton("撤销");
        undoButton.setPreferredSize(new Dimension(60, 30));
        undoButton.setFont(new Font("宋体", Font.PLAIN, 12));
        undoButton.setFocusPainted(false);
        undoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.undo();
                updateButtonStates();
            }
        });

        redoButton = new JButton("重做");
        redoButton.setPreferredSize(new Dimension(60, 30));
        redoButton.setFont(new Font("宋体", Font.PLAIN, 12));
        redoButton.setFocusPainted(false);
        redoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.redo();
                updateButtonStates();
            }
        });

        clearButton = new JButton("清空");
        clearButton.setPreferredSize(new Dimension(60, 30));
        clearButton.setFont(new Font("宋体", Font.PLAIN, 12));
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int result = JOptionPane.showConfirmDialog(drawingBoard,
                        "确定要清空画布吗？此操作可撤销。", "确认清空",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.YES_OPTION) {
                    drawingBoard.clearAll();
                    updateButtonStates();
                }
            }
        });

        deleteButton = new JButton("删除选中");
        deleteButton.setPreferredSize(new Dimension(80, 30));
        deleteButton.setFont(new Font("宋体", Font.PLAIN, 12));
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.deleteSelected();
                updateButtonStates();
            }
        });

        add(undoButton);
        add(redoButton);
        add(clearButton);
        add(deleteButton);

        updateButtonStates();
    }

    private void createFileButtons() {
        saveButton = new JButton("保存");
        saveButton.setPreferredSize(new Dimension(60, 30));
        saveButton.setFont(new Font("宋体", Font.PLAIN, 12));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.saveAsImage();
            }
        });

        loadButton = new JButton("加载图片");
        loadButton.setPreferredSize(new Dimension(80, 30));
        loadButton.setFont(new Font("宋体", Font.PLAIN, 12));
        loadButton.setFocusPainted(false);
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                drawingBoard.loadImage();
                updateButtonStates();
            }
        });

        canvasSizeButton = new JButton("画布大小");
        canvasSizeButton.setPreferredSize(new Dimension(80, 30));
        canvasSizeButton.setFont(new Font("宋体", Font.PLAIN, 12));
        canvasSizeButton.setFocusPainted(false);
        canvasSizeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCanvasSizeDialog();
            }
        });

        add(saveButton);
        add(loadButton);
        add(canvasSizeButton);
    }

    private void showCanvasSizeDialog() {
        JTextField widthField = new JTextField(String.valueOf(drawingBoard.getCanvasWidth()), 5);
        JTextField heightField = new JTextField(String.valueOf(drawingBoard.getCanvasHeight()), 5);

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("宽度:"));
        panel.add(widthField);
        panel.add(new JLabel("高度:"));
        panel.add(heightField);

        String[] presets = {"自定义", "800×600", "1024×768", "1280×720", "1920×1080", "A4(210×297)"};
        JComboBox<String> presetCombo = new JComboBox<>(presets);
        presetCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = (String) presetCombo.getSelectedItem();
                if (selected != null) {
                    switch (selected) {
                        case "800×600":
                            widthField.setText("800");
                            heightField.setText("600");
                            break;
                        case "1024×768":
                            widthField.setText("1024");
                            heightField.setText("768");
                            break;
                        case "1280×720":
                            widthField.setText("1280");
                            heightField.setText("720");
                            break;
                        case "1920×1080":
                            widthField.setText("1920");
                            heightField.setText("1080");
                            break;
                        case "A4(210×297)":
                            widthField.setText("595");
                            heightField.setText("842");
                            break;
                    }
                }
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.add(new JLabel("预设尺寸:"), BorderLayout.NORTH);
        mainPanel.add(presetCombo, BorderLayout.CENTER);
        mainPanel.add(panel, BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, mainPanel, "设置画布大小",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int width = Integer.parseInt(widthField.getText().trim());
                int height = Integer.parseInt(heightField.getText().trim());

                if (width <= 0 || height <= 0) {
                    JOptionPane.showMessageDialog(this, "宽度和高度必须大于0！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (width > 4096 || height > 4096) {
                    JOptionPane.showMessageDialog(this, "宽度和高度不能超过4096像素！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                drawingBoard.setCanvasSize(width, height);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "请输入有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void updateButtonStates() {
        undoButton.setEnabled(drawingBoard.canUndo());
        redoButton.setEnabled(drawingBoard.canRedo());
    }
}
