package com.photostudio.model;

import java.awt.image.BufferedImage;
import java.io.File;

public class ImageItem {

    private final File file;
    private final String name;
    private final BufferedImage originalImage;
    private BufferedImage image;

    public ImageItem(File file, BufferedImage image) {
        this.file = file;
        this.name = file.getName();
        this.originalImage = copyImage(image);
        this.image = image;
    }

    public File getFile() {
        return file;
    }

    public String getName() {
        return name;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public BufferedImage getOriginalImage() {
        return originalImage;
    }

    public void resetToOriginal() {
        this.image = copyImage(originalImage);
    }

    private BufferedImage copyImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(
                source.getWidth(),
                source.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        java.awt.Graphics2D graphics = copy.createGraphics();
        graphics.drawImage(source, 0, 0, null);
        graphics.dispose();

        return copy;
    }
}