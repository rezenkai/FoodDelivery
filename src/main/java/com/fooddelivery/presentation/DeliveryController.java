package com.fooddelivery.presentation;

import com.fooddelivery.application.*;
import com.fooddelivery.domain.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class DeliveryController {
    private final DeliveryService service;
    private final JFrame parent;
    private final JTable table;
    private final DefaultTableModel model;
    private final JLabel totalLabel, deliveredLabel, restaurantLabel, statusLabel;
    private final JTextField searchField;
    private final JComboBox<SortStrategy> sortBox;
    private final AtomicLong requestNumber = new AtomicLong();

    public DeliveryController(DeliveryService service, JFrame parent, JTable table,
         DefaultTableModel model, JLabel totalLabel, JLabel deliveredLabel,
         JLabel restaurantLabel, JLabel statusLabel, JTextField searchField,
         JComboBox<SortStrategy> sortBox) {
        this.service = service;
        this.parent = parent;
        this.table = table;
        this.model = model;
        this.totalLabel = totalLabel;
        this.deliveredLabel = deliveredLabel;
        this.restaurantLabel = restaurantLabel;
        this.statusLabel = statusLabel;
        this.searchField = searchField;
        this.sortBox = sortBox;
    }

    public void load() {
        final long request = requestNumber.incrementAndGet();
        final String term = searchField.getText();
        final SortStrategy strategy =
                (SortStrategy) sortBox.getSelectedItem();

        statusLabel.setText("Загрузка из PostgreSQL...");

        Runnable task = new LoadDeliveriesTask(() -> {
            try {
                List<Delivery> deliveries = service.load(
                        term,
                        strategy == null ? new ByIdStrategy() : strategy
                );

                DeliverySummary summary = service.summarize(deliveries);

                SwingUtilities.invokeLater(() -> {
                    if (request != requestNumber.get()) {
                        return;
                    }

                    model.setRowCount(0);

                    for (Delivery d : deliveries) {
                        model.addRow(new Object[]{
                                d.id(),
                                d.dishId(),
                                d.dish(),
                                d.customerId(),
                                d.customer(),
                                d.restaurant(),
                                d.quantity(),
                                d.status()
                        });
                    }

                    totalLabel.setText(
                            String.valueOf(summary.total())
                    );

                    deliveredLabel.setText(
                            String.valueOf(summary.delivered())
                    );

                    restaurantLabel.setText(
                            String.valueOf(summary.restaurants().size())
                    );

                    statusLabel.setText(
                            "Всего блюд: " + deliveries.stream().mapToInt(Delivery::quantity).sum()
                                    + " | Записей по статусам: " + summary.byStatus()
                    );
                });

            } catch (SQLException | RuntimeException e) {
                SwingUtilities.invokeLater(() -> {
                    if (request == requestNumber.get()) {
                        statusLabel.setText("Не удалось загрузить данные");
                        showError(e);
                    }
                });
            }
        });

        Thread thread = new Thread(task, "delivery-db-loader");
        thread.setDaemon(true);
        thread.start();
    }


    public void add() { showForm(-1); }
    public void edit() { int id = selectedId(); if (id != -1) showForm(id); }
    public void delete() {
        int id = selectedId();
        if (id == -1) return;
        if (JOptionPane.showConfirmDialog(parent, "Удалить доставку №" + id + "?",
                "Подтверждение", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runWrite(() -> service.delete(id), "Доставка удалена", "Доставка не найдена");
    }
    private int selectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(parent, "Выберите доставку в таблице");
            return -1;
        }
        return (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void showForm(int id) {
        boolean editing = id != -1;
        JTextField dish = new JTextField(), customer = new JTextField(), quantity = new JTextField();
        AppStyle.styleField(dish); AppStyle.styleField(customer); AppStyle.styleField(quantity);
        JComboBox<String> status = new JComboBox<>(new String[]{"Новый", "В пути", "Доставлен"});
        AppStyle.styleCombo(status);
        if (editing) {
            int row = table.convertRowIndexToModel(table.getSelectedRow());
            dish.setText(model.getValueAt(row, 1).toString());
            customer.setText(model.getValueAt(row, 3).toString());
            quantity.setText(model.getValueAt(row, 6).toString());
            status.setSelectedItem(model.getValueAt(row, 7));
        }
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 12));
        form.add(new JLabel("ID блюда:")); form.add(dish);
        form.add(new JLabel("ID клиента:")); form.add(customer);
        form.add(new JLabel("Количество:")); form.add(quantity);
        form.add(new JLabel("Статус:")); form.add(status);

        while (true) {
            int response = JOptionPane.showConfirmDialog(parent, form,
                editing ? "Редактирование доставки" : "Новая доставка",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (response != JOptionPane.OK_OPTION) return;
            try {
                if (dish.getText().isBlank() || customer.getText().isBlank() || quantity.getText().isBlank())
                    throw new IllegalArgumentException("Заполните все поля");
                int dishId = Integer.parseInt(dish.getText().strip());
                int customerId = Integer.parseInt(customer.getText().strip());
                int qty = Integer.parseInt(quantity.getText().strip());
                String state = (String) status.getSelectedItem();
                if (dishId <= 0 || customerId <= 0 || qty <= 0)
                    throw new IllegalArgumentException("Числа должны быть больше нуля");
                if (editing) {
                    runWrite(() -> service.edit(id, dishId, customerId, qty, state),
                             "Доставка изменена", "Доставка не найдена");
                } else {
                    runWrite(() -> { service.add(dishId, customerId, qty, state); return true; },
                             "Доставка добавлена", "Доставка не добавлена");
                }
                return;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent, "Введите корректные целые числа");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage());
            }
        }
    }

    @FunctionalInterface
    private interface DatabaseWrite { boolean execute() throws SQLException; }
    private void runWrite(DatabaseWrite action, String success, String absent) {
        statusLabel.setText("Сохранение в PostgreSQL...");

        Runnable task = new LoadDeliveriesTask(() -> {
            try {
                boolean result = action.execute();

                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(
                            parent, result ? success : absent
                    );
                    load();
                });

            } catch (SQLException | RuntimeException e) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Ошибка операции");
                    showError(e);
                });
            }
        });

        Thread thread = new Thread(task, "delivery-db-write");
        thread.setDaemon(true);
        thread.start();
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(parent, "Ошибка: " + e.getMessage(),
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
