package com.photostudio.ui;


import com.photostudio.model.ImageItem;


import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.imageio.ImageIO;


public class MainFrame extends JFrame {


    private final DefaultListModel<ImageItem> imageListModel = new DefaultListModel<>();


    private final ImageCanvas imageCanvas = new ImageCanvas();


    private GalleryPanel galleryPanel;
    private EditorControlsPanel controlsPanel;


    private final Deque<BufferedImage> undoStack = new ArrayDeque<>();
    private final Deque<BufferedImage> redoStack = new ArrayDeque<>();


    private ImageItem selectedItem;


    private JLabel imageInfoLabel;
    private JLabel statusLabel;


    private JButton undoButton;
    private JButton redoButton;
    private JButton saveButton;


    public MainFrame() {
        setupFrame();
        createMenuBar();
        createMainLayout();
        createStatusBar();
        updateActionButtons();
    }


    private void setupFrame() {
        setTitle("Photo Editing Studio");
        setSize(1440, 850);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(20, 22, 29));
        setLayout(new BorderLayout());
    }


    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(23, 25, 33));
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(56, 60, 75)));


        JMenu fileMenu = createMenu("File");
        JMenu editMenu = createMenu("Edit");
        JMenu viewMenu = createMenu("View");


        JMenuItem importItem = createMenuItem("Import Photos");
        JMenuItem saveItem = createMenuItem("Save Edited Image");
        JMenuItem exitItem = createMenuItem("Exit");


        JMenuItem undoItem = createMenuItem("Undo");
        JMenuItem redoItem = createMenuItem("Redo");
        JMenuItem resetItem = createMenuItem("Reset Current Image");


        JMenuItem zoomInItem = createMenuItem("Zoom In");
        JMenuItem zoomOutItem = createMenuItem("Zoom Out");
        JMenuItem resetZoomItem = createMenuItem("Reset Zoom");


        importItem.addActionListener(event -> importImages());
        saveItem.addActionListener(event -> saveImage());
        exitItem.addActionListener(event -> dispose());


        undoItem.addActionListener(event -> undo());
        redoItem.addActionListener(event -> redo());
        resetItem.addActionListener(event -> resetImage());


        zoomInItem.addActionListener(event -> imageCanvas.zoomIn());
        zoomOutItem.addActionListener(event -> imageCanvas.zoomOut());
        resetZoomItem.addActionListener(event -> imageCanvas.resetZoom());


        fileMenu.add(importItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);


        editMenu.add(undoItem);
        editMenu.add(redoItem);
        editMenu.addSeparator();
        editMenu.add(resetItem);


        viewMenu.add(zoomInItem);
        viewMenu.add(zoomOutItem);
        viewMenu.add(resetZoomItem);


        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);


        setJMenuBar(menuBar);
    }


    private void createMainLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(20, 22, 29));


        root.add(createTopBar(), BorderLayout.NORTH);


        galleryPanel = new GalleryPanel(
                imageListModel,
                this::selectImage,
                this::importImages
        );


        controlsPanel = new EditorControlsPanel(
                this::rotateLeft,
                this::rotateRight,
                this::flipHorizontal,
                this::flipVertical,
                this::applyGrayscale,
                this::applySepia,
                this::cropImage,
                this::resizeImage,
                this::resetImage,
                this::changeBrightness,
                this::changeContrast
        );


        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(new Color(20, 22, 29));
        workspace.add(createWorkspaceHeader(), BorderLayout.NORTH);
        workspace.add(imageCanvas, BorderLayout.CENTER);
        workspace.add(createZoomBar(), BorderLayout.SOUTH);


        JSplitPane leftSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                galleryPanel,
                workspace
        );
        leftSplit.setDividerLocation(255);
        leftSplit.setDividerSize(1);
        leftSplit.setBorder(null);
        leftSplit.setEnabled(false);


        JSplitPane mainSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftSplit,
                controlsPanel
        );
        mainSplit.setDividerLocation(1125);
        mainSplit.setDividerSize(1);
        mainSplit.setBorder(null);
        mainSplit.setEnabled(false);


        root.add(mainSplit, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
    }


    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(28, 31, 41));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(58, 63, 79)));
        topBar.setPreferredSize(new Dimension(0, 70));


        JPanel branding = new JPanel();
        branding.setOpaque(false);
        branding.setLayout(new javax.swing.BoxLayout(branding, javax.swing.BoxLayout.X_AXIS));
        branding.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));


        JLabel logoBox = new JLabel("✦", SwingConstants.CENTER);
        logoBox.setForeground(Color.BLACK);
        logoBox.setBackground(new Color(173, 194, 255));
        logoBox.setOpaque(true);
        logoBox.setPreferredSize(new Dimension(36, 36));
        logoBox.setMaximumSize(new Dimension(36, 36));
        logoBox.setFont(new Font("Segoe UI", Font.BOLD, 20));


        JLabel appName = new JLabel("  Photo Editing Studio");
        appName.setForeground(new Color(244, 246, 252));
        appName.setFont(new Font("Segoe UI", Font.BOLD, 18));


        JLabel subtitle = new JLabel("  Creative workspace");
        subtitle.setForeground(new Color(137, 146, 170));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));


        branding.add(logoBox);
        branding.add(appName);
        branding.add(subtitle);


        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new javax.swing.BoxLayout(actions, javax.swing.BoxLayout.X_AXIS));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 18));


        JButton importButton = createTopButton("＋ Import", true);
        undoButton = createTopButton("↶ Undo", false);
        redoButton = createTopButton("↷ Redo", false);
        saveButton = createTopButton("▣ Save", true);


        importButton.addActionListener(event -> importImages());
        undoButton.addActionListener(event -> undo());
        redoButton.addActionListener(event -> redo());
        saveButton.addActionListener(event -> saveImage());


        actions.add(importButton);
        actions.add(javax.swing.Box.createHorizontalStrut(8));
        actions.add(undoButton);
        actions.add(javax.swing.Box.createHorizontalStrut(6));
        actions.add(redoButton);
        actions.add(javax.swing.Box.createHorizontalStrut(8));
        actions.add(saveButton);


        topBar.add(branding, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);


        return topBar;
    }


    private JPanel createWorkspaceHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 27, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 55, 70)));
        header.setPreferredSize(new Dimension(0, 55));


        imageInfoLabel = new JLabel("  Select an image from the gallery");
        imageInfoLabel.setForeground(new Color(174, 182, 202));
        imageInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));


        JLabel workspaceName = new JLabel("CANVAS  ");
        workspaceName.setForeground(new Color(125, 136, 162));
        workspaceName.setFont(new Font("Segoe UI", Font.BOLD, 10));


        header.add(imageInfoLabel, BorderLayout.WEST);
        header.add(workspaceName, BorderLayout.EAST);


        return header;
    }


    private JPanel createZoomBar() {
        JPanel zoomBar = new JPanel(new GridBagLayout());
        zoomBar.setBackground(new Color(25, 27, 36));
        zoomBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(51, 55, 70)));
        zoomBar.setPreferredSize(new Dimension(0, 52));


        JButton zoomOut = createSmallButton("−");
        JButton fit = createSmallButton("Fit");
        JButton zoomIn = createSmallButton("+");


        zoomOut.addActionListener(event -> imageCanvas.zoomOut());
        fit.addActionListener(event -> imageCanvas.resetZoom());
        zoomIn.addActionListener(event -> imageCanvas.zoomIn());


        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(0, 4, 0, 4);


        constraints.gridx = 0;
        zoomBar.add(zoomOut, constraints);


        constraints.gridx = 1;
        zoomBar.add(fit, constraints);


        constraints.gridx = 2;
        zoomBar.add(zoomIn, constraints);


        return zoomBar;
    }


    private void createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(23, 25, 33));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(55, 59, 73)));
        statusBar.setPreferredSize(new Dimension(0, 30));


        statusLabel = new JLabel("  Ready • Import photos to begin");
        statusLabel.setForeground(new Color(133, 143, 166));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));


        JLabel applicationStatus = new JLabel("Java Swing Photo Editor  ");
        applicationStatus.setForeground(new Color(107, 118, 143));
        applicationStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));


        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(applicationStatus, BorderLayout.EAST);


        add(statusBar, BorderLayout.SOUTH);
    }


    private JMenu createMenu(String text) {
        JMenu menu = new JMenu(text);
        menu.setForeground(Color.BLACK);
        menu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return menu;
    }


    private JMenuItem createMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setForeground(Color.BLACK);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return item;
    }


    private JButton createTopButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));


        if (primary) {
            button.setBackground(new Color(173, 194, 255));
        } else {
            button.setBackground(new Color(220, 224, 235));
        }


        return button;
    }


    private JButton createSmallButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.BLACK);
        button.setBackground(new Color(220, 224, 235));
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(66, 71, 89), 1, true),
                BorderFactory.createEmptyBorder(6, 13, 6, 13)
        ));
        return button;
    }


    private void importImages() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import Photos");
        chooser.setMultiSelectionEnabled(true);


        chooser.setFileFilter(new FileNameExtensionFilter(
                "Image files (*.png, *.jpg, *.jpeg, *.bmp)",
                "png",
                "jpg",
                "jpeg",
                "bmp"
        ));


        int option = chooser.showOpenDialog(this);


        if (option != JFileChooser.APPROVE_OPTION) {
            return;
        }


        int importedCount = 0;


        for (File file : chooser.getSelectedFiles()) {
            try {
                BufferedImage image = ImageIO.read(file);


                if (image != null) {
                    ImageItem item = new ImageItem(file, image);
                    imageListModel.addElement(item);
                    importedCount++;
                }
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not import: " + file.getName(),
                        "Import Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }


        if (importedCount > 0) {
            galleryPanel.selectLastImage();
            statusLabel.setText("  Imported " + importedCount + " photo(s) successfully");
        }
    }


    private void selectImage(ImageItem item) {
        selectedItem = item;
        imageCanvas.setImage(item.getImage());
        undoStack.clear();
        redoStack.clear();


        imageInfoLabel.setText(
                "  " + item.getName()
                        + "    •    "
                        + item.getImage().getWidth()
                        + " × "
                        + item.getImage().getHeight()
                        + " px"
        );


        statusLabel.setText("  Editing: " + item.getName());
        controlsPanel.resetAdjustmentSliders();
        updateActionButtons();
    }


    private boolean hasSelectedImage() {
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please import and select an image first.",
                    "No Image Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }


        return true;
    }


    private void pushHistory() {
        if (selectedItem != null) {
            undoStack.push(copyImage(selectedItem.getImage()));
            redoStack.clear();
        }
    }


    private void updateImage(BufferedImage updatedImage, String status) {
        selectedItem.setImage(updatedImage);
        imageCanvas.setImage(updatedImage);
        galleryPanel.getImageList().repaint();
        statusLabel.setText("  " + status);
        updateActionButtons();
    }


    private void rotateLeft() {
        if (!hasSelectedImage()) return;
        pushHistory();
        updateImage(rotate(selectedItem.getImage(), -90), "Rotated image left");
    }


    private void rotateRight() {
        if (!hasSelectedImage()) return;
        pushHistory();
        updateImage(rotate(selectedItem.getImage(), 90), "Rotated image right");
    }


    private void flipHorizontal() {
        if (!hasSelectedImage()) return;
        pushHistory();
        updateImage(flip(selectedItem.getImage(), true), "Flipped image horizontally");
    }


    private void flipVertical() {
        if (!hasSelectedImage()) return;
        pushHistory();
        updateImage(flip(selectedItem.getImage(), false), "Flipped image vertically");
    }


    private void applyGrayscale() {
        if (!hasSelectedImage()) return;
        pushHistory();


        BufferedImage source = selectedItem.getImage();
        BufferedImage result = new BufferedImage(
                source.getWidth(),
                source.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );


        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int pixel = source.getRGB(x, y);


                int alpha = (pixel >> 24) & 0xFF;
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;


                int gray = (red + green + blue) / 3;
                int newPixel = (alpha << 24) | (gray << 16) | (gray << 8) | gray;


                result.setRGB(x, y, newPixel);
            }
        }


        updateImage(result, "Applied grayscale filter");
    }


    private void applySepia() {
        if (!hasSelectedImage()) return;
        pushHistory();


        BufferedImage source = selectedItem.getImage();
        BufferedImage result = new BufferedImage(
                source.getWidth(),
                source.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );


        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int pixel = source.getRGB(x, y);


                int alpha = (pixel >> 24) & 0xFF;
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;


                int newRed = Math.min(255, (int) (red * 0.393 + green * 0.769 + blue * 0.189));
                int newGreen = Math.min(255, (int) (red * 0.349 + green * 0.686 + blue * 0.168));
                int newBlue = Math.min(255, (int) (red * 0.272 + green * 0.534 + blue * 0.131));


                int newPixel = (alpha << 24)
                        | (newRed << 16)
                        | (newGreen << 8)
                        | newBlue;


                result.setRGB(x, y, newPixel);
            }
        }


        updateImage(result, "Applied sepia filter");
    }


    private void changeBrightness(int value) {
        if (selectedItem == null) return;


        BufferedImage source = selectedItem.getImage();
        BufferedImage result = adjustBrightnessAndContrast(source, value, 1.0);


        imageCanvas.setImage(result);
        statusLabel.setText("  Brightness: " + value);
    }


    private void changeContrast(int value) {
        if (selectedItem == null) return;


        double contrast = 1.0 + (value / 100.0);


        BufferedImage source = selectedItem.getImage();
        BufferedImage result = adjustBrightnessAndContrast(source, 0, contrast);


        imageCanvas.setImage(result);
        statusLabel.setText("  Contrast: " + value);
    }


    private void cropImage() {
        if (!hasSelectedImage()) return;


        BufferedImage source = selectedItem.getImage();


        int cropWidth = (int) (source.getWidth() * 0.80);
        int cropHeight = (int) (source.getHeight() * 0.80);


        int x = (source.getWidth() - cropWidth) / 2;
        int y = (source.getHeight() - cropHeight) / 2;


        pushHistory();


        BufferedImage cropped = source.getSubimage(x, y, cropWidth, cropHeight);
        updateImage(copyImage(cropped), "Cropped center area (80%)");
    }


    private void resizeImage() {
        if (!hasSelectedImage()) return;


        String widthText = JOptionPane.showInputDialog(
                this,
                "Enter new image width:",
                selectedItem.getImage().getWidth()
        );


        if (widthText == null) return;


        String heightText = JOptionPane.showInputDialog(
                this,
                "Enter new image height:",
                selectedItem.getImage().getHeight()
        );


        if (heightText == null) return;


        try {
            int width = Integer.parseInt(widthText);
            int height = Integer.parseInt(heightText);


            if (width <= 0 || height <= 0) {
                throw new NumberFormatException();
            }


            BufferedImage source = selectedItem.getImage();
            BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);


            Graphics2D g2 = resized.createGraphics();
            g2.drawImage(source, 0, 0, width, height, null);
            g2.dispose();


            pushHistory();
            updateImage(resized, "Resized image to " + width + " × " + height);


        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid positive width and height values.",
                    "Invalid Size",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private void resetImage() {
        if (!hasSelectedImage()) return;


        if (!undoStack.isEmpty()) {
            undo();
        } else {
            statusLabel.setText("  Nothing to reset yet");
        }
    }


    private void undo() {
        if (selectedItem == null || undoStack.isEmpty()) return;


        redoStack.push(copyImage(selectedItem.getImage()));
        updateImage(undoStack.pop(), "Undid last edit");
        controlsPanel.resetAdjustmentSliders();
    }


    private void redo() {
        if (selectedItem == null || redoStack.isEmpty()) return;


        undoStack.push(copyImage(selectedItem.getImage()));
        updateImage(redoStack.pop(), "Redid last edit");
        controlsPanel.resetAdjustmentSliders();
    }


    private void saveImage() {
        if (!hasSelectedImage()) return;


        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Edited Image");
        chooser.setSelectedFile(new File("edited_" + selectedItem.getName()));


        chooser.setFileFilter(new FileNameExtensionFilter("PNG Image", "png"));
        chooser.setFileFilter(new FileNameExtensionFilter("JPEG Image", "jpg", "jpeg"));


        int option = chooser.showSaveDialog(this);


        if (option != JFileChooser.APPROVE_OPTION) {
            return;
        }


        File outputFile = chooser.getSelectedFile();
        String name = outputFile.getName().toLowerCase();


        String format = name.endsWith(".jpg") || name.endsWith(".jpeg") ? "jpg" : "png";


        if (!name.endsWith(".png") && !name.endsWith(".jpg") && !name.endsWith(".jpeg")) {
            outputFile = new File(outputFile.getAbsolutePath() + ".png");
        }


        try {
            BufferedImage source = selectedItem.getImage();


            BufferedImage saveImage = new BufferedImage(
                    source.getWidth(),
                    source.getHeight(),
                    BufferedImage.TYPE_INT_RGB
            );


            Graphics2D g2 = saveImage.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, saveImage.getWidth(), saveImage.getHeight());
            g2.drawImage(source, 0, 0, null);
            g2.dispose();


            ImageIO.write(saveImage, format, outputFile);


            statusLabel.setText("  Saved successfully: " + outputFile.getName());


            JOptionPane.showMessageDialog(
                    this,
                    "Image saved successfully.\n\n" + outputFile.getAbsolutePath(),
                    "Save Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );


        } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save the image.\n" + exception.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private void updateActionButtons() {
        boolean hasImage = selectedItem != null;


        if (undoButton != null) {
            undoButton.setEnabled(hasImage && !undoStack.isEmpty());
        }


        if (redoButton != null) {
            redoButton.setEnabled(hasImage && !redoStack.isEmpty());
        }


        if (saveButton != null) {
            saveButton.setEnabled(hasImage);
        }
    }


    private BufferedImage rotate(BufferedImage source, int angle) {
        int width = source.getWidth();
        int height = source.getHeight();


        BufferedImage result = new BufferedImage(
                height,
                width,
                BufferedImage.TYPE_INT_ARGB
        );


        Graphics2D g2 = result.createGraphics();


        if (angle == 90) {
            g2.translate(height, 0);
            g2.rotate(Math.toRadians(90));
        } else {
            g2.translate(0, width);
            g2.rotate(Math.toRadians(-90));
        }


        g2.drawImage(source, 0, 0, null);
        g2.dispose();


        return result;
    }


    private BufferedImage flip(BufferedImage source, boolean horizontal) {
        BufferedImage result = new BufferedImage(
                source.getWidth(),
                source.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );


        Graphics2D g2 = result.createGraphics();


        if (horizontal) {
            g2.drawImage(
                    source,
                    source.getWidth(),
                    0,
                    -source.getWidth(),
                    source.getHeight(),
                    null
            );
        } else {
            g2.drawImage(
                    source,
                    0,
                    source.getHeight(),
                    source.getWidth(),
                    -source.getHeight(),
                    null
            );
        }


        g2.dispose();
        return result;
    }


    private BufferedImage adjustBrightnessAndContrast(
            BufferedImage source,
            int brightness,
            double contrast
    ) {
        BufferedImage result = new BufferedImage(
                source.getWidth(),
                source.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );


        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int pixel = source.getRGB(x, y);


                int alpha = (pixel >> 24) & 0xFF;
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;


                red = clamp((int) (((red - 128) * contrast) + 128 + brightness));
                green = clamp((int) (((green - 128) * contrast) + 128 + brightness));
                blue = clamp((int) (((blue - 128) * contrast) + 128 + brightness));


                int newPixel = (alpha << 24)
                        | (red << 16)
                        | (green << 8)
                        | blue;


                result.setRGB(x, y, newPixel);
            }
        }


        return result;
    }


    private int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }


    private BufferedImage copyImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(
                source.getWidth(),
                source.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );


        Graphics2D g2 = copy.createGraphics();
        g2.drawImage(source, 0, 0, null);
        g2.dispose();


        return copy;
    }
}