package com.photostudio.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

public class ImageCanvas extends JPanel {

    private BufferedImage image;
    private double zoom = 1.0;

    public ImageCanvas() {
        setOpaque(true);
        setBackground(new Color(20, 22, 29));
    }

    public void setImage(BufferedImage image) {
        this.image = image;
        repaint();
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setZoom(double zoom) {
        this.zoom = Math.max(0.10, Math.min(3.00, zoom));
        repaint();
    }

    public double getZoom() {
        return zoom;
    }

    public void zoomIn() {
        setZoom(zoom + 0.10);
    }

    public void zoomOut() {
        setZoom(zoom - 0.10);
    }

    public void resetZoom() {
        setZoom(1.0);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g2 = (Graphics2D) graphics.create();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        drawWorkspaceBackground(g2);

        if (image == null) {
            drawEmptyState(g2);
            g2.dispose();
            return;
        }

        int availableWidth = getWidth() - 90;
        int availableHeight = getHeight() - 90;

        double fitScale = Math.min(
                (double) availableWidth / image.getWidth(),
                (double) availableHeight / image.getHeight()
        );

        fitScale = Math.min(fitScale, 1.0);

        double scale = fitScale * zoom;

        int drawWidth = (int) (image.getWidth() * scale);
        int drawHeight = (int) (image.getHeight() * scale);

        int x = (getWidth() - drawWidth) / 2;
        int y = (getHeight() - drawHeight) / 2;

        drawShadow(g2, x, y, drawWidth, drawHeight);

        g2.drawImage(
                image,
                x,
                y,
                drawWidth,
                drawHeight,
                null
        );

        g2.setColor(new Color(255, 255, 255, 35));
        g2.drawRect(x, y, drawWidth - 1, drawHeight - 1);

        g2.dispose();
    }

    private void drawWorkspaceBackground(Graphics2D g2) {
        int squareSize = 20;

        Color first = new Color(31, 34, 44);
        Color second = new Color(38, 42, 53);

        for (int y = 0; y < getHeight(); y += squareSize) {
            for (int x = 0; x < getWidth(); x += squareSize) {
                boolean alternate = ((x / squareSize) + (y / squareSize)) % 2 == 0;

                g2.setColor(alternate ? first : second);
                g2.fillRect(x, y, squareSize, squareSize);
            }
        }

        g2.setColor(new Color(10, 12, 18, 85));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

  private void drawEmptyState(Graphics2D g2) {
    String icon = "🖼";
    String title = "No image selected";
    String message = "Import photos or drag and drop images into the gallery";

    g2.setFont(getFont().deriveFont(46f));
    g2.setColor(Color.BLACK);

    int iconWidth = g2.getFontMetrics().stringWidth(icon);
    g2.drawString(icon, (getWidth() - iconWidth) / 2, getHeight() / 2 - 45);

    g2.setFont(getFont().deriveFont(java.awt.Font.BOLD, 19f));
    g2.setColor(Color.BLACK);

    int titleWidth = g2.getFontMetrics().stringWidth(title);
    g2.drawString(title, (getWidth() - titleWidth) / 2, getHeight() / 2);

    g2.setFont(getFont().deriveFont(java.awt.Font.PLAIN, 13f));
    g2.setColor(Color.BLACK);

    int messageWidth = g2.getFontMetrics().stringWidth(message);
    g2.drawString(message, (getWidth() - messageWidth) / 2, getHeight() / 2 + 30);
}

    private void drawShadow(Graphics2D g2, int x, int y, int width, int height) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
        g2.setColor(Color.BLACK);

        for (int i = 15; i >= 1; i--) {
            g2.fillRoundRect(
                    x - i,
                    y - i + 7,
                    width + (i * 2),
                    height + (i * 2),
                    14,
                    14
            );
        }

        g2.setComposite(AlphaComposite.SrcOver);
    }
}