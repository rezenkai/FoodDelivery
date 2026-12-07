package com.fooddelivery.presentation;

import javax.swing.*;
import java.awt.*;

public class ComponentsPanel extends JPanel {

    private final JComboBox<String> statusBox;
    private final JCheckBox urgentCheck;
    private final JRadioButton cashRadio;
    private final JRadioButton cardRadio;
    private final JSpinner quantitySpinner;
    private final JTextArea commentArea;
    private final JProgressBar progressBar;

    public ComponentsPanel() {
        setLayout(new BorderLayout(15, 15));
        AppStyle.stylePanel(this);
        setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel title = new JLabel("Компоненты Java Swing");
        AppStyle.styleTitle(title);
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        AppStyle.styleTabs(tabs);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 15));
        AppStyle.stylePanel(form);
        form.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        statusBox = new JComboBox<>(
                new String[]{"Новый", "В пути", "Доставлен"}
        );
        AppStyle.styleCombo(statusBox);

        urgentCheck = new JCheckBox("Срочная доставка");
        AppStyle.styleCheck(urgentCheck);

        cashRadio = new JRadioButton("Наличные");
        cardRadio = new JRadioButton("Карта");
        AppStyle.styleRadio(cashRadio);
        AppStyle.styleRadio(cardRadio);

        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(cashRadio);
        paymentGroup.add(cardRadio);
        cardRadio.setSelected(true);

        JPanel paymentPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );
        AppStyle.stylePanel(paymentPanel);
        paymentPanel.add(cashRadio);
        paymentPanel.add(cardRadio);

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1)
        );
        AppStyle.styleSpinner(quantitySpinner);

        commentArea = new JTextArea(4, 20);
        AppStyle.styleTextArea(commentArea);

        JScrollPane commentScroll =
                new JScrollPane(commentArea);
        AppStyle.styleScroll(commentScroll);

        addField(form, "Статус:", statusBox);
        addField(form, "Срочность:", urgentCheck);
        addField(form, "Оплата:", paymentPanel);
        addField(form, "Количество:", quantitySpinner);
        addField(form, "Комментарий:", commentScroll);

        JButton submit = new JButton("Submit");
        AppStyle.styleButton(submit);
        submit.addActionListener(e -> submitData());

        JPanel formPage = new JPanel(new BorderLayout(10, 10));
        AppStyle.stylePanel(formPage);
        formPage.add(form, BorderLayout.NORTH);

        JPanel submitPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        AppStyle.stylePanel(submitPanel);
        submitPanel.add(submit);
        formPage.add(submitPanel, BorderLayout.SOUTH);

        tabs.addTab("Форма доставки", formPage);

        JPanel progressPage = new JPanel(
                new BorderLayout(15, 15)
        );
        AppStyle.stylePanel(progressPage);
        progressPage.setBorder(
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        );

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        AppStyle.styleProgress(progressBar);

        JButton advance = new JButton("Увеличить прогресс");
        AppStyle.styleButton(advance);
        advance.addActionListener(e -> {
            int value = progressBar.getValue() + 20;
            progressBar.setValue(Math.min(value, 100));
        });

        JButton reset = new JButton("Сбросить");
        AppStyle.styleButton(reset);
        reset.addActionListener(e -> progressBar.setValue(0));

        JPanel progressButtons = new JPanel(new FlowLayout());
        AppStyle.stylePanel(progressButtons);
        progressButtons.add(advance);
        progressButtons.add(reset);

        progressPage.add(progressBar, BorderLayout.NORTH);
        progressPage.add(progressButtons, BorderLayout.CENTER);

        tabs.addTab("Прогресс", progressPage);

        add(tabs, BorderLayout.CENTER);
    }

    private void addField(
            JPanel panel, String text, JComponent component) {
        JLabel label = new JLabel(text);
        AppStyle.styleLabel(label);
        panel.add(label);
        panel.add(component);
    }

    private void submitData() {
        String status = (String) statusBox.getSelectedItem();

        String urgent = urgentCheck.isSelected()
                ? "Да" : "Нет";

        String payment = cashRadio.isSelected()
                ? "Наличные" : "Карта";

        int quantity = (int) quantitySpinner.getValue();

        String comment = commentArea.getText().trim();
        if (comment.isEmpty()) {
            comment = "Нет комментария";
        }

        String result =
                "Статус: " + status +
                        "\nСрочная доставка: " + urgent +
                        "\nОплата: " + payment +
                        "\nКоличество: " + quantity +
                        "\nКомментарий: " + comment;

        JOptionPane.showMessageDialog(
                this, result,
                "Данные формы",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
