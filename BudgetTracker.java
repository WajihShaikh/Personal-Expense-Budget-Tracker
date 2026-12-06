import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class BudgetTracker extends JFrame implements ActionListener {

    // theme colors
    Color sidebarColor = new Color(30, 27, 75);
    Color sidebarHover = new Color(49, 46, 107);
    Color accent = new Color(99, 102, 241);
    Color accentDark = new Color(79, 70, 229);
    Color bg = new Color(244, 246, 251);
    Color textDark = new Color(30, 41, 59);
    Color textLight = new Color(100, 116, 139);
    Color lineColor = new Color(226, 232, 240);
    Color chipColor = new Color(241, 245, 249);
    Color green = new Color(22, 163, 74);
    Color red = new Color(220, 38, 38);
    Color orange = new Color(234, 140, 0);

    String[] categories = {"Food", "Transport", "Shopping", "Bills", "Education", "Health", "Entertainment", "Other"};

    // one color for each category (same order as above)
    Color[] catColors = {
        new Color(249, 115, 22),
        new Color(59, 130, 246),
        new Color(236, 72, 153),
        new Color(234, 179, 8),
        new Color(20, 184, 166),
        new Color(239, 68, 68),
        new Color(139, 92, 246),
        new Color(100, 116, 139)
    };

    ArrayList<Expense> expenses = new ArrayList<Expense>();
    ArrayList<Integer> shownRows = new ArrayList<Integer>(); // which expense each table row is
    double budget = 0;
    String fileName = "expenses.txt";

    CardLayout cards = new CardLayout();
    JPanel pages;

    // sidebar
    RoundButton dashNav, addNav, listNav, budgetNav;

    // dashboard
    JLabel budgetValue, spentValue, leftValue, dailyValue;
    JLabel budgetNote, spentNote, leftNote, dailyNote;
    JLabel percentLabel, usageText;
    BarPanel usageBar;
    JPanel categoryList, recentList;
    RoundButton quickAddBtn;

    // add expense page
    JTextField titleField, amountField, dateField;
    RoundButton[] chips = new RoundButton[categories.length];
    String selectedCategory = "Food";
    RoundButton saveBtn, resetBtn;
    JLabel addMsg;

    // expenses page
    JTextField searchField;
    JComboBox<String> filterBox;
    JTable table;
    DefaultTableModel model;
    RoundButton deleteBtn;
    JLabel tableInfo;

    // budget page
    JTextField budgetField;
    RoundButton budgetBtn;
    JLabel budgetMsg, infoBudget, infoSpent, infoLeft, infoDays, infoDaily, tipLabel;

    public BudgetTracker() {
        setTitle("MyBudget - Personal Expense & Budget Tracker");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1050, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        pages = new JPanel(cards);
        pages.add(dashboardPage(), "dash");
        pages.add(addPage(), "add");
        pages.add(listPage(), "list");
        pages.add(budgetPage(), "budget");

        JPanel main = new JPanel(new BorderLayout());
        main.add(sidebar(), BorderLayout.WEST);
        main.add(pages, BorderLayout.CENTER);
        setContentPane(main);

        loadFromFile();
        refreshAll();
        openPage("dash", dashNav);

        setVisible(true);
    }

    Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    JLabel label(String text, int style, int size, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(c);
        return l;
    }

    RoundedPanel card() {
        RoundedPanel p = new RoundedPanel(20, Color.WHITE, lineColor);
        p.setBorder(new EmptyBorder(20, 22, 20, 22));
        return p;
    }

    JPanel pageHeader(String title, String subtitle) {
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(label(title, Font.BOLD, 26, textDark));
        text.add(label(subtitle, Font.PLAIN, 14, textLight));
        head.add(text, BorderLayout.CENTER);
        return head;
    }

    JPanel emptyPage() {
        JPanel page = new JPanel(new BorderLayout(0, 22));
        page.setBackground(bg);
        page.setBorder(new EmptyBorder(28, 32, 28, 32));
        return page;
    }

    JTextField makeField() {
        JTextField f = new JTextField();
        f.setFont(font(Font.PLAIN, 15));
        f.setForeground(textDark);
        f.setBorder(new CompoundBorder(new LineBorder(lineColor, 1, true), new EmptyBorder(6, 12, 6, 12)));
        return f;
    }

    String monthName() {
        String m = LocalDate.now().getMonth().toString();
        return m.charAt(0) + m.substring(1).toLowerCase() + " " + LocalDate.now().getYear();
    }

    // ---------------- sidebar ----------------

    JPanel sidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(sidebarColor);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(new EmptyBorder(30, 18, 25, 18));

        JLabel logo = label("MyBudget", Font.BOLD, 26, Color.WHITE);
        JLabel tag = label("Expense & Budget Tracker", Font.PLAIN, 13, new Color(165, 180, 252));
        logo.setAlignmentX(LEFT_ALIGNMENT);
        tag.setAlignmentX(LEFT_ALIGNMENT);
        side.add(logo);
        side.add(tag);
        side.add(Box.createVerticalStrut(40));

        JLabel menu = label("MENU", Font.BOLD, 11, new Color(129, 140, 248));
        menu.setAlignmentX(LEFT_ALIGNMENT);
        side.add(menu);
        side.add(Box.createVerticalStrut(10));

        dashNav = navButton("Dashboard");
        addNav = navButton("Add Expense");
        listNav = navButton("All Expenses");
        budgetNav = navButton("Budget");

        side.add(dashNav);
        side.add(Box.createVerticalStrut(6));
        side.add(addNav);
        side.add(Box.createVerticalStrut(6));
        side.add(listNav);
        side.add(Box.createVerticalStrut(6));
        side.add(budgetNav);

        side.add(Box.createVerticalGlue());

        JLabel saved = label("Your data is saved automatically", Font.PLAIN, 12, new Color(129, 140, 248));
        saved.setAlignmentX(LEFT_ALIGNMENT);
        side.add(saved);
        return side;
    }

    RoundButton navButton(String text) {
        RoundButton b = new RoundButton(text, sidebarColor, sidebarHover);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(font(Font.PLAIN, 15));
        b.setForeground(new Color(199, 210, 254));
        b.setBorder(new EmptyBorder(0, 16, 0, 0));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setPreferredSize(new Dimension(190, 44));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.addActionListener(this);
        return b;
    }

    void openPage(String name, RoundButton nav) {
        RoundButton[] all = {dashNav, addNav, listNav, budgetNav};
        for (int i = 0; i < all.length; i++) {
            all[i].setColors(sidebarColor, sidebarHover);
            all[i].setForeground(new Color(199, 210, 254));
            all[i].setFont(font(Font.PLAIN, 15));
        }
        nav.setColors(accent, accent);
        nav.setForeground(Color.WHITE);
        nav.setFont(font(Font.BOLD, 15));
        cards.show(pages, name);
    }

    // ---------------- dashboard ----------------

    JPanel dashboardPage() {
        JPanel page = emptyPage();

        JPanel head = pageHeader("Dashboard", "Your spending overview for " + monthName());
        quickAddBtn = new RoundButton("+  Add Expense", accent, accentDark);
        quickAddBtn.setPreferredSize(new Dimension(160, 42));
        quickAddBtn.addActionListener(this);
        JPanel btnHolder = new JPanel(new GridBagLayout());
        btnHolder.setOpaque(false);
        btnHolder.add(quickAddBtn);
        head.add(btnHolder, BorderLayout.EAST);
        page.add(head, BorderLayout.NORTH);

        budgetValue = new JLabel();
        spentValue = new JLabel();
        leftValue = new JLabel();
        dailyValue = new JLabel();
        budgetNote = new JLabel();
        spentNote = new JLabel();
        leftNote = new JLabel();
        dailyNote = new JLabel();

        JPanel stats = new JPanel(new GridLayout(1, 4, 18, 0));
        stats.setOpaque(false);
        stats.add(statCard("Monthly Budget", budgetValue, budgetNote, accent));
        stats.add(statCard("Total Spent", spentValue, spentNote, new Color(249, 115, 22)));
        stats.add(statCard("Remaining", leftValue, leftNote, green));
        stats.add(statCard("Daily Limit", dailyValue, dailyNote, new Color(236, 72, 153)));

        // budget usage card
        RoundedPanel usage = card();
        usage.setLayout(new BorderLayout(0, 12));
        JPanel usageTop = new JPanel(new BorderLayout());
        usageTop.setOpaque(false);
        usageTop.add(label("Budget Usage", Font.BOLD, 16, textDark), BorderLayout.WEST);
        percentLabel = label("0%", Font.BOLD, 16, accent);
        usageTop.add(percentLabel, BorderLayout.EAST);
        usageBar = new BarPanel(accent, 14);
        usageText = label(" ", Font.PLAIN, 13, textLight);
        usage.add(usageTop, BorderLayout.NORTH);
        usage.add(usageBar, BorderLayout.CENTER);
        usage.add(usageText, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(stats, BorderLayout.NORTH);
        top.add(usage, BorderLayout.CENTER);

        // bottom two cards
        RoundedPanel catCard = card();
        catCard.setLayout(new BorderLayout(0, 14));
        catCard.add(label("Top Categories", Font.BOLD, 16, textDark), BorderLayout.NORTH);
        categoryList = new JPanel();
        categoryList.setLayout(new BoxLayout(categoryList, BoxLayout.Y_AXIS));
        categoryList.setOpaque(false);
        catCard.add(categoryList, BorderLayout.CENTER);

        RoundedPanel recentCard = card();
        recentCard.setLayout(new BorderLayout(0, 10));
        recentCard.add(label("Recent Expenses", Font.BOLD, 16, textDark), BorderLayout.NORTH);
        recentList = new JPanel();
        recentList.setLayout(new BoxLayout(recentList, BoxLayout.Y_AXIS));
        recentList.setOpaque(false);
        recentCard.add(recentList, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 18, 0));
        bottom.setOpaque(false);
        bottom.add(catCard);
        bottom.add(recentCard);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(top, BorderLayout.NORTH);
        content.add(bottom, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);
        return page;
    }

    RoundedPanel statCard(String title, JLabel value, JLabel note, Color c) {
        RoundedPanel p = card();
        p.setLayout(new GridLayout(3, 1, 0, 2));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);
        titleRow.add(label("\u25CF  ", Font.PLAIN, 14, c));
        titleRow.add(label(title, Font.PLAIN, 14, textLight));

        value.setFont(font(Font.BOLD, 24));
        value.setForeground(textDark);
        note.setFont(font(Font.PLAIN, 12));
        note.setForeground(textLight);

        p.add(titleRow);
        p.add(value);
        p.add(note);
        return p;
    }

    void updateDashboard() {
        double spent = getTotal();
        double left = budget - spent;
        int daysLeft = daysLeftInMonth();

        budgetValue.setText("Rs. " + format(budget));
        spentValue.setText("Rs. " + format(spent));
        leftValue.setText("Rs. " + format(left));

        if (budget == 0) {
            budgetNote.setText("Not set yet");
        } else {
            budgetNote.setText("for " + monthName());
        }

        if (expenses.size() == 1) {
            spentNote.setText("1 expense");
        } else {
            spentNote.setText(expenses.size() + " expenses");
        }

        if (budget == 0) {
            leftValue.setText("Rs. 0");
            leftValue.setForeground(textDark);
            leftNote.setText("set a budget first");
            leftNote.setForeground(textLight);
        } else if (left < 0) {
            leftValue.setForeground(red);
            leftNote.setText("You are over budget!");
            leftNote.setForeground(red);
        } else {
            leftValue.setForeground(textDark);
            leftNote.setText("still available");
            leftNote.setForeground(textLight);
        }

        if (left > 0) {
            dailyValue.setText("Rs. " + format(left / daysLeft));
        } else {
            dailyValue.setText("Rs. 0");
        }
        dailyNote.setText("per day for " + daysLeft + " days left");

        // usage bar
        if (budget <= 0) {
            usageBar.setPercent(0);
            percentLabel.setText("--");
            percentLabel.setForeground(textLight);
            usageText.setText("Set a monthly budget from the Budget page to track your usage.");
        } else {
            int percent = (int) (spent / budget * 100);
            usageBar.setPercent(percent);
            percentLabel.setText(percent + "%");

            Color c = green;
            if (percent >= 100) {
                c = red;
            } else if (percent >= 75) {
                c = orange;
            }
            usageBar.setColor(c);
            percentLabel.setForeground(c);
            usageText.setText("You have used Rs. " + format(spent) + " out of Rs. " + format(budget));
        }

        fillCategoryList();
        fillRecentList();
    }

    void fillCategoryList() {
        categoryList.removeAll();

        double[] totals = categoryTotals();
        double spent = getTotal();

        // put the categories in order, biggest first (bubble sort on index array)
        int[] order = new int[categories.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }
        for (int i = 0; i < order.length - 1; i++) {
            for (int j = 0; j < order.length - 1 - i; j++) {
                if (totals[order[j]] < totals[order[j + 1]]) {
                    int temp = order[j];
                    order[j] = order[j + 1];
                    order[j + 1] = temp;
                }
            }
        }

        int count = 0;
        for (int k = 0; k < order.length; k++) {
            int i = order[k];
            // only show the top 4 so the card does not overflow
            if (totals[i] <= 0 || count == 4) {
                continue;
            }
            int percent = (int) Math.round(totals[i] / spent * 100);

            JPanel row = new JPanel(new BorderLayout(0, 6));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            JPanel textRow = new JPanel(new BorderLayout());
            textRow.setOpaque(false);
            textRow.add(label(categories[i], Font.PLAIN, 14, textDark), BorderLayout.WEST);
            textRow.add(label("Rs. " + format(totals[i]) + "  (" + percent + "%)", Font.BOLD, 13, textDark), BorderLayout.EAST);

            BarPanel bar = new BarPanel(catColors[i], 8);
            bar.setPercent(percent);

            row.add(textRow, BorderLayout.NORTH);
            row.add(bar, BorderLayout.CENTER);

            categoryList.add(row);
            categoryList.add(Box.createVerticalStrut(10));
            count++;
        }

        if (count == 0) {
            JLabel empty = label("No spending yet. Add an expense to see this chart.", Font.PLAIN, 14, textLight);
            categoryList.add(empty);
        }

        categoryList.revalidate();
        categoryList.repaint();
    }

    void fillRecentList() {
        recentList.removeAll();

        int shown = 0;
        for (int i = expenses.size() - 1; i >= 0 && shown < 3; i--) {
            Expense ex = expenses.get(i);
            Color c = colorOf(ex.getCategory());

            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            row.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, lineColor), new EmptyBorder(7, 0, 7, 0)));

            // small round icon with first letter of category
            RoundedPanel icon = new RoundedPanel(38, c, null);
            icon.setLayout(new BorderLayout());
            icon.setPreferredSize(new Dimension(38, 38));
            JLabel letter = label(ex.getCategory().substring(0, 1), Font.BOLD, 15, Color.WHITE);
            letter.setHorizontalAlignment(SwingConstants.CENTER);
            icon.add(letter);

            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setOpaque(false);
            info.add(label(ex.getTitle(), Font.BOLD, 14, textDark));
            info.add(label(ex.getCategory() + "  -  " + ex.getDate(), Font.PLAIN, 12, textLight));

            row.add(icon, BorderLayout.WEST);
            row.add(info, BorderLayout.CENTER);
            row.add(label("- Rs. " + format(ex.getAmount()), Font.BOLD, 14, red), BorderLayout.EAST);

            recentList.add(row);
            shown++;
        }

        if (shown == 0) {
            recentList.add(label("Nothing here yet.", Font.PLAIN, 14, textLight));
        }

        recentList.revalidate();
        recentList.repaint();
    }

    // ---------------- add expense page ----------------

    JPanel addPage() {
        JPanel page = emptyPage();
        page.add(pageHeader("Add Expense", "Write down what you spent, it only takes a few seconds"), BorderLayout.NORTH);

        RoundedPanel form = card();
        form.setBorder(new EmptyBorder(28, 32, 28, 32));
        form.setPreferredSize(new Dimension(560, 500));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        titleField = makeField();
        amountField = makeField();
        dateField = makeField();
        dateField.setText(LocalDate.now().toString());

        addToForm(form, "What did you spend on?", titleField);
        addToForm(form, "Amount (Rs.)", amountField);

        JLabel catLabel = label("Category", Font.BOLD, 13, textDark);
        catLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(catLabel);
        form.add(Box.createVerticalStrut(8));

        JPanel chipPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        chipPanel.setOpaque(false);
        chipPanel.setAlignmentX(LEFT_ALIGNMENT);
        chipPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        for (int i = 0; i < categories.length; i++) {
            chips[i] = new RoundButton(categories[i], chipColor, lineColor);
            chips[i].setFont(font(Font.PLAIN, 13));
            chips[i].addActionListener(this);
            chipPanel.add(chips[i]);
        }
        form.add(chipPanel);
        form.add(Box.createVerticalStrut(16));
        selectChip(0);

        addToForm(form, "Date (yyyy-mm-dd)", dateField);

        JPanel btns = new JPanel(new GridLayout(1, 2, 12, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(LEFT_ALIGNMENT);
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        saveBtn = new RoundButton("Save Expense", accent, accentDark);
        resetBtn = new RoundButton("Clear", chipColor, lineColor);
        resetBtn.setForeground(textDark);
        saveBtn.addActionListener(this);
        resetBtn.addActionListener(this);
        btns.add(saveBtn);
        btns.add(resetBtn);
        form.add(btns);

        form.add(Box.createVerticalStrut(14));
        addMsg = label(" ", Font.BOLD, 13, green);
        addMsg.setAlignmentX(LEFT_ALIGNMENT);
        form.add(addMsg);

        // GridBagLayout keeps the card in the middle
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(form);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    void addToForm(JPanel form, String text, JTextField field) {
        JLabel l = label(text, Font.BOLD, 13, textDark);
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        form.add(l);
        form.add(Box.createVerticalStrut(6));
        form.add(field);
        form.add(Box.createVerticalStrut(16));
    }

    void selectChip(int index) {
        for (int i = 0; i < chips.length; i++) {
            chips[i].setColors(chipColor, lineColor);
            chips[i].setForeground(textDark);
        }
        chips[index].setColors(catColors[index], catColors[index]);
        chips[index].setForeground(Color.WHITE);
        selectedCategory = categories[index];
    }

    void addExpense() {
        String title = titleField.getText().trim();
        String amountText = amountField.getText().trim();
        String date = dateField.getText().trim();

        if (title.equals("") || amountText.equals("") || date.equals("")) {
            showAddError("Please fill in all the fields.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException ex) {
            showAddError("Amount must be a number, like 250 or 99.50");
            return;
        }

        if (amount <= 0) {
            showAddError("Amount should be more than 0.");
            return;
        }

        try {
            LocalDate.parse(date);
        } catch (Exception ex) {
            showAddError("Date should look like " + LocalDate.now());
            return;
        }

        // ; is the separator in the save file
        title = title.replace(";", ",");

        expenses.add(new Expense(title, selectedCategory, amount, date));
        saveToFile();
        refreshAll();
        clearForm();

        addMsg.setForeground(green);
        addMsg.setText("Saved \"" + title + "\" - Rs. " + format(amount));

        if (budget > 0 && getTotal() > budget) {
            JOptionPane.showMessageDialog(this, "Heads up! You have spent more than your monthly budget.",
                    "Over Budget", JOptionPane.WARNING_MESSAGE);
        }
    }

    void showAddError(String msg) {
        addMsg.setForeground(red);
        addMsg.setText(msg);
    }

    void clearForm() {
        titleField.setText("");
        amountField.setText("");
        dateField.setText(LocalDate.now().toString());
        selectChip(0);
        addMsg.setText(" ");
        titleField.requestFocus();
    }

    // ---------------- all expenses page ----------------

    JPanel listPage() {
        JPanel page = emptyPage();
        page.add(pageHeader("All Expenses", "Search, filter and manage everything you have added"), BorderLayout.NORTH);

        RoundedPanel box = card();
        box.setLayout(new BorderLayout(0, 16));

        // toolbar on top of the table
        JPanel tools = new JPanel(new BorderLayout(12, 0));
        tools.setOpaque(false);

        searchField = makeField();
        searchField.setPreferredSize(new Dimension(260, 40));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                fillTable();
            }
        });

        String[] filterItems = new String[categories.length + 1];
        filterItems[0] = "All Categories";
        for (int i = 0; i < categories.length; i++) {
            filterItems[i + 1] = categories[i];
        }
        filterBox = new JComboBox<String>(filterItems);
        filterBox.setFont(font(Font.PLAIN, 14));
        filterBox.setBackground(Color.WHITE);
        filterBox.setPreferredSize(new Dimension(170, 40));
        filterBox.addActionListener(this);

        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTools.setOpaque(false);
        leftTools.add(label("Search", Font.BOLD, 13, textDark));
        leftTools.add(searchField);
        leftTools.add(filterBox);

        deleteBtn = new RoundButton("Delete Selected", red, new Color(185, 28, 28));
        deleteBtn.setPreferredSize(new Dimension(150, 40));
        deleteBtn.addActionListener(this);

        tools.add(leftTools, BorderLayout.WEST);
        tools.add(deleteBtn, BorderLayout.EAST);
        box.add(tools, BorderLayout.NORTH);

        // table
        String[] cols = {"#", "Title", "Category", "Date", "Amount (Rs.)"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        table.setFont(font(Font.PLAIN, 14));
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(lineColor);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader th = table.getTableHeader();
        th.setFont(font(Font.BOLD, 13));
        th.setBackground(new Color(248, 250, 252));
        th.setForeground(textLight);
        th.setPreferredSize(new Dimension(0, 40));
        th.setReorderingAllowed(false);

        DefaultTableCellRenderer cellStyle = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setFont(font(Font.PLAIN, 14));

                if (selected) {
                    setBackground(new Color(224, 231, 255));
                } else if (row % 2 == 0) {
                    setBackground(Color.WHITE);
                } else {
                    setBackground(new Color(250, 251, 253));
                }
                setForeground(textDark);

                if (col == 2) {
                    setForeground(colorOf(value.toString()));
                    setFont(font(Font.BOLD, 13));
                }
                if (col == 4) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setFont(font(Font.BOLD, 14));
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return this;
            }
        };
        for (int i = 0; i < cols.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellStyle);
        }
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(lineColor));
        scroll.getViewport().setBackground(Color.WHITE);
        box.add(scroll, BorderLayout.CENTER);

        tableInfo = label(" ", Font.PLAIN, 13, textLight);
        box.add(tableInfo, BorderLayout.SOUTH);

        page.add(box, BorderLayout.CENTER);
        return page;
    }

    void fillTable() {
        model.setRowCount(0);
        shownRows.clear();

        String search = searchField.getText().trim().toLowerCase();
        String filter = (String) filterBox.getSelectedItem();
        double shownTotal = 0;

        for (int i = 0; i < expenses.size(); i++) {
            Expense ex = expenses.get(i);

            if (!filter.equals("All Categories") && !ex.getCategory().equals(filter)) {
                continue;
            }
            if (!search.equals("") && !ex.getTitle().toLowerCase().contains(search)) {
                continue;
            }

            Object[] row = {shownRows.size() + 1, ex.getTitle(), ex.getCategory(), ex.getDate(), format(ex.getAmount())};
            model.addRow(row);
            shownRows.add(i);
            shownTotal += ex.getAmount();
        }

        tableInfo.setText("Showing " + shownRows.size() + " of " + expenses.size()
                + " expenses      Total: Rs. " + format(shownTotal));
    }

    void deleteExpense() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Click on an expense in the table first.");
            return;
        }

        int index = shownRows.get(row);
        Expense ex = expenses.get(index);
        int ans = JOptionPane.showConfirmDialog(this,
                "Delete \"" + ex.getTitle() + "\" (Rs. " + format(ex.getAmount()) + ")?",
                "Delete Expense", JOptionPane.YES_NO_OPTION);

        if (ans == JOptionPane.YES_OPTION) {
            expenses.remove(index);
            saveToFile();
            refreshAll();
        }
    }

    // ---------------- budget page ----------------

    JPanel budgetPage() {
        JPanel page = emptyPage();
        page.add(pageHeader("Budget", "Decide how much you want to spend this month"), BorderLayout.NORTH);

        // left card: set budget
        RoundedPanel setCard = card();
        setCard.setBorder(new EmptyBorder(28, 30, 28, 30));
        setCard.setLayout(new BoxLayout(setCard, BoxLayout.Y_AXIS));

        JLabel h = label("Set Monthly Budget", Font.BOLD, 18, textDark);
        h.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = label("Enter the total amount you plan to spend in " + monthName() + ".", Font.PLAIN, 13, textLight);
        s.setAlignmentX(LEFT_ALIGNMENT);
        setCard.add(h);
        setCard.add(Box.createVerticalStrut(4));
        setCard.add(s);
        setCard.add(Box.createVerticalStrut(22));

        budgetField = makeField();
        addToForm(setCard, "Budget amount (Rs.)", budgetField);

        budgetBtn = new RoundButton("Save Budget", accent, accentDark);
        budgetBtn.setAlignmentX(LEFT_ALIGNMENT);
        budgetBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        budgetBtn.addActionListener(this);
        setCard.add(budgetBtn);
        setCard.add(Box.createVerticalStrut(14));

        budgetMsg = label(" ", Font.BOLD, 13, green);
        budgetMsg.setAlignmentX(LEFT_ALIGNMENT);
        setCard.add(budgetMsg);
        setCard.add(Box.createVerticalGlue());

        // right card: info about this month
        RoundedPanel infoCard = card();
        infoCard.setBorder(new EmptyBorder(28, 30, 28, 30));
        infoCard.setLayout(new GridLayout(0, 1, 0, 4));

        infoCard.add(label("This Month", Font.BOLD, 18, textDark));
        infoBudget = new JLabel();
        infoSpent = new JLabel();
        infoLeft = new JLabel();
        infoDays = new JLabel();
        infoDaily = new JLabel();
        infoCard.add(infoRow("Budget", infoBudget));
        infoCard.add(infoRow("Spent so far", infoSpent));
        infoCard.add(infoRow("Remaining", infoLeft));
        infoCard.add(infoRow("Days left", infoDays));
        infoCard.add(infoRow("You can spend per day", infoDaily));

        tipLabel = label(" ", Font.PLAIN, 13, textLight);
        infoCard.add(tipLabel);

        JPanel row = new JPanel(new GridLayout(1, 2, 20, 0));
        row.setOpaque(false);
        row.add(setCard);
        row.add(infoCard);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(row, BorderLayout.NORTH);
        row.setPreferredSize(new Dimension(0, 380));

        page.add(holder, BorderLayout.CENTER);
        return page;
    }

    JPanel infoRow(String name, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new MatteBorder(0, 0, 1, 0, lineColor));
        p.add(label(name, Font.PLAIN, 14, textLight), BorderLayout.WEST);
        value.setFont(font(Font.BOLD, 15));
        value.setForeground(textDark);
        p.add(value, BorderLayout.EAST);
        return p;
    }

    void setBudget() {
        double b;
        try {
            b = Double.parseDouble(budgetField.getText().trim());
        } catch (NumberFormatException ex) {
            budgetMsg.setForeground(red);
            budgetMsg.setText("Please enter a valid number.");
            return;
        }

        if (b <= 0) {
            budgetMsg.setForeground(red);
            budgetMsg.setText("Budget should be more than 0.");
            return;
        }

        budget = b;
        saveToFile();
        refreshAll();
        budgetField.setText("");
        budgetMsg.setForeground(green);
        budgetMsg.setText("Budget saved: Rs. " + format(budget));
    }

    void updateBudgetPage() {
        double spent = getTotal();
        double left = budget - spent;
        int days = daysLeftInMonth();

        infoBudget.setText("Rs. " + format(budget));
        infoSpent.setText("Rs. " + format(spent));
        infoLeft.setText("Rs. " + format(left));
        if (budget == 0) {
            infoLeft.setText("Rs. 0");
        }
        infoDays.setText(days + "");

        if (left > 0) {
            infoDaily.setText("Rs. " + format(left / days));
        } else {
            infoDaily.setText("Rs. 0");
        }

        if (budget > 0 && left < 0) {
            infoLeft.setForeground(red);
        } else {
            infoLeft.setForeground(green);
        }

        if (budget == 0) {
            tipLabel.setText("Tip: set a budget so the app can warn you.");
        } else if (left < 0) {
            tipLabel.setText("Tip: you are over budget, try to cut down on extras.");
        } else if (spent / budget >= 0.75) {
            tipLabel.setText("Tip: 75% used already, spend carefully.");
        } else {
            tipLabel.setText("Tip: you are doing well, keep it up!");
        }
    }

    // ---------------- common stuff ----------------

    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == dashNav) {
            openPage("dash", dashNav);
        } else if (src == addNav || src == quickAddBtn) {
            openPage("add", addNav);
            titleField.requestFocus();
        } else if (src == listNav) {
            openPage("list", listNav);
        } else if (src == budgetNav) {
            openPage("budget", budgetNav);
        } else if (src == saveBtn) {
            addExpense();
        } else if (src == resetBtn) {
            clearForm();
        } else if (src == deleteBtn) {
            deleteExpense();
        } else if (src == filterBox) {
            fillTable();
        } else if (src == budgetBtn) {
            setBudget();
        } else {
            // must be one of the category chips
            for (int i = 0; i < chips.length; i++) {
                if (src == chips[i]) {
                    selectChip(i);
                }
            }
        }
    }

    void refreshAll() {
        updateDashboard();
        fillTable();
        updateBudgetPage();
    }

    double getTotal() {
        double sum = 0;
        for (Expense ex : expenses) {
            sum += ex.getAmount();
        }
        return sum;
    }

    double[] categoryTotals() {
        double[] totals = new double[categories.length];
        for (Expense ex : expenses) {
            for (int j = 0; j < categories.length; j++) {
                if (ex.getCategory().equals(categories[j])) {
                    totals[j] += ex.getAmount();
                }
            }
        }
        return totals;
    }

    Color colorOf(String category) {
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                return catColors[i];
            }
        }
        return textLight;
    }

    int daysLeftInMonth() {
        LocalDate today = LocalDate.now();
        return today.lengthOfMonth() - today.getDayOfMonth() + 1;
    }

    // 1500.0 -> 1,500   and   99.5 -> 99.50
    String format(double x) {
        if (x == (long) x) {
            return String.format("%,d", (long) x);
        }
        return String.format("%,.2f", x);
    }

    void saveToFile() {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(fileName));
            pw.println(budget);
            for (Expense ex : expenses) {
                pw.println(ex.toFileLine());
            }
            pw.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save data: " + ex.getMessage());
        }
    }

    void loadFromFile() {
        File f = new File(fileName);
        if (!f.exists()) {
            return;
        }

        try {
            Scanner sc = new Scanner(f);
            if (sc.hasNextLine()) {
                budget = Double.parseDouble(sc.nextLine().trim());
            }
            while (sc.hasNextLine()) {
                String[] parts = sc.nextLine().split(";");
                if (parts.length == 4) {
                    expenses.add(new Expense(parts[0], parts[1], Double.parseDouble(parts[2]), parts[3]));
                }
            }
            sc.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Saved file could not be read, starting fresh.");
        }
    }

    public static void main(String[] args) {
        UIManager.put("ComboBox.selectionBackground", new Color(224, 231, 255));
        UIManager.put("ComboBox.selectionForeground", new Color(30, 41, 59));
        BudgetTracker app = new BudgetTracker();

        // when it runs on the website we open it full size
        if (args.length > 0 && args[0].equals("web")) {
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            app.setMinimumSize(new Dimension(800, 500));
            app.setBounds(0, 0, screen.width, screen.height);
        }
    }
}
