package fcfs;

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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Owner: Calanoc, Maryrose Meagan */

@SuppressWarnings("serial")
public final class FcfsPanel extends JPanel {

    private static final int MAX_PROCESSES = 50;
    private static final int MAX_TIME = 1000;
    private static final Color PAGE = new Color(245, 247, 250);
    private final FcfsScheduler scheduler = new FcfsScheduler();
    private final Runnable backToMenu;
    private final JTextField countField = new JTextField();
    private final DefaultTableModel input = new DefaultTableModel(
            new Object[]{"PID", "Arrival Time", "Burst Time"}, 0);
    private final DefaultTableModel output = new DefaultTableModel(
            new Object[]{"PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable inputTable = new JTable(input);
    private final JTable outputTable = new JTable(output);
    private final JLabel avgWait = new JLabel("-");
    private final JLabel avgTurn = new JLabel("-");
    private final JLabel avgResponse = new JLabel("-");
    private final JLabel utilization = new JLabel("-");
    private final JLabel throughput = new JLabel("-");
    private final JLabel resultsHeading = new JLabel("Results");
    private final GanttChart gantt = new GanttChart();
    private final JPanel results = new JPanel();

    public FcfsPanel(Runnable backToMenu) {
        this.backToMenu = backToMenu;
        setLayout(new BorderLayout());
        add(topBar(), BorderLayout.NORTH);

        JPanel page = new JPanel();
        page.setBackground(PAGE);
        page.setBorder(new EmptyBorder(16, 24, 20, 24));
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        addWide(page, inputCard());
        page.add(Box.createVerticalStrut(12));
        addWide(page, processCard());
        page.add(Box.createVerticalStrut(12));
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setBackground(Color.WHITE);
        results.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                new Color(220, 224, 230)), new EmptyBorder(16, 16, 16, 16)));
        addWide(results, resultsHeading);
        results.add(Box.createVerticalStrut(10));
        JPanel metrics = new JPanel(new GridLayout(1, 5, 8, 0));
        metrics.setBackground(Color.WHITE);
        metrics.add(summary("Avg Waiting Time", avgWait));
        metrics.add(summary("Avg Turnaround Time", avgTurn));
        metrics.add(summary("Avg Response Time", avgResponse));
        metrics.add(summary("CPU Utilization", utilization));
        metrics.add(summary("Throughput", throughput));
        addWide(results, metrics);
        results.add(Box.createVerticalStrut(12));
        addWide(results, new JLabel("Gantt Chart"));
        JScrollPane graphScroll = new JScrollPane(gantt,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        graphScroll.setPreferredSize(new Dimension(900, 135));
        addWide(results, graphScroll);
        results.add(Box.createVerticalStrut(12));
        addWide(results, new JLabel("Process Results"));
        outputTable.setRowHeight(26);
        outputTable.getTableHeader().setReorderingAllowed(false);
        addWide(results, new JScrollPane(outputTable));
        results.setVisible(false);
        addWide(page, results);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(PAGE);
        wrapper.add(page, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        countField.setText("5");
        generateTable();
    }

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));
        JButton back = new JButton("< Back to Menu");
        back.addActionListener(event -> backToMenu.run());
        JLabel title = new JLabel("CPU Scheduling | " + scheduler.getName() + " | Non-preemptive");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        bar.add(back, BorderLayout.WEST);
        bar.add(title, BorderLayout.CENTER);
        return bar;
    }

    private JPanel inputCard() {
        JPanel card = card(new JPanel(new BorderLayout(10, 10)));
        JPanel fields = new JPanel(new BorderLayout(12, 0));
        fields.setBackground(Color.WHITE);
        fields.add(labeledField("Number of Processes (1-" + MAX_PROCESSES + ")", countField),
                BorderLayout.CENTER);
        JButton generate = new JButton("Generate Process Table");
        generate.addActionListener(event -> generateTable());
        fields.add(generate, BorderLayout.EAST);
        card.add(fields, BorderLayout.CENTER);
        return card;
    }

    private JPanel processCard() {
        JPanel card = card(new JPanel(new BorderLayout(10, 10)));
        inputTable.setRowHeight(26);
        inputTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane tableScroll = new JScrollPane(inputTable);
        tableScroll.setPreferredSize(new Dimension(900, 230));
        JButton sample = new JButton("Load Sample Data");
        sample.addActionListener(event -> loadSampleData());
        JButton reset = new JButton("Reset / Clear");
        reset.addActionListener(event -> resetAll());
        JButton solve = new JButton("Solve");
        solve.setBackground(new Color(25, 135, 84));
        solve.setForeground(Color.WHITE);
        solve.addActionListener(event -> solve());
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBackground(Color.WHITE);
        JPanel left = new JPanel();
        left.setBackground(Color.WHITE);
        left.add(sample);
        left.add(reset);
        buttons.add(left, BorderLayout.WEST);
        buttons.add(solve, BorderLayout.EAST);
        card.add(new JLabel("Process Table"), BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private void generateTable() {
        Integer count = readInteger(countField.getText());
        if (count == null || count < 1 || count > MAX_PROCESSES) {
            warn("Number of processes must be a whole number from 1 to " + MAX_PROCESSES + ".");
            return;
        }
        input.setRowCount(0);
        for (int pid = 1; pid <= count; pid++) {
            input.addRow(new Object[]{pid, "", ""});
        }
        results.setVisible(false);
        revalidate();
        repaint();
    }

    private void loadSampleData() {
        int[][] rows = {
                {1, 4, 5},
                {2, 6, 4},
                {3, 0, 3},
                {4, 6, 2},
                {5, 5, 4}
        };
        countField.setText(String.valueOf(rows.length));
        input.setRowCount(0);
        for (int[] row : rows) {
            input.addRow(new Object[]{row[0], row[1], row[2]});
        }
        results.setVisible(false);
        revalidate();
        repaint();
    }

    private void resetAll() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().cancelCellEditing();
        }
        countField.setText("");
        input.setRowCount(0);
        output.setRowCount(0);
        gantt.setSlices(List.of());
        results.setVisible(false);
        revalidate();
        repaint();
    }

    private void solve() {
        if (inputTable.isEditing() && !inputTable.getCellEditor().stopCellEditing()) {
            return;
        }
        Integer count = readInteger(countField.getText());
        if (count == null || count < 1 || count > MAX_PROCESSES) {
            warn("Number of processes must be a whole number from 1 to " + MAX_PROCESSES + ".");
            return;
        }
        if (input.getRowCount() != count) {
            warn("Click Generate Process Table after changing the number of processes.");
            return;
        }
        List<FcfsProcess> processes = new ArrayList<>();
        Set<Integer> pids = new HashSet<>();
        for (int row = 0; row < count; row++) {
            int number = row + 1;
            Integer pid = cell(row, 0);
            if (pid == null || pid < 1 || pid > 9999) {
                warn("PID in row " + number + " must be a whole number from 1 to 9999.");
                return;
            }
            if (!pids.add(pid)) {
                warn("PID " + pid + " is used more than once. Each PID must be unique.");
                return;
            }
            Integer arrival = cell(row, 1);
            if (arrival == null || arrival < 0 || arrival > MAX_TIME) {
                warn("Arrival time of PID " + pid + " must be a whole number from 0 to "
                        + MAX_TIME + ".");
                return;
            }
            Integer burst = cell(row, 2);
            if (burst == null || burst < 1 || burst > MAX_TIME) {
                warn("Burst time of PID " + pid + " must be a whole number from 1 to "
                        + MAX_TIME + ".");
                return;
            }
            processes.add(new FcfsProcess(pid, arrival, burst));
        }
        display(scheduler.schedule(processes));
    }

    private Integer cell(int row, int column) {
        Object value = input.getValueAt(row, column);
        return readInteger(value == null ? "" : value.toString());
    }

    private void display(FcfsResult result) {
        output.setRowCount(0);
        for (FcfsProcess process : result.getProcesses()) {
            output.addRow(new Object[]{process.getPid(), process.getArrival(), process.getBurst(),
                    process.getCompletion(), process.getTurnaround(), process.getWaiting(),
                    process.getResponse()});
        }
        resultsHeading.setText(scheduler.getName() + " - Results (total time "
                + result.getTotalTime() + ")");
        avgWait.setText(String.format(Locale.ROOT, "%.2f", result.getAverageWaiting()));
        avgTurn.setText(String.format(Locale.ROOT, "%.2f", result.getAverageTurnaround()));
        avgResponse.setText(String.format(Locale.ROOT, "%.2f", result.getAverageResponse()));
        utilization.setText(String.format(Locale.ROOT, "%.2f%%", result.getUtilization()));
        throughput.setText(String.format(Locale.ROOT, "%.4f /unit", result.getThroughput()));
        gantt.setSlices(result.getGantt());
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

    private JPanel labeledField(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);
        JLabel heading = new JLabel(label);
        heading.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JPanel summary(String title, JLabel value) {
        JPanel box = new JPanel();
        box.setBackground(new Color(248, 249, 250));
        box.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230)));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 12));
        heading.setAlignmentX(CENTER_ALIGNMENT);
        value.setFont(new Font("Arial", Font.BOLD, 16));
        value.setAlignmentX(CENTER_ALIGNMENT);
        box.add(heading);
        box.add(Box.createVerticalStrut(8));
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
    private static final class GanttChart extends JPanel {
        private final Color[] colors = {
                new Color(66, 133, 244), new Color(52, 168, 83), new Color(251, 140, 0),
                new Color(171, 71, 188), new Color(0, 172, 193), new Color(229, 57, 53)
        };
        private List<FcfsGanttSlice> slices = new ArrayList<>();
        private int unitWidth = 30;

        GanttChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(900, 110));
        }

        void setSlices(List<FcfsGanttSlice> value) {
            slices = new ArrayList<>(value);
            int total = slices.isEmpty() ? 0 : slices.get(slices.size() - 1).getEnd();
            unitWidth = total == 0 ? 30 : Math.max(12, Math.min(48, 860 / total));
            setPreferredSize(new Dimension(Math.max(900, 40 + total * unitWidth), 110));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (slices.isEmpty()) {
                return;
            }
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics metrics = g.getFontMetrics();
            int left = 20;
            int top = 20;
            int height = 44;
            int lastRight = Integer.MIN_VALUE;
            for (FcfsGanttSlice slice : slices) {
                int x = left + slice.getStart() * unitWidth;
                int width = (slice.getEnd() - slice.getStart()) * unitWidth;
                g.setColor(slice.isIdle() ? new Color(215, 218, 224)
                        : colors[(slice.getPid() - 1) % colors.length]);
                g.fillRect(x, top, width, height);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, top, width, height);
                String label = slice.isIdle() ? "Idle" : "P" + slice.getPid();
                if (metrics.stringWidth(label) + 6 <= width) {
                    g.setColor(slice.isIdle() ? Color.DARK_GRAY : Color.WHITE);
                    g.drawString(label, x + (width - metrics.stringWidth(label)) / 2, top + 26);
                }
                lastRight = drawTick(g, metrics, slice.getStart(), x, top + height, lastRight);
            }
            FcfsGanttSlice last = slices.get(slices.size() - 1);
            drawTick(g, metrics, last.getEnd(), left + last.getEnd() * unitWidth,
                    top + height, lastRight);
        }

        private int drawTick(Graphics2D g, FontMetrics metrics, int time, int x, int axis, int lastRight) {
            g.setColor(Color.DARK_GRAY);
            g.drawLine(x, axis, x, axis + 6);
            String label = String.valueOf(time);
            int labelLeft = x - metrics.stringWidth(label) / 2;
            if (labelLeft > lastRight + 4) {
                g.setColor(Color.BLACK);
                g.drawString(label, labelLeft, axis + 20);
                return labelLeft + metrics.stringWidth(label);
            }
            return lastRight;
        }
    }
}
