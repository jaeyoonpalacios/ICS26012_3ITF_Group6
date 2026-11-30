package clook;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Owner: Escaner, Alessandra Loraine */

@SuppressWarnings("serial")
public final class ClookPanel extends JPanel {

    private static final int MAX_REQUESTS = 100;
    private static final int MAX_DISK_SIZE = 10000;
    private final ClookScheduler scheduler = new ClookScheduler();
    private final Runnable backToMenu;
    private final JTextField sizeField = new JTextField();
    private final JTextField headField = new JTextField();
    private final JTextField countField = new JTextField();
    private final JComboBox<String> direction = new JComboBox<>(new String[]{
            "Toward higher cylinders", "Toward lower cylinders"});
    private final DefaultTableModel requests = new DefaultTableModel(
            new Object[]{"Request #", "Cylinder Number"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 1;
        }
    };
    private final DefaultTableModel steps = new DefaultTableModel(
            new Object[]{"Step", "From", "To", "Head Movement", "Note"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable requestTable = new JTable(requests);
    private final JTable stepTable = new JTable(steps);
    private final JLabel sequence = new JLabel("-");
    private final JLabel total = new JLabel("-");
    private final JLabel average = new JLabel("-");
    private final JPanel results = new JPanel();
    private final HeadPath graph = new HeadPath();

    public ClookPanel(Runnable backToMenu) {
        this.backToMenu = backToMenu;
        setLayout(new BorderLayout());
        add(topBar(), BorderLayout.NORTH);
        JPanel page = new JPanel();
        page.setBackground(new Color(245, 247, 250));
        page.setBorder(new EmptyBorder(16, 24, 20, 24));
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        addWide(page, inputCard());
        page.add(Box.createVerticalStrut(12));
        addWide(page, requestCard());
        page.add(Box.createVerticalStrut(12));
        buildResults();
        results.setVisible(false);
        addWide(page, results);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(245, 247, 250));
        wrapper.add(page, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        sizeField.setText("200");
        headField.setText("50");
        countField.setText("5");
        generateTable();
    }

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));
        JButton back = new JButton("< Back to Menu");
        back.addActionListener(event -> backToMenu.run());
        JLabel title = new JLabel("Disk Scheduling | " + scheduler.getName());
        title.setFont(new Font("Arial", Font.BOLD, 20));
        bar.add(back, BorderLayout.WEST);
        bar.add(title, BorderLayout.CENTER);
        return bar;
    }

    private JPanel inputCard() {
        JPanel card = card(new JPanel(new BorderLayout(10, 10)));
        JPanel fields = new JPanel(new GridLayout(1, 4, 12, 0));
        fields.setBackground(Color.WHITE);
        fields.add(field("Disk Size (cylinders 0 to N-1)", sizeField));
        fields.add(field("Initial Head Position", headField));
        fields.add(field("Number of Requests (1-" + MAX_REQUESTS + ")", countField));
        fields.add(field("Initial Direction", direction));
        JButton generate = new JButton("Generate Request Table");
        generate.addActionListener(event -> generateTable());
        JPanel button = new JPanel(new BorderLayout());
        button.setBackground(Color.WHITE);
        button.add(generate, BorderLayout.EAST);
        card.add(fields, BorderLayout.CENTER);
        card.add(button, BorderLayout.SOUTH);
        return card;
    }

    private JPanel requestCard() {
        JPanel card = card(new JPanel(new BorderLayout(10, 10)));
        requestTable.setRowHeight(26);
        requestTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane tableScroll = new JScrollPane(requestTable);
        tableScroll.setPreferredSize(new Dimension(900, 230));
        JButton sample = new JButton("Load Sample Data");
        sample.addActionListener(event -> loadSampleData());
        JButton reset = new JButton("Reset / Clear");
        reset.addActionListener(event -> resetAll());
        JButton solve = new JButton("Solve");
        solve.setBackground(new Color(25, 135, 84));
        solve.setForeground(Color.WHITE);
        solve.addActionListener(event -> solve());
        JPanel left = new JPanel();
        left.setBackground(Color.WHITE);
        left.add(sample);
        left.add(reset);
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBackground(Color.WHITE);
        buttons.add(left, BorderLayout.WEST);
        buttons.add(solve, BorderLayout.EAST);
        card.add(new JLabel("Disk Request Queue"), BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private void buildResults() {
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setBackground(Color.WHITE);
        results.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                new Color(220, 224, 230)), new EmptyBorder(16, 16, 16, 16)));
        JLabel title = new JLabel("Results");
        title.setFont(new Font("Arial", Font.BOLD, 19));
        addWide(results, title);
        results.add(Box.createVerticalStrut(10));
        addWide(results, new JLabel("Seek Sequence (order of service)"));
        addWide(results, sequence);
        JPanel summary = new JPanel(new GridLayout(1, 2, 10, 0));
        summary.setBackground(Color.WHITE);
        summary.add(summaryBox("Total Head Movement", total));
        summary.add(summaryBox("Average Seek Distance", average));
        addWide(results, summary);
        results.add(Box.createVerticalStrut(12));
        addWide(results, new JLabel("Step-by-Step Head Movement"));
        stepTable.setRowHeight(26);
        stepTable.getTableHeader().setReorderingAllowed(false);
        addWide(results, new JScrollPane(stepTable));
        results.add(Box.createVerticalStrut(12));
        addWide(results, new JLabel("Disk Head Movement Path"));
        graph.setAlignmentX(LEFT_ALIGNMENT);
        addWide(results, graph);
    }

    private void generateTable() {
        Integer size = readInteger(sizeField.getText());
        Integer head = readInteger(headField.getText());
        Integer count = readInteger(countField.getText());
        if (size == null || size < 1 || size > MAX_DISK_SIZE) {
            warn("Disk size must be a whole number from 1 to " + MAX_DISK_SIZE + ".");
            return;
        }
        if (head == null || head < 0 || head >= size) {
            warn("Initial head position must be a whole number from 0 to " + (size - 1) + ".");
            return;
        }
        if (count == null || count < 1 || count > MAX_REQUESTS) {
            warn("Number of requests must be a whole number from 1 to " + MAX_REQUESTS + ".");
            return;
        }
        requests.setRowCount(0);
        for (int i = 1; i <= count; i++) {
            requests.addRow(new Object[]{i, ""});
        }
        results.setVisible(false);
        revalidate();
        repaint();
    }

    private void loadSampleData() {
        int[] sample = {98, 183, 37, 122, 14, 124, 65, 67};
        sizeField.setText("200");
        headField.setText("53");
        countField.setText(String.valueOf(sample.length));
        direction.setSelectedIndex(0);
        requests.setRowCount(0);
        for (int i = 0; i < sample.length; i++) {
            requests.addRow(new Object[]{i + 1, sample[i]});
        }
        results.setVisible(false);
        revalidate();
        repaint();
    }

    private void resetAll() {
        if (requestTable.isEditing()) {
            requestTable.getCellEditor().cancelCellEditing();
        }
        sizeField.setText("");
        headField.setText("");
        countField.setText("");
        direction.setSelectedIndex(0);
        requests.setRowCount(0);
        steps.setRowCount(0);
        results.setVisible(false);
        revalidate();
        repaint();
    }

    private void solve() {
        if (requestTable.isEditing() && !requestTable.getCellEditor().stopCellEditing()) {
            return;
        }
        Integer size = readInteger(sizeField.getText());
        Integer head = readInteger(headField.getText());
        Integer count = readInteger(countField.getText());
        if (size == null || size < 1 || size > MAX_DISK_SIZE) {
            warn("Disk size must be a whole number from 1 to " + MAX_DISK_SIZE + ".");
            return;
        }
        if (head == null || head < 0 || head >= size) {
            warn("Initial head position must be a whole number from 0 to " + (size - 1) + ".");
            return;
        }
        if (count == null || count < 1 || count > MAX_REQUESTS) {
            warn("Number of requests must be a whole number from 1 to " + MAX_REQUESTS + ".");
            return;
        }
        if (requests.getRowCount() != count) {
            warn("Click Generate Request Table after changing the number of requests.");
            return;
        }
        List<Integer> values = new ArrayList<>();
        for (int row = 0; row < count; row++) {
            Object value = requests.getValueAt(row, 1);
            Integer cylinder = readInteger(value == null ? "" : value.toString());
            if (cylinder == null) {
                warn("Request " + (row + 1) + " must be a whole number.");
                return;
            }
            if (cylinder < 0 || cylinder >= size) {
                warn("Request " + (row + 1) + " must be from 0 to " + (size - 1) + ".");
                return;
            }
            values.add(cylinder);
        }
        display(scheduler.schedule(values, head, size, direction.getSelectedIndex() == 0));
    }

    private void display(ClookResult result) {
        steps.setRowCount(0);
        for (int i = 0; i < result.getSteps().size(); i++) {
            ClookStep step = result.getSteps().get(i);
            String note = step.isJump() ? "Return jump (counted)" : "";
            steps.addRow(new Object[]{i + 1, step.getFrom(), step.getTo(), step.getMovement(), note});
        }
        sequence.setText("<html><div style='width:760px;text-align:center'>"
                + String.join(" -> ", result.getPath().stream()
                .map(String::valueOf).toArray(String[]::new)) + "</div></html>");
        total.setText(result.getTotalMovement() + " cylinders");
        average.setText(String.format(Locale.ROOT, "%.2f", result.getAverageSeek()));
        graph.setResult(result, readInteger(sizeField.getText()));
        results.setVisible(true);
        revalidate();
        repaint();
    }

    private JPanel card(JPanel panel) {
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                new EmptyBorder(16, 16, 16, 16)));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        return panel;
    }

    private void addWide(JPanel parent, javax.swing.JComponent component) {
        Dimension preferred = component.getPreferredSize();
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
        component.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(component);
    }

    private JPanel field(String label, java.awt.Component component) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);
        JLabel heading = new JLabel(label);
        heading.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private JPanel summaryBox(String heading, JLabel value) {
        JPanel box = new JPanel();
        box.setBackground(new Color(248, 249, 250));
        box.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230)));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(new JLabel(heading));
        box.add(value);
        return box;
    }

    private Integer readInteger(String text) {
        try {
            return text == null || text.trim().isEmpty() ? null : Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.WARNING_MESSAGE);
    }

    @SuppressWarnings("serial")
    private static final class HeadPath extends JPanel {
        private static final int LEFT = 55;
        private static final int RIGHT = 30;
        private static final int AXIS_Y = 48;
        private static final int PATH_TOP = 80;
        private static final int ROW_GAP = 30;
        private List<ClookStep> steps = new ArrayList<>();
        private List<Integer> path = new ArrayList<>();
        private int diskSize = 200;

        HeadPath() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(900, 200));
            setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230)));
        }

        void setResult(ClookResult result, int size) {
            steps = new ArrayList<>(result.getSteps());
            path = new ArrayList<>(result.getPath());
            diskSize = size;
            int plotBottom = PATH_TOP + steps.size() * ROW_GAP;
            int height = plotBottom + 58;
            setPreferredSize(new Dimension(900, height));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
            refreshParentLayout();
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (path.isEmpty()) {
                return;
            }
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int maxCylinder = diskSize - 1;
            int plotWidth = Math.max(1, getWidth() - LEFT - RIGHT);
            int plotBottom = PATH_TOP + steps.size() * ROW_GAP;
            TreeSet<Integer> cylinders = new TreeSet<>(path);
            cylinders.add(0);
            cylinders.add(maxCylinder);
            drawAxis(g, cylinders, maxCylinder, plotWidth, plotBottom);

            int startX = cylinderX(path.get(0), maxCylinder, plotWidth);
            g.setColor(new Color(46, 125, 50));
            g.fillOval(startX - 3, PATH_TOP - 3, 6, 6);
            drawPointLabel(g, path.get(0), startX, PATH_TOP, LEFT + plotWidth);
            for (int i = 0; i < steps.size(); i++) {
                ClookStep step = steps.get(i);
                int y1 = PATH_TOP + i * ROW_GAP;
                int y2 = y1 + ROW_GAP;
                int x1 = cylinderX(step.getFrom(), maxCylinder, plotWidth);
                int x2 = cylinderX(step.getTo(), maxCylinder, plotWidth);
                if (step.isJump()) {
                    g.setColor(new Color(198, 40, 40));
                    g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_BUTT,
                            BasicStroke.JOIN_MITER, 10.0f, new float[]{8.0f, 6.0f}, 0.0f));
                } else {
                    g.setColor(new Color(46, 125, 50));
                    g.setStroke(new BasicStroke(2.5f));
                }
                g.drawLine(x1, y1, x2, y2);
                g.fillOval(x2 - 3, y2 - 3, 6, 6);
                drawPointLabel(g, step.getTo(), x2, y2, LEFT + plotWidth);
            }
            g.setColor(Color.DARK_GRAY);
            int legendY = plotBottom + 22;
            g.setColor(new Color(198, 40, 40));
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER, 10.0f, new float[]{8.0f, 6.0f}, 0.0f));
            g.drawLine(LEFT, legendY - 5, LEFT + 28, legendY - 5);
            g.setStroke(new BasicStroke(1.0f));
            g.drawString("Dashed red = return jump (counted in total movement).",
                    LEFT + 36, legendY);
            g.setColor(Color.DARK_GRAY);
            g.drawString("Cylinder Number - C-LOOK head path, top to bottom",
                    LEFT, plotBottom + 43);
        }

        private void drawAxis(Graphics2D g, TreeSet<Integer> cylinders, int maxCylinder,
                              int plotWidth, int plotBottom) {
            List<List<int[]>> occupied = new ArrayList<>();
            occupied.add(new ArrayList<>());
            occupied.add(new ArrayList<>());
            int[] rowCounts = new int[2];
            List<AxisLabel> labels = new ArrayList<>();
            int head = path.get(0);
            for (int cylinder : cylinders) {
                if (cylinder == 0 || cylinder == maxCylinder || cylinder == head) {
                    addAxisLabel(cylinder, maxCylinder, plotWidth, g.getFontMetrics(),
                            occupied, rowCounts, labels, true);
                }
            }
            for (int cylinder : cylinders) {
                if (cylinder != 0 && cylinder != maxCylinder && cylinder != head) {
                    addAxisLabel(cylinder, maxCylinder, plotWidth, g.getFontMetrics(),
                            occupied, rowCounts, labels, false);
                }
            }

            int plotRight = LEFT + plotWidth;
            g.setColor(new Color(215, 220, 226));
            g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10.0f, new float[]{2.0f, 4.0f}, 0.0f));
            for (int cylinder : cylinders) {
                int x = cylinderX(cylinder, maxCylinder, plotWidth);
                g.drawLine(x, AXIS_Y, x, plotBottom);
            }
            g.setStroke(new BasicStroke(1.0f));
            g.setColor(new Color(35, 55, 90));
            g.drawLine(LEFT, AXIS_Y, plotRight, AXIS_Y);
            for (int cylinder : cylinders) {
                int x = cylinderX(cylinder, maxCylinder, plotWidth);
                g.drawLine(x, AXIS_Y - 4, x, AXIS_Y + 5);
            }
            for (AxisLabel label : labels) {
                int x = cylinderX(label.cylinder, maxCylinder, plotWidth);
                int baseline = label.row == 0 ? AXIS_Y - 28 : AXIS_Y - 12;
                String text = String.valueOf(label.cylinder);
                g.drawString(text, x - g.getFontMetrics().stringWidth(text) / 2, baseline);
            }
        }

        private void addAxisLabel(int cylinder, int maxCylinder, int plotWidth,
                                  FontMetrics metrics, List<List<int[]>> occupied,
                                  int[] rowCounts, List<AxisLabel> labels, boolean mandatory) {
            String text = String.valueOf(cylinder);
            int x = cylinderX(cylinder, maxCylinder, plotWidth);
            int textWidth = metrics.stringWidth(text);
            int row = fittingRow(x, textWidth, occupied, rowCounts);
            if (row < 0 && mandatory) {
                row = rowCounts[0] <= rowCounts[1] ? 0 : 1;
            }
            if (row >= 0) {
                int labelLeft = x - textWidth / 2 - 3;
                occupied.get(row).add(new int[]{labelLeft, labelLeft + textWidth + 6});
                rowCounts[row]++;
                labels.add(new AxisLabel(cylinder, row));
            }
        }

        private int fittingRow(int x, int textWidth, List<List<int[]>> occupied,
                               int[] rowCounts) {
            int labelLeft = x - textWidth / 2 - 3;
            int labelRight = labelLeft + textWidth + 6;
            boolean fitsFirst = fits(labelLeft, labelRight, occupied.get(0));
            boolean fitsSecond = fits(labelLeft, labelRight, occupied.get(1));
            if (!fitsFirst && !fitsSecond) {
                return -1;
            }
            if (fitsFirst && fitsSecond) {
                return rowCounts[0] <= rowCounts[1] ? 0 : 1;
            }
            return fitsFirst ? 0 : 1;
        }

        private boolean fits(int labelLeft, int labelRight, List<int[]> occupied) {
            for (int[] interval : occupied) {
                if (labelLeft < interval[1] && interval[0] < labelRight) {
                    return false;
                }
            }
            return true;
        }

        private int cylinderX(int cylinder, int maxCylinder, int plotWidth) {
            return maxCylinder <= 0 ? LEFT + plotWidth / 2
                    : LEFT + (int) Math.round((double) cylinder / maxCylinder * plotWidth);
        }

        private void drawPointLabel(Graphics2D g, int cylinder, int x, int y, int plotRight) {
            String text = String.valueOf(cylinder);
            int textWidth = g.getFontMetrics().stringWidth(text);
            int labelX = x + 6;
            if (labelX + textWidth > plotRight) {
                labelX = x - textWidth - 6;
            }
            g.drawString(text, labelX, y + 4);
        }

        private void refreshParentLayout() {
            java.awt.Container parent = getParent();
            if (parent != null) {
                for (java.awt.Container ancestor = parent; ancestor != null;
                     ancestor = ancestor.getParent()) {
                    ancestor.invalidate();
                }
                Dimension preferred = parent.getPreferredSize();
                parent.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
                for (java.awt.Container ancestor = parent; ancestor != null;
                     ancestor = ancestor.getParent()) {
                    ancestor.revalidate();
                }
            }
        }

        private static final class AxisLabel {
            private final int cylinder;
            private final int row;

            AxisLabel(int cylinder, int row) {
                this.cylinder = cylinder;
                this.row = row;
            }
        }
    }
}
