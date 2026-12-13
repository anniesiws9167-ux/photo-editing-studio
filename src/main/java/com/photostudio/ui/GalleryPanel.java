package com.photostudio.ui;

import com.photostudio.model.ImageItem;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public class GalleryPanel extends JPanel {

    private final DefaultListModel<ImageItem> galleryModel;
    private final JList<ImageItem> imageList;

    public GalleryPanel(
            DefaultListModel<ImageItem> galleryModel,
            Consumer<ImageItem> imageSelectedAction,
            Runnable importAction
    ) {
        this.galleryModel = galleryModel;

        setLayout(new BorderLayout(0, 0));
        setPreferredSize(new Dimension(255, 0));
        setBackground(new Color(23, 25, 33));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(55, 59, 73)));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(23, 25, 33));
        header.setBorder(BorderFactory.createEmptyBorder(18, 16, 14, 16));

        javax.swing.JLabel title = new javax.swing.JLabel("YOUR PHOTOS");
        title.setForeground(new Color(235, 238, 245));
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));

        javax.swing.JLabel count = new javax.swing.JLabel("GALLERY");
        count.setForeground(new Color(130, 139, 160));
        count.setFont(new Font("Segoe UI", Font.BOLD, 10));

        header.add(title, BorderLayout.NORTH);
        header.add(count, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        imageList = new JList<>(galleryModel);
        imageList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        imageList.setCellRenderer(new GalleryCellRenderer());
        imageList.setBackground(new Color(23, 25, 33));
        imageList.setFixedCellHeight(110);
        imageList.setBorder(BorderFactory.createEmptyBorder(2, 8, 8, 8));

        imageList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && imageList.getSelectedValue() != null) {
                imageSelectedAction.accept(imageList.getSelectedValue());
            }
        });

        JScrollPane scrollPane = new JScrollPane(imageList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(23, 25, 33));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(23, 25, 33));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 16, 14));

        JButton importButton = createPrimaryButton("+  Import Photos");
        importButton.addActionListener(event -> importAction.run());

        javax.swing.JLabel dragHint = new javax.swing.JLabel(
                "You can also drag images here",
                SwingConstants.CENTER
        );
        dragHint.setForeground(new Color(128, 136, 157));
        dragHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dragHint.setBorder(BorderFactory.createEmptyBorder(9, 0, 0, 0));

        bottomPanel.add(importButton, BorderLayout.NORTH);
        bottomPanel.add(dragHint, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    public JList<ImageItem> getImageList() {
        return imageList;
    }

    public void selectLastImage() {
        if (!galleryModel.isEmpty()) {
            imageList.setSelectedIndex(galleryModel.getSize() - 1);
        }
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(73, 104, 240));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static class GalleryCellRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            ImageItem item = (ImageItem) value;

            JPanel card = new JPanel(new BorderLayout(10, 0));
            card.setOpaque(true);
            card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            if (isSelected) {
                card.setBackground(new Color(51, 73, 151));
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(116, 146, 255), 1, true),
                        BorderFactory.createEmptyBorder(7, 7, 7, 7)
                ));
            } else {
                card.setBackground(new Color(32, 35, 46));
            }

            BufferedImage thumbnail = createThumbnail(item.getImage(), 82, 82);

            javax.swing.JLabel thumbnailLabel = new javax.swing.JLabel(new ImageIcon(thumbnail));
            thumbnailLabel.setPreferredSize(new Dimension(82, 82));

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new javax.swing.BoxLayout(info, javax.swing.BoxLayout.Y_AXIS));

            javax.swing.JLabel name = new javax.swing.JLabel(shorten(item.getName(), 18));
            name.setForeground(Color.WHITE);
            name.setFont(new Font("Segoe UI", Font.BOLD, 12));

            javax.swing.JLabel details = new javax.swing.JLabel(
                    item.getImage().getWidth() + " × " + item.getImage().getHeight()
            );
            details.setForeground(new Color(175, 184, 208));
            details.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            details.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

            javax.swing.JLabel selected = new javax.swing.JLabel(isSelected ? "● Editing" : "○ Ready");
            selected.setForeground(isSelected ? new Color(163, 190, 255) : new Color(125, 135, 158));
            selected.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            selected.setBorder(BorderFactory.createEmptyBorder(7, 0, 0, 0));

            info.add(name);
            info.add(details);
            info.add(selected);

            card.add(thumbnailLabel, BorderLayout.WEST);
            card.add(info, BorderLayout.CENTER);

            return card;
        }

        private static String shorten(String text, int maxLength) {
            if (text == null) {
                return "Untitled image";
            }

            if (text.length() <= maxLength) {
                return text;
            }

            return text.substring(0, maxLength - 3) + "...";
        }

        private static BufferedImage createThumbnail(BufferedImage source, int width, int height) {
            BufferedImage thumbnail = new BufferedImage(
                    width,
                    height,
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g2 = thumbnail.createGraphics();
            g2.setColor(new Color(45, 49, 64));
            g2.fillRoundRect(0, 0, width, height, 10, 10);

            double scale = Math.min(
                    (double) width / source.getWidth(),
                    (double) height / source.getHeight()
            );

            int drawWidth = (int) (source.getWidth() * scale);
            int drawHeight = (int) (source.getHeight() * scale);

            int x = (width - drawWidth) / 2;
            int y = (height - drawHeight) / 2;

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.drawImage(source, x, y, drawWidth, drawHeight, null);
            g2.dispose();

            return thumbnail;
        }
    }
}