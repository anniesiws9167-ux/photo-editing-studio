package com.photostudio.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;

public class ImageEditor {

    public static BufferedImage crop(BufferedImage src, int x, int y, int width, int height) {
        int maxX = src.getWidth();
        int maxY = src.getHeight();

        x = Math.max(0, x);
        y = Math.max(0, y);
        width = Math.min(width, maxX - x);
        height = Math.min(height, maxY - y);

        if (width <= 0 || height <= 0) {
            return copy(src);
        }

        return src.getSubimage(x, y, width, height);
    }

    public static BufferedImage rotate(BufferedImage src, double degrees) {
        double radians = Math.toRadians(degrees);

        double sin = Math.abs(Math.sin(radians));
        double cos = Math.abs(Math.cos(radians));

        int w = src.getWidth();
        int h = src.getHeight();

        int newWidth = (int) Math.floor(w * cos + h * sin);
        int newHeight = (int) Math.floor(h * cos + w * sin);

        BufferedImage result = createCompatibleImage(newWidth, newHeight);
        Graphics2D g2 = result.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g2.translate((newWidth - w) / 2.0, (newHeight - h) / 2.0);
        g2.rotate(radians, w / 2.0, h / 2.0);
        g2.drawImage(src, 0, 0, null);
        g2.dispose();

        return result;
    }

    public static BufferedImage resize(BufferedImage src, int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) {
            return copy(src);
        }

        BufferedImage result = createCompatibleImage(newWidth, newHeight);
        Graphics2D g2 = result.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);

        g2.drawImage(src, 0, 0, newWidth, newHeight, null);
        g2.dispose();

        return result;
    }

    public static BufferedImage flipHorizontal(BufferedImage src) {
        BufferedImage result = createCompatibleImage(src.getWidth(), src.getHeight());
        Graphics2D g2 = result.createGraphics();

        g2.drawImage(src, src.getWidth(), 0, -src.getWidth(), src.getHeight(), null);
        g2.dispose();

        return result;
    }

    public static BufferedImage flipVertical(BufferedImage src) {
        BufferedImage result = createCompatibleImage(src.getWidth(), src.getHeight());
        Graphics2D g2 = result.createGraphics();

        g2.drawImage(src, 0, src.getHeight(), src.getWidth(), -src.getHeight(), null);
        g2.dispose();

        return result;
    }

    public static BufferedImage adjustBrightnessContrast(
            BufferedImage src, float brightness, float contrast) {

        RescaleOp op = new RescaleOp(contrast, brightness, null);
        return op.filter(src, null);
    }

    public static BufferedImage grayscale(BufferedImage src) {
        BufferedImage result = createCompatibleImage(src.getWidth(), src.getHeight());

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int rgb = src.getRGB(x, y);

                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                int gray = (r + g + b) / 3;

                int newRgb = (255 << 24) | (gray << 16) | (gray << 8) | gray;
                result.setRGB(x, y, newRgb);
            }
        }

        return result;
    }

    public static BufferedImage sepia(BufferedImage src) {
        BufferedImage result = createCompatibleImage(src.getWidth(), src.getHeight());

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int rgb = src.getRGB(x, y);

                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                int newRed = Math.min(255, (int) ((r * 0.393) + (g * 0.769) + (b * 0.189)));
                int newGreen = Math.min(255, (int) ((r * 0.349) + (g * 0.686) + (b * 0.168)));
                int newBlue = Math.min(255, (int) ((r * 0.272) + (g * 0.534) + (b * 0.131)));

                int newRgb = (255 << 24) | (newRed << 16) | (newGreen << 8) | newBlue;
                result.setRGB(x, y, newRgb);
            }
        }

        return result;
    }

    public static BufferedImage createThumbnail(BufferedImage src, int targetSize) {
        double scale = Math.min(
                (double) targetSize / src.getWidth(),
                (double) targetSize / src.getHeight()
        );

        int w = Math.max(1, (int) (src.getWidth() * scale));
        int h = Math.max(1, (int) (src.getHeight() * scale));

        return resize(src, w, h);
    }

    private static BufferedImage createCompatibleImage(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    private static BufferedImage copy(BufferedImage src) {
        BufferedImage copy = createCompatibleImage(src.getWidth(), src.getHeight());
        Graphics2D g2 = copy.createGraphics();
        g2.drawImage(src, 0, 0, null);
        g2.dispose();
        return copy;
    }
}