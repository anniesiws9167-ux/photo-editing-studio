package com.photostudio.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

public class EditorControlsPanel extends JPanel {

    private final JSlider brightnessSlider;
    private final JSlider contrastSlider;

    public EditorControlsPanel(
            Runnable rotateLeftAction,
            Runnable rotateRightAction,
            Runnable flipHorizontalAction,
            Runnable flipVerticalAction,
            Runnable grayscaleAction,
            Runnable sepiaAction,
            Runnable cropAction,
            Runnable resizeAction,
            Runnable resetAction,
            Consumer<Integer> brightnessAction,
            Consumer<Integer> contrastAction
    ) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(295, 0));
        setBackground(new Color(23, 25, 33));
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(55, 59, 73)));

        JLabel title = new JLabel("  EDIT IMAGE");
        title.setForeground(new Color(235, 238, 245));
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setBorder(BorderFactory.createEmptyBorder(20, 15, 16, 0));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));
        content.setBackground(new Color(23, 25, 33));
        content.setBorder(BorderFactory.createEmptyBorder(0, 14, 18, 14));

        content.add(createSectionTitle("TRANSFORM"));
        content.add(createButtonGrid(
                createToolButton("↶  Rotate Left", rotateLeftAction),
                createToolButton("↷  Rotate Right", rotateRightAction),
                createToolButton("↔  Flip Horizontal", flipHorizontalAction),
                createToolButton("↕  Flip Vertical", flipVerticalAction)
        ));

        content.add(createVerticalGap(18));

        content.add(createSectionTitle("SIZE & CROP"));
        content.add(createButtonGrid(
                createToolButton("✂  Crop Image", cropAction),
                createToolButton("⤢  Resize", resizeAction)
        ));

        content.add(createVerticalGap(18));

        content.add(createSectionTitle("ADJUSTMENTS"));

        brightnessSlider = createSlider(-100, 100, 0);
        contrastSlider = createSlider(-100, 100, 0);

        content.add(createSliderRow("Brightness", brightnessSlider));
        content.add(createVerticalGap(10));
        content.add(createSliderRow("Contrast", contrastSlider));

        brightnessSlider.addChangeListener(event -> {
            if (!brightnessSlider.getValueIsAdjusting()) {
                brightnessAction.accept(brightnessSlider.getValue());
            }
        });

        contrastSlider.addChangeListener(event -> {
            if (!contrastSlider.getValueIsAdjusting()) {
                contrastAction.accept(contrastSlider.getValue());
            }
        });

        content.add(createVerticalGap(18));

        content.add(createSectionTitle("FILTERS"));
        content.add(createButtonGrid(
                createToolButton("◐  Grayscale", grayscaleAction),
                createToolButton("☀  Sepia", sepiaAction)
        ));

        content.add(createVerticalGap(18));

        JButton resetButton = createDangerButton("↺  Reset Current Image");
        resetButton.addActionListener(event -> {
            brightnessSlider.setValue(0);
            contrastSlider.setValue(0);
            resetAction.run();
        });

        content.add(resetButton);

        content.add(createVerticalGap(22));

        JPanel tipCard = new JPanel(new BorderLayout());
        tipCard.setBackground(new Color(37, 42, 58));
        tipCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(61, 68, 90), 1, true),
                BorderFactory.createEmptyBorder(11, 12, 11, 12)
        ));

        JLabel tipTitle = new JLabel("TIP");
        tipTitle.setForeground(new Color(141, 169, 255));
        tipTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JLabel tipText = new JLabel(
                "<html><div style='width:210px;'>Use Undo after any edit. "
                        + "Save your completed image from the top toolbar.</div></html>"
        );
        tipText.setForeground(new Color(189, 195, 213));
        tipText.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        tipCard.add(tipTitle, BorderLayout.NORTH);
        tipCard.add(tipText, BorderLayout.CENTER);

        content.add(tipCard);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(23, 25, 33));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void resetAdjustmentSliders() {
        brightnessSlider.setValue(0);
        contrastSlider.setValue(0);
    }

    private JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(128, 139, 166));
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setBorder(BorderFactory.createEmptyBorder(0, 3, 9, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel createButtonGrid(JButton... buttons) {
        int rows = (int) Math.ceil(buttons.length / 2.0);

        JPanel panel = new JPanel(new GridLayout(rows, 2, 8, 8));
        panel.setBackground(new Color(23, 25, 33));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, rows * 43));

        for (JButton button : buttons) {
            panel.add(button);
        }

        if (buttons.length % 2 != 0) {
            JPanel empty = new JPanel();
            empty.setBackground(new Color(23, 25, 33));
            panel.add(empty);
        }

        return panel;
    }

    private JPanel createSliderRow(String title, JSlider slider) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(new Color(23, 25, 33));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel label = new JLabel(title);
        label.setForeground(new Color(223, 227, 237));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel value = new JLabel("0", SwingConstants.RIGHT);
        value.setForeground(new Color(138, 163, 255));
        value.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(label, BorderLayout.WEST);
        top.add(value, BorderLayout.EAST);

        slider.addChangeListener(event -> value.setText(String.valueOf(slider.getValue())));

        panel.add(top, BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);

        return panel;
    }

    private JSlider createSlider(int min, int max, int value) {
        JSlider slider = new JSlider(min, max, value);
        slider.setOpaque(false);
        slider.setBackground(new Color(23, 25, 33));
        slider.setForeground(new Color(96, 127, 255));
        slider.setPaintTicks(false);
        slider.setPaintLabels(false);
        slider.setAlignmentX(Component.LEFT_ALIGNMENT);
        return slider;
    }

    private JButton createToolButton(String text, Runnable action) {
    JButton button = new JButton(text);

    button.setForeground(Color.BLACK);
    button.setBackground(new Color(220, 224, 235));
    button.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    button.setFocusPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setHorizontalAlignment(SwingConstants.LEFT);

    button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(61, 66, 84), 1, true),
            BorderFactory.createEmptyBorder(9, 9, 9, 9)
    ));

    button.addActionListener(event -> action.run());

    return button;
}

    private JButton createDangerButton(String text) {
    JButton button = new JButton(text);

    button.setAlignmentX(Component.LEFT_ALIGNMENT);
    button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

    button.setForeground(Color.BLACK);
    button.setBackground(new Color(255, 190, 200));
    button.setFont(new Font("Segoe UI", Font.BOLD, 11));
    button.setFocusPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(121, 62, 76), 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
    ));

    return button;
}

    private Component createVerticalGap(int size) {
        return javax.swing.Box.createVerticalStrut(size);
    }
}