package com.photostudio.service;

import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;

public class HistoryManager {
    private final Deque<BufferedImage> undoStack = new ArrayDeque<>();
    private final Deque<BufferedImage> redoStack = new ArrayDeque<>();

    private static final int MAX_HISTORY = 30;

    public void saveState(BufferedImage image) {
        undoStack.push(copy(image));

        if (undoStack.size() > MAX_HISTORY) {
            undoStack.removeLast();
        }

        redoStack.clear();
    }

    public BufferedImage undo(BufferedImage currentImage) {
        if (undoStack.isEmpty()) {
            return currentImage;
        }

        redoStack.push(copy(currentImage));
        return undoStack.pop();
    }

    public BufferedImage redo(BufferedImage currentImage) {
        if (redoStack.isEmpty()) {
            return currentImage;
        }

        undoStack.push(copy(currentImage));
        return redoStack.pop();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }

    private BufferedImage copy(BufferedImage image) {
        BufferedImage copy = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        GraphicsProvider.draw(copy, image);
        return copy;
    }

    private static class GraphicsProvider {
        static void draw(BufferedImage target, BufferedImage source) {
            java.awt.Graphics2D g2 = target.createGraphics();
            g2.drawImage(source, 0, 0, null);
            g2.dispose();
        }
    }
}