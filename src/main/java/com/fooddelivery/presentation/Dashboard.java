package com.fooddelivery.presentation;

import com.fooddelivery.application.DeliveryService;
import com.fooddelivery.domain.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class Dashboard extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final JLabel total = new JLabel("0"), delivered = new JLabel("0"), restaurants = new JLabel("0");
    private final JLabel status = new JLabel("Загрузка...");
    private final DeliveryController controller;

    public Dashboard(DeliveryService service) {
        setTitle("Food Delivery Management | Clean Architecture");
        setSize(1160, 700);
        setMinimumSize(new Dimension(940, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);
        JPanel sidebar = new JPanel();
        sidebar.setBackground(AppStyle.DARK);
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 14, 14, 14));
        JLabel logo = new JLabel("FOOD DELIVERY");
        logo.setFont(new Font("Arial", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(32));
        JButton dashboardButton = sideButton("Dashboard", sidebar);
        sidebar.add(Box.createVerticalStrut(8));
        JButton componentsButton = sideButton("Components", sidebar);
        sidebar.add(Box.createVerticalGlue());
        JButton exit = sideButton("Exit", sidebar);
        exit.addActionListener(e -> dispose());
        root.add(sidebar, BorderLayout.WEST);

        JPanel dashboard = new JPanel(new BorderLayout(14, 14));
        AppStyle.stylePanel(dashboard);
        dashboard.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JLabel title = new JLabel("Управление доставками");
        AppStyle.styleTitle(title);
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(statCard("Всего доставок", total));
        stats.add(statCard("Доставлено", delivered));
        stats.add(statCard("Ресторанов в списке", restaurants));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filters.setOpaque(false);
        JTextField search = new JTextField(20);
        AppStyle.styleField(search);
        JComboBox<SortStrategy> sort = new JComboBox<>(new SortStrategy[]{new ByIdStrategy(), new AttentionStrategy()});
        sort.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                     boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof SortStrategy s) setText(s.name());
                return this;
            }
        });
        AppStyle.styleCombo(sort);
        filters.add(new JLabel("Поиск:")); filters.add(search);
        JButton resetSearch = actionButton("Сбросить поиск", filters);
        filters.add(new JLabel("Сортировка:")); filters.add(sort);
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(stats, BorderLayout.CENTER);
        top.add(header, BorderLayout.NORTH);
        top.add(filters, BorderLayout.SOUTH);
        dashboard.add(top, BorderLayout.NORTH);

        String[] columns = {"ID", "ID блюда", "Блюдо", "ID клиента", "Клиент", "Ресторан", "Количество", "Статус"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int column) {
                return switch(column) { case 0, 1, 3, 6 -> Integer.class; default -> String.class; };
            }
        };
        JTable table = new JTable(model);
        AppStyle.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScroll(scroll);
        dashboard.add(scroll, BorderLayout.CENTER);

        controller = new DeliveryController(service, this, table, model, total, delivered,
                                            restaurants, status, search, sort);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        status.setFont(new Font("Arial", Font.PLAIN, 12));
        bottom.add(status, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        actions.setOpaque(false);
        JButton add = actionButton("Add", actions), edit = actionButton("Edit", actions);
        JButton delete = actionButton("Delete", actions), refresh = actionButton("Refresh", actions);
        add.addActionListener(e -> controller.add());
        edit.addActionListener(e -> controller.edit());
        delete.addActionListener(e -> controller.delete());
        refresh.addActionListener(e -> controller.load());
        bottom.add(actions, BorderLayout.SOUTH);
        dashboard.add(bottom, BorderLayout.SOUTH);
        search.addActionListener(e -> controller.load());
        resetSearch.addActionListener(e -> {
            search.setText("");
            controller.load();
        });
        sort.addActionListener(e -> controller.load());

        pages.add(dashboard, "dashboard");
        pages.add(new ComponentsPanel(), "components");
        root.add(pages, BorderLayout.CENTER);
        dashboardButton.addActionListener(e -> { cardLayout.show(pages, "dashboard"); controller.load(); });
        componentsButton.addActionListener(e -> cardLayout.show(pages, "components"));
        controller.load();
    }
    private JButton sideButton(String label, JPanel sidebar) {
        JButton b = new JButton(label); AppStyle.styleSideButton(b); sidebar.add(b); return b;
    }
    private JButton actionButton(String label, JPanel panel) {
        JButton b = new JButton(label); AppStyle.styleButton(b); panel.add(b); return b;
    }
    private JPanel statCard(String name, JLabel value) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 5));
        AppStyle.styleCard(card);
        JLabel label = new JLabel(name); AppStyle.styleLabel(label);
        value.setFont(new Font("Arial", Font.BOLD, 25)); value.setForeground(AppStyle.BLUE);
        card.add(label); card.add(value); return card;
    }
}
