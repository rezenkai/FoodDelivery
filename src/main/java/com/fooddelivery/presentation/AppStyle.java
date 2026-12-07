package com.fooddelivery.presentation;

import javax.swing.*;
import java.awt.*;

public class AppStyle {

    public static final Color BLUE = new Color(45, 105, 210);
    public static final Color DARK = new Color(48, 48, 55);
    public static final Color BG = new Color(246, 247, 250);
    public static final Color TEXT = new Color(40, 44, 52);
    public static final Color WHITE = Color.WHITE;

    public static final Font FONT =
            new Font("Arial", Font.PLAIN, 14);

    public static final Font TITLE =
            new Font("Arial", Font.BOLD, 25);

    public static void stylePanel(JPanel panel) {
        panel.setBackground(BG);
    }

    public static void styleTitle(JLabel label) {
        label.setFont(TITLE);
        label.setForeground(TEXT);
    }

    public static void styleLabel(JLabel label) {
        label.setFont(FONT);
        label.setForeground(TEXT);
    }

    public static void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(BLUE);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(115, 38));
    }

    public static void styleSideButton(JButton button) {
        styleButton(button);
        button.setBackground(new Color(67, 67, 76));
        button.setMaximumSize(new Dimension(180, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public static void styleCard(JPanel card) {
        card.setBackground(WHITE);
        card.setBorder(
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        );
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT);
        table.setRowHeight(34);
        table.setSelectionBackground(
                new Color(211, 227, 255)
        );
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(230, 232, 238));
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );
        table.getTableHeader().setBackground(
                new Color(235, 238, 244)
        );
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static void styleField(JTextField field) {
        field.setFont(FONT);
        field.setBackground(WHITE);
        field.setForeground(TEXT);
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(FONT);
        combo.setBackground(WHITE);
    }

    public static void styleCheck(JCheckBox check) {
        check.setFont(FONT);
        check.setBackground(BG);
        check.setForeground(TEXT);
    }

    public static void styleRadio(JRadioButton radio) {
        radio.setFont(FONT);
        radio.setBackground(BG);
        radio.setForeground(TEXT);
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(FONT);
        spinner.setPreferredSize(new Dimension(150, 30));
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
    }

    public static void styleProgress(JProgressBar progress) {
        progress.setForeground(BLUE);
        progress.setStringPainted(true);
    }

    public static void styleTabs(JTabbedPane tabs) {
        tabs.setFont(FONT);
        tabs.setBackground(BG);
        tabs.setForeground(TEXT);
    }

    public static void styleScroll(JScrollPane scroll) {
        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 235)
                )
        );
    }
}
