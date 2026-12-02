import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Student Result Processing System
 * --------------------------------
 * Modern dashboard-style Java Swing application.
 *
 * Compile : javac StudentResultSystem.java
 * Run     : java StudentResultSystem
 */
public class StudentResultSystem extends JFrame {

    // ------------------------------------------------------------------
    // Configuration
    // ------------------------------------------------------------------
    private static final String[] SUBJECTS = {
        "Advanced Java Programming",
        "Mobile Application Development",
        "Software Testing",
        "Web Based Application Development",
        "Emerging Trends in Computer Engineering"
    };

    private static final String[] CODES = {"AJP", "MAD", "STE", "WBP", "ETI"};
    private static final int MAX_MARKS = 100;
    private static final int PASS_MARKS = 40;
    private static final String DATA_FILE = "students.csv";
    private static final String COURSE_LINE = "Diploma in Computer Engineering - Semester VI";

    // ------------------------------------------------------------------
    // Modern UI colour palette
    // ------------------------------------------------------------------
    private static final Color DARK_BG       = new Color(0x0F, 0x17, 0x2A);
    private static final Color DARK_CARD     = new Color(0x1E, 0x29, 0x3B);
    private static final Color ACCENT        = new Color(0x14, 0xB8, 0xA6);
    private static final Color ACCENT_2      = new Color(0x7C, 0x3A, 0xED);
    private static final Color SUCCESS       = new Color(0x05, 0x96, 0x69);
    private static final Color DANGER        = new Color(0xE1, 0x1D, 0x48);
    private static final Color NEUTRAL       = new Color(0x64, 0x74, 0x8B);
    private static final Color BG            = new Color(0xF3, 0xF4, 0xF6);
    private static final Color CARD          = Color.WHITE;
    private static final Color BORDER_C      = new Color(0xE2, 0xE8, 0xF0);
    private static final Color ROW_ALT       = new Color(0xF8, 0xFA, 0xFC);
    private static final Color SELECTION     = new Color(0xCC, 0xFB, 0xF1);
    private static final Color TEXT_DARK     = new Color(0x11, 0x18, 0x27);
    private static final Color TEXT_MUTED    = new Color(0x6B, 0x72, 0x80);
    private static final Color TEXT_LIGHT    = new Color(0xCB, 0xD5, 0xE1);

    private static final Font FONT_BASE  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_MONO  = new Font("Consolas", Font.PLAIN, 12);

    private static final DecimalFormat DF = new DecimalFormat("0.00");

    // ------------------------------------------------------------------
    // Data model
    // ------------------------------------------------------------------
    private static class Student {
        int roll;
        String name;
        int[] marks = new int[SUBJECTS.length];

        int total;
        double percentage;
        double cgpa;
        String grade;
        boolean pass;
        int rank;

        void calculate() {
            total = 0;
            pass = true;

            for (int m : marks) {
                total += m;
                if (m < PASS_MARKS) {
                    pass = false;
                }
            }

            percentage = total * 100.0 / (MAX_MARKS * SUBJECTS.length);
            cgpa = Math.min(10.0, percentage / 9.5);
            grade = gradeFor(percentage, pass);
        }

        static String gradeFor(double pct, boolean passed) {
            if (!passed) return "F";
            if (pct >= 90) return "O";
            if (pct >= 80) return "A+";
            if (pct >= 70) return "A";
            if (pct >= 60) return "B+";
            if (pct >= 50) return "B";
            return "C";
        }
    }

    private final List<Student> students = new ArrayList<>();

    // ------------------------------------------------------------------
    // UI components
    // ------------------------------------------------------------------
    private JTextField txtRoll, txtName, txtSearch;
    private JTextField[] txtMarks = new JTextField[SUBJECTS.length];

    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextArea previewArea;
    private JLabel lblStatus, lblStats;

    // ==================================================================
    // Constructor
    // ==================================================================
    public StudentResultSystem() {
        super("Student Result Processing System");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 800);
        setMinimumSize(new Dimension(1150, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        loadFromFile();
        refreshAll();
    }

    // ------------------------------------------------------------------
    // Header
    // ------------------------------------------------------------------
    private JComponent buildHeader() {
        JPanel header = new GradientPanel();
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(18, 28, 18, 28));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("STUDENT RESULT DASHBOARD");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel(COURSE_LINE + "   |   Marks, Grade, CGPA and Class Rank");
        sub.setFont(FONT_SMALL);
        sub.setForeground(TEXT_LIGHT);
        sub.setBorder(new EmptyBorder(5, 0, 0, 0));

        left.add(title);
        left.add(sub);
        header.add(left, BorderLayout.WEST);

        JLabel date = new JLabel(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        date.setFont(FONT_BOLD);
        date.setForeground(Color.WHITE);
        header.add(date, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(header, BorderLayout.CENTER);

        JPanel accentLine = new JPanel();
        accentLine.setBackground(ACCENT);
        accentLine.setPreferredSize(new Dimension(1, 4));
        wrapper.add(accentLine, BorderLayout.SOUTH);

        return wrapper;
    }

    private static class GradientPanel extends JPanel {
        GradientPanel() {
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, DARK_BG, getWidth(), getHeight(), ACCENT_2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Body
    // ------------------------------------------------------------------
    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(18, 22, 10, 22));

        body.add(buildFormCard(), BorderLayout.WEST);
        body.add(buildRightSide(), BorderLayout.CENTER);

        return body;
    }

    // ------------------------------------------------------------------
    // Student entry form
    // ------------------------------------------------------------------
    private JComponent buildFormCard() {
        JPanel card = cardPanel("Add / Update Student");
        card.setPreferredSize(new Dimension(390, 100));
        card.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(8, 18, 8, 18));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(2, 0, 2, 0);

        int row = 0;

        txtRoll = createField();
        txtName = createField();

        row = addLabeled(form, gc, row, "Roll Number", txtRoll);
        row = addLabeled(form, gc, row, "Student Name", txtName);

        JLabel marksHeader = new JLabel("MARKS  (OUT OF " + MAX_MARKS + ")");
        marksHeader.setFont(new Font("Segoe UI", Font.BOLD, 11));
        marksHeader.setForeground(TEXT_MUTED);
        marksHeader.setBorder(new EmptyBorder(16, 0, 4, 0));

        gc.gridy = row++;
        form.add(marksHeader, gc);

        for (int i = 0; i < SUBJECTS.length; i++) {
            txtMarks[i] = createField();
            row = addLabeled(form, gc, row, SUBJECTS[i], txtMarks[i]);
        }

        card.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 10, 10));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(8, 18, 18, 18));

        FlatButton btnSave = new FlatButton("Save Student", ACCENT);
        FlatButton btnClear = new FlatButton("Clear Form", NEUTRAL);
        FlatButton btnDelete = new FlatButton("Delete Selected", DANGER);
        FlatButton btnReport = new FlatButton("Export Report Card", ACCENT_2);

        btnSave.addActionListener(e -> saveStudent());
        btnClear.addActionListener(e -> clearForm());
        btnDelete.addActionListener(e -> deleteSelected());
        btnReport.addActionListener(e -> exportSelectedReport());

        buttons.add(btnSave);
        buttons.add(btnClear);
        buttons.add(btnDelete);
        buttons.add(btnReport);

        card.add(buttons, BorderLayout.SOUTH);

        return card;
    }

    private int addLabeled(JPanel p, GridBagConstraints gc, int row, String label, JTextField field) {
        JLabel l = new JLabel(label);
        l.setFont(FONT_BASE);
        l.setForeground(TEXT_DARK);
        l.setBorder(new EmptyBorder(8, 0, 3, 0));

        gc.gridy = row++;
        p.add(l, gc);

        gc.gridy = row++;
        p.add(field, gc);

        return row;
    }

    // ------------------------------------------------------------------
    // Right side: table and preview
    // ------------------------------------------------------------------
    private JComponent buildRightSide() {
        JPanel right = new JPanel(new BorderLayout(0, 16));
        right.setOpaque(false);

        JPanel tableCard = cardPanel("Result Sheet");
        tableCard.setLayout(new BorderLayout());

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(0, 16, 10, 16));

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(FONT_BASE);
        searchLabel.setForeground(TEXT_MUTED);

        txtSearch = createField();
        txtSearch.setToolTipText("Filter by roll number or name");

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }
        });

        FlatButton btnAll = new FlatButton("Export All Reports", DARK_CARD);
        btnAll.addActionListener(e -> exportAllReports());

        toolbar.add(searchLabel, BorderLayout.WEST);
        toolbar.add(txtSearch, BorderLayout.CENTER);
        toolbar.add(btnAll, BorderLayout.EAST);

        tableCard.add(toolbar, BorderLayout.NORTH);

        String[] cols = new String[2 + CODES.length + 6];
        int c = 0;

        cols[c++] = "Roll No";
        cols[c++] = "Name";

        for (String code : CODES) {
            cols[c++] = code;
        }

        cols[c++] = "Total";
        cols[c++] = "Percent";
        cols[c++] = "CGPA";
        cols[c++] = "Grade";
        cols[c++] = "Rank";
        cols[c++] = "Result";

        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int col) {
                return false;
            }
        };

        table = new JTable(tableModel);
        styleTable();

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_C));
        sp.getViewport().setBackground(CARD);
        tableCard.add(sp, BorderLayout.CENTER);

        JPanel previewCard = cardPanel("Report Card");
        previewCard.setLayout(new BorderLayout());
        previewCard.setPreferredSize(new Dimension(100, 270));

        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setFont(FONT_MONO);
        previewArea.setForeground(TEXT_DARK);
        previewArea.setBackground(new Color(0xFF, 0xFB, 0xEB));
        previewArea.setBorder(new EmptyBorder(14, 16, 14, 16));
        previewArea.setText("Select a student from the table to view the report card.");

        JScrollPane psp = new JScrollPane(previewArea);
        psp.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_C));
        previewCard.add(psp, BorderLayout.CENTER);

        right.add(tableCard, BorderLayout.CENTER);
        right.add(previewCard, BorderLayout.SOUTH);

        return right;
    }

    private void styleTable() {
        table.setFont(FONT_BASE);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 38));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean s, boolean f, int r, int c) {

                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setBackground(DARK_BG);
                l.setForeground(Color.WHITE);
                l.setFont(FONT_BOLD);
                l.setHorizontalAlignment(c == 1 ? LEFT : CENTER);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                return l;
            }
        });

        int resultCol = table.getColumnCount() - 1;
        int gradeCol = resultCol - 2;

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {

                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                l.setHorizontalAlignment(c == 1 ? LEFT : CENTER);
                l.setFont(FONT_BASE);

                if (!sel) {
                    l.setBackground(r % 2 == 0 ? CARD : ROW_ALT);
                }

                l.setForeground(TEXT_DARK);

                if (c == resultCol) {
                    l.setFont(FONT_BOLD);
                    l.setForeground("PASS".equals(v) ? SUCCESS : DANGER);
                } else if (c == gradeCol) {
                    l.setFont(FONT_BOLD);
                    if ("F".equals(v)) {
                        l.setForeground(DANGER);
                    }
                }

                return l;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
    }

    // ------------------------------------------------------------------
    // Footer
    // ------------------------------------------------------------------
    private JComponent buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CARD);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_C),
                new EmptyBorder(10, 26, 10, 26)));

        lblStats = new JLabel(" ");
        lblStats.setFont(FONT_BOLD);
        lblStats.setForeground(DARK_BG);

        lblStatus = new JLabel("Ready");
        lblStatus.setFont(FONT_SMALL);
        lblStatus.setForeground(TEXT_MUTED);

        footer.add(lblStats, BorderLayout.WEST);
        footer.add(lblStatus, BorderLayout.EAST);

        return footer;
    }

    // ==================================================================
    // Reusable UI components
    // ==================================================================
    private JPanel cardPanel(String title) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

                g2.setColor(BORDER_C);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

                g2.dispose();
            }
        };

        p.setOpaque(false);

        TitledBorder tb = BorderFactory.createTitledBorder(
                new EmptyBorder(0, 0, 0, 0), "  " + title + "  ");
        tb.setTitleFont(FONT_BOLD);
        tb.setTitleColor(DARK_BG);

        p.setBorder(new CompoundBorder(tb, new EmptyBorder(8, 4, 8, 4)));

        return p;
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setFont(FONT_BASE);
        f.setForeground(TEXT_DARK);
        f.setPreferredSize(new Dimension(100, 34));
        setFieldBorder(f, false);

        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                setFieldBorder(f, true);
            }

            @Override
            public void focusLost(FocusEvent e) {
                setFieldBorder(f, false);
            }
        });

        return f;
    }

    private void setFieldBorder(JTextField f, boolean focused) {
        f.setBorder(new CompoundBorder(
                new LineBorder(focused ? ACCENT : BORDER_C, focused ? 2 : 1, true),
                new EmptyBorder(4, 10, 4, 10)));
    }

    private static class FlatButton extends JButton {
        private final Color base;
        private boolean hover, pressed;

        FlatButton(String text, Color base) {
            super(text);
            this.base = base;

            setFont(FONT_BOLD);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(150, 40));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Color c = pressed ? base.darker().darker()
                    : hover ? base.brighter() : base;

            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================================================================
    // Actions
    // ==================================================================
    private void saveStudent() {
        String rollText = txtRoll.getText().trim();
        String name = txtName.getText().trim().replace(",", " ");

        if (rollText.isEmpty() || name.isEmpty()) {
            error("Roll number and student name are required.");
            return;
        }

        int roll;

        try {
            roll = Integer.parseInt(rollText);

            if (roll <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            error("Roll number must be a positive whole number.");
            txtRoll.requestFocus();
            return;
        }

        int[] marks = new int[SUBJECTS.length];

        for (int i = 0; i < SUBJECTS.length; i++) {
            String t = txtMarks[i].getText().trim();

            try {
                marks[i] = Integer.parseInt(t);

                if (marks[i] < 0 || marks[i] > MAX_MARKS) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                error("Marks for " + SUBJECTS[i] + " must be a whole number between 0 and "
                        + MAX_MARKS + ".");
                txtMarks[i].requestFocus();
                return;
            }
        }

        Student existing = findByRoll(roll);

        if (existing != null) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "A record with roll number " + roll + " already exists.\nDo you want to update it?",
                    "Confirm Update",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            existing.name = name;
            existing.marks = marks;
            status("Record updated for roll number " + roll);
        } else {
            Student s = new Student();
            s.roll = roll;
            s.name = name;
            s.marks = marks;

            students.add(s);
            status("New record added for roll number " + roll);
        }

        saveToFile();
        refreshAll();
        selectRoll(roll);
        clearFormFields();
    }

    private void deleteSelected() {
        Student s = getSelectedStudent();

        if (s == null) {
            error("Please select a student in the table first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete the record of " + s.name + " (Roll " + s.roll + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            students.remove(s);
            saveToFile();
            refreshAll();
            clearFormFields();
            previewArea.setText("Select a student from the table to view the report card.");
            status("Record deleted");
        }
    }

    private void clearForm() {
        clearFormFields();
        table.clearSelection();
        status("Form cleared");
    }

    private void clearFormFields() {
        txtRoll.setText("");
        txtName.setText("");

        for (JTextField f : txtMarks) {
            f.setText("");
        }

        txtRoll.requestFocus();
    }

    private void onRowSelected() {
        Student s = getSelectedStudent();

        if (s == null) {
            return;
        }

        txtRoll.setText(String.valueOf(s.roll));
        txtName.setText(s.name);

        for (int i = 0; i < txtMarks.length; i++) {
            txtMarks[i].setText(String.valueOf(s.marks[i]));
        }

        previewArea.setText(buildReportCard(s));
        previewArea.setCaretPosition(0);
    }

    private void applyFilter() {
        String q = txtSearch.getText().trim();

        if (q.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(q), 0, 1));
        }
    }

    // ==================================================================
    // Calculations
    // ==================================================================
    private void calculateAll() {
        for (Student s : students) {
            s.calculate();
        }

        for (Student s : students) {
            int better = 0;

            for (Student o : students) {
                if (o.total > s.total) {
                    better++;
                }
            }

            s.rank = better + 1;
        }
    }

    private void refreshAll() {
        calculateAll();

        students.sort(Comparator
                .<Student>comparingInt(s -> s.rank)
                .thenComparingInt(s -> s.roll));

        tableModel.setRowCount(0);

        for (Student s : students) {
            Object[] row = new Object[tableModel.getColumnCount()];
            int c = 0;

            row[c++] = s.roll;
            row[c++] = s.name;

            for (int m : s.marks) {
                row[c++] = m;
            }

            row[c++] = s.total + " / " + (MAX_MARKS * SUBJECTS.length);
            row[c++] = DF.format(s.percentage) + "%";
            row[c++] = DF.format(s.cgpa);
            row[c++] = s.grade;
            row[c++] = s.rank;
            row[c++] = s.pass ? "PASS" : "FAIL";

            tableModel.addRow(row);
        }

        updateStats();
    }

    private void updateStats() {
        if (students.isEmpty()) {
            lblStats.setText("No records available. Add a student to begin.");
            return;
        }

        int passed = 0;
        double sum = 0;

        for (Student s : students) {
            if (s.pass) {
                passed++;
            }

            sum += s.percentage;
        }

        Student topper = students.get(0);

        lblStats.setText(String.format(
                "Students: %d     Passed: %d     Failed: %d     Class Average: %s%%     Topper: %s (%s%%)",
                students.size(),
                passed,
                students.size() - passed,
                DF.format(sum / students.size()),
                topper.name,
                DF.format(topper.percentage)));
    }

    // ==================================================================
    // File handling
    // ==================================================================
    private void saveToFile() {
        File file = new File(DATA_FILE);

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            for (Student s : students) {
                StringBuilder sb = new StringBuilder();
                sb.append(s.roll).append(',').append(s.name);

                for (int m : s.marks) {
                    sb.append(',').append(m);
                }

                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException ex) {
            error("Could not save data file: " + ex.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(DATA_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] p = line.split(",");

                if (p.length != 2 + SUBJECTS.length) {
                    continue;
                }

                try {
                    Student s = new Student();
                    s.roll = Integer.parseInt(p[0].trim());
                    s.name = p[1].trim();

                    for (int i = 0; i < SUBJECTS.length; i++) {
                        s.marks[i] = Integer.parseInt(p[2 + i].trim());
                    }

                    students.add(s);
                } catch (NumberFormatException ignored) {
                }
            }

            status("Loaded " + students.size() + " record(s) from " + DATA_FILE);
        } catch (IOException ex) {
            error("Could not read data file: " + ex.getMessage());
        }
    }

    private void exportSelectedReport() {
        Student s = getSelectedStudent();

        if (s == null) {
            error("Please select a student in the table first.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("ReportCard_" + s.roll + ".txt"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        writeText(fc.getSelectedFile(), buildReportCard(s));
    }

    private void exportAllReports() {
        if (students.isEmpty()) {
            error("There are no records to export.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("All_Report_Cards.txt"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        StringBuilder sb = new StringBuilder();

        for (Student s : students) {
            sb.append(buildReportCard(s))
              .append(System.lineSeparator())
              .append(System.lineSeparator());
        }

        writeText(fc.getSelectedFile(), sb.toString());
    }

    private void writeText(File file, String text) {
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)))) {

            pw.print(text);
            status("Saved: " + file.getAbsolutePath());

            JOptionPane.showMessageDialog(this,
                    "Report saved successfully.\n" + file.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            error("Could not write file: " + ex.getMessage());
        }
    }

    private String buildReportCard(Student s) {
        String line = repeat('=', 66);
        String thin = repeat('-', 66);

        StringBuilder sb = new StringBuilder();

        sb.append(line).append('\n');
        sb.append(center("STUDENT REPORT CARD", 66)).append('\n');
        sb.append(center(COURSE_LINE, 66)).append('\n');
        sb.append(line).append('\n');

        sb.append(String.format("Roll Number  : %d%n", s.roll));
        sb.append(String.format("Student Name : %s%n", s.name));
        sb.append(String.format("Issued On    : %s%n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))));

        sb.append(thin).append('\n');
        sb.append(String.format("%-42s %7s %6s %8s%n",
                "Subject", "Marks", "Max", "Status"));
        sb.append(thin).append('\n');

        for (int i = 0; i < SUBJECTS.length; i++) {
            sb.append(String.format("%-42s %7d %6d %8s%n",
                    SUBJECTS[i], s.marks[i], MAX_MARKS,
                    s.marks[i] >= PASS_MARKS ? "Pass" : "Fail"));
        }

        sb.append(thin).append('\n');
        sb.append(String.format("%-30s: %d / %d%n",
                "Total Marks", s.total, MAX_MARKS * SUBJECTS.length));
        sb.append(String.format("%-30s: %s%%%n", "Percentage", DF.format(s.percentage)));
        sb.append(String.format("%-30s: %s / 10%n", "CGPA", DF.format(s.cgpa)));
        sb.append(String.format("%-30s: %s%n", "Grade", s.grade));
        sb.append(String.format("%-30s: %d of %d students%n",
                "Class Rank", s.rank, students.size()));
        sb.append(String.format("%-30s: %s%n", "Final Result", s.pass ? "PASS" : "FAIL"));

        sb.append(line).append('\n');
        sb.append("CGPA = Percentage / 9.5.  A student must score at least ")
          .append(PASS_MARKS)
          .append(" in every subject to pass.\n");
        sb.append(line);

        return sb.toString();
    }

    // ==================================================================
    // Helpers
    // ==================================================================
    private Student getSelectedStudent() {
        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int roll = (Integer) tableModel.getValueAt(modelRow, 0);

        return findByRoll(roll);
    }

    private Student findByRoll(int roll) {
        for (Student s : students) {
            if (s.roll == roll) {
                return s;
            }
        }

        return null;
    }

    private void selectRoll(int roll) {
        for (int i = 0; i < table.getRowCount(); i++) {
            int modelRow = table.convertRowIndexToModel(i);

            if ((Integer) tableModel.getValueAt(modelRow, 0) == roll) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private static String repeat(char ch, int n) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < n; i++) {
            sb.append(ch);
        }

        return sb.toString();
    }

    private static String center(String text, int width) {
        int pad = Math.max(0, (width - text.length()) / 2);
        return repeat(' ', pad) + text;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void status(String msg) {
        lblStatus.setText(msg);
    }

    // ==================================================================
    // Entry point
    // ==================================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        UIManager.put("OptionPane.messageFont", FONT_BASE);
        UIManager.put("OptionPane.buttonFont", FONT_BASE);

        SwingUtilities.invokeLater(() -> new StudentResultSystem().setVisible(true));
    }
}
