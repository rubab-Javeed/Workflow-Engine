package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import models.*;

public class EmployeeFrame extends JFrame {
    private final Employee employee;
    private final JList<String> taskList;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final List<TaskNode> currentTasks;

    public EmployeeFrame(Employee employee) {
        this.employee = employee;
        this.currentTasks = MainAppBridge.getTasksForEmployee(employee.getName());

        setTitle("Local Execution Space");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(16, 150, 96));
        banner.setPreferredSize(new Dimension(760, 56));
        JLabel sessionLabel = new JLabel("ACTIVE SESSION: " + employee.getName().toUpperCase(), SwingConstants.CENTER);
        sessionLabel.setForeground(Color.WHITE);
        sessionLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        banner.add(sessionLabel, BorderLayout.CENTER);
        add(banner, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 10));

        taskList = new JList<>(listModel);
        taskList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(taskList);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "Assigned Dependency Array",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new GridLayout(3, 1, 0, 14));
        rightPanel.setPreferredSize(new Dimension(230, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(14, 4, 14, 14));

        JButton completeBtn = styleBtn("Complete Task", new Color(16, 163, 108));
        JButton commsBtn = styleBtn("Comms", new Color(47, 111, 228));
        JButton terminateBtn = styleBtn("Terminate Connection", new Color(214, 38, 48));

        completeBtn.addActionListener(e -> handleCompleteTask());
        commsBtn.addActionListener(e -> new CommsDialog(this, employee.getName(), true).setVisible(true));
        terminateBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        rightPanel.add(completeBtn);
        rightPanel.add(commsBtn);
        rightPanel.add(terminateBtn);
        add(rightPanel, BorderLayout.EAST);

        refreshTasks();
    }

    private JButton styleBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        return b;
    }

    private void refreshTasks() {
        listModel.clear();
        List<TaskNode> tasks = MainAppBridge.getTasksForEmployee(employee.getName());
        currentTasks.clear();
        currentTasks.addAll(tasks);

        if (currentTasks.isEmpty()) {
            listModel.addElement(">> Array is empty. No pointers assigned.");
            taskList.setEnabled(false);
        } else {
            taskList.setEnabled(true);
            for (TaskNode t : currentTasks) {
                listModel.addElement(String.format("[ID: %d] %-12s |  %s", t.getTaskId(), t.getTitle(), t.getStatus()));
            }
            taskList.setSelectedIndex(0);
        }
    }

    private void handleCompleteTask() {
        if (!taskList.isEnabled() || currentTasks.isEmpty()) return;
        int idx = taskList.getSelectedIndex();
        if (idx < 0 || idx >= currentTasks.size()) return;

        TaskNode selected = currentTasks.get(idx);
        if (MainAppBridge.completeTask(selected.getTaskId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Task State Saved [ID: " + selected.getTaskId() + "].",
                    "Message",
                    JOptionPane.INFORMATION_MESSAGE
            );
            refreshTasks();
        }
    }
}