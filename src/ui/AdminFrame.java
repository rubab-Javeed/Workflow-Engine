package ui;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import models.*;

public class AdminFrame extends JFrame {
    private final JPanel mainContent = new JPanel(new BorderLayout());

    public AdminFrame() {
        setTitle("ERP Terminal Control - Master Node");
        setSize(860, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new GridLayout(7, 1, 0, 8));
        sidebar.setBackground(new Color(34, 49, 66));
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JButton regBtn = navButton("Register Employee", new Color(55, 74, 96));
        JButton termBtn = navButton("Terminate Employee", new Color(55, 74, 96));
        JButton compileBtn = navButton("Compile Team Array", new Color(55, 74, 96));
        JButton routeBtn = navButton("Auto-Route Task", new Color(55, 74, 96));
        JButton intelBtn = navButton("System Intelligence", new Color(55, 74, 96));
        JButton commsBtn = navButton("Secure Comms", new Color(55, 74, 96));
        JButton exitBtn = navButton("Terminate Session", new Color(214, 38, 48));

        regBtn.addActionListener(e -> showRegisterDialog());
        termBtn.addActionListener(e -> showTerminateDialog());
        compileBtn.addActionListener(e -> showCompileTeamPanel());
        routeBtn.addActionListener(e -> showAutoRoutePanel());
        intelBtn.addActionListener(e -> showIntelligencePanel());
        commsBtn.addActionListener(e -> new CommsDialog(this, "Admin", false).setVisible(true));
        exitBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(regBtn);
        sidebar.add(termBtn);
        sidebar.add(compileBtn);
        sidebar.add(routeBtn);
        sidebar.add(intelBtn);
        sidebar.add(commsBtn);
        sidebar.add(exitBtn);

        add(sidebar, BorderLayout.WEST);
        showWelcomePanel();
        add(mainContent, BorderLayout.CENTER);
    }

    private JButton navButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    private void setView(JPanel panel) {
        mainContent.removeAll();
        mainContent.add(panel, BorderLayout.CENTER);
        mainContent.revalidate();
        mainContent.repaint();
    }

    private void showWelcomePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        JPanel box = new JPanel(new GridLayout(2, 1, 0, 8));
        box.setBackground(Color.WHITE);

        JLabel title = new JLabel("Autonomous Allocation Hub", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(22, 65, 148));

        JLabel sub = new JLabel("Admin Privileges Active. System Engine Online.", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(Color.GRAY);

        box.add(title);
        box.add(sub);
        p.add(box);
        setView(p);
    }

    private void showRegisterDialog() {
        JDialog dlg = new JDialog(this, "Resource Registration Node", true);
        dlg.setSize(460, 340);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(null);
        dlg.getContentPane().setBackground(Color.WHITE);

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField cipherField = new JTextField();
        JTextField skillsField = new JTextField();

        addRow(dlg, "Unique Identifier (INT):", idField, 25);
        addRow(dlg, "Full Allocation Name:", nameField, 75);
        addRow(dlg, "Security Cipher:", cipherField, 125);
        addRow(dlg, "Skill Tree (Comma Sep):", skillsField, 175);

        JButton injectBtn = new JButton("Compile & Inject");
        injectBtn.setBackground(new Color(47, 111, 228));
        injectBtn.setForeground(Color.WHITE);
        injectBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        injectBtn.setBounds(215, 230, 195, 42);
        injectBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                String cipher = cipherField.getText().trim();
                List<String> skills = Arrays.asList(skillsField.getText().split(","));
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Full Allocation Name is required.");
                    return;
                }
                if (MainAppBridge.registerEmployee(id, name, cipher, skills)) {
                    JOptionPane.showMessageDialog(dlg, "Employee Node Injected [ID: " + id + "].");
                    dlg.dispose();
                } else {
                    JOptionPane.showMessageDialog(dlg, "Duplicate ID: " + id);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Unique Identifier must be an integer.");
            }
        });
        dlg.add(injectBtn);
        dlg.setVisible(true);
    }

    private void addRow(JDialog dlg, String label, JTextField field, int y) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setBounds(30, y, 175, 28);
        dlg.add(l);

        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBounds(215, y, 195, 32);
        dlg.add(field);
    }

    private void showTerminateDialog() {
        List<Employee> emps = MainAppBridge.getAllEmployees();
        if (emps.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No employee nodes available to purge.");
            return;
        }
        String[] options = emps.stream().map(e -> e.getId() + " - " + e.getName()).toArray(String[]::new);
        JComboBox<String> combo = new JComboBox<>(options);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel("Select Target Node to Purge:"), BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, panel, "Deletion Protocol", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.OK_OPTION && combo.getSelectedItem() != null) {
            String sel = combo.getSelectedItem().toString();
            int id = Integer.parseInt(sel.split("-")[0].trim());
            MainAppBridge.terminateEmployee(id);
            JOptionPane.showMessageDialog(this, "Purged Node [" + sel + "].");
        }
    }

    private void showCompileTeamPanel() {
        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);

        JLabel keyLbl = new JLabel("Cluster Definition Key:");
        keyLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        keyLbl.setBounds(35, 30, 180, 28);
        p.add(keyLbl);

        JTextField keyField = new JTextField("Key1");
        keyField.setBounds(320, 28, 280, 32);
        p.add(keyField);

        JLabel skillLbl = new JLabel("Primary Skill Node:");
        skillLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        skillLbl.setBounds(35, 80, 180, 28);
        p.add(skillLbl);

        JComboBox<String> skillCombo = new JComboBox<>(new String[]{"UI/UX", "JAVA", "BACKEND"});
        skillCombo.setBounds(320, 78, 280, 32);
        p.add(skillCombo);

        JButton execBtn = new JButton("Execute Compilation Matrix");
        execBtn.setBackground(new Color(142, 68, 173));
        execBtn.setForeground(Color.WHITE);
        execBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        execBtn.setBounds(320, 130, 280, 38);
        p.add(execBtn);

        JTextArea terminal = new JTextArea();
        terminal.setEditable(false);
        terminal.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(terminal);
        scroll.setBounds(35, 200, 565, 230);
        scroll.setBorder(BorderFactory.createTitledBorder("Engine Output Terminal"));
        p.add(scroll);

        execBtn.addActionListener(e -> {
            String key = keyField.getText().trim().isEmpty() ? "Key1" : keyField.getText().trim();
            String skill = skillCombo.getSelectedItem().toString();
            terminal.setText(MainAppBridge.compileTeamCluster(key, skill));
        });

        setView(p);
    }

    private void showAutoRoutePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(22, 34, 56));
        topBar.setPreferredSize(new Dimension(0, 62));
        JLabel hdr = new JLabel("AUTO-ROUTE NEW LOGIC BLOCK", SwingConstants.CENTER);
        hdr.setForeground(Color.WHITE);
        hdr.setFont(new Font("SansSerif", Font.BOLD, 16));
        topBar.add(hdr, BorderLayout.CENTER);
        p.add(topBar, BorderLayout.NORTH);

        JPanel form = new JPanel(null);
        form.setBackground(Color.WHITE);

        JLabel titleLbl = new JLabel("Task Title / Node Name:");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLbl.setBounds(80, 45, 210, 28);
        form.add(titleLbl);

        JTextField titleField = new JTextField();
        titleField.setBounds(315, 42, 220, 32);
        form.add(titleField);

        JLabel skillLbl = new JLabel("Required Skill Vector:");
        skillLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        skillLbl.setBounds(80, 100, 210, 28);
        form.add(skillLbl);

        JComboBox<String> skillBox = new JComboBox<>(new String[]{"java", "UI/UX", "BACKEND"});
        skillBox.setBounds(315, 97, 220, 32);
        form.add(skillBox);

        JLabel prereqLbl = new JLabel("Prerequisite ID (0 for None):");
        prereqLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        prereqLbl.setBounds(80, 155, 210, 28);
        form.add(prereqLbl);

        JTextField prereqField = new JTextField("0");
        prereqField.setBounds(315, 152, 220, 32);
        form.add(prereqField);

        JButton routeBtn = new JButton("Execute Auto-Routing Protocol");
        routeBtn.setBackground(new Color(89, 98, 224));
        routeBtn.setForeground(Color.WHITE);
        routeBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        routeBtn.setBounds(80, 215, 455, 40);
        form.add(routeBtn);

        JLabel statusLbl = new JLabel("", SwingConstants.CENTER);
        statusLbl.setFont(new Font("SansSerif", Font.ITALIC, 13));
        statusLbl.setForeground(new Color(34, 153, 84));
        statusLbl.setBounds(80, 270, 455, 28);
        form.add(statusLbl);

        routeBtn.addActionListener(e -> {
            try {
                int prereq = Integer.parseInt(prereqField.getText().trim());
                String res = MainAppBridge.autoRouteTask(
                        titleField.getText().trim(),
                        skillBox.getSelectedItem().toString(),
                        prereq
                );
                statusLbl.setText(res);
                titleField.setText("");
            } catch (NumberFormatException ex) {
                statusLbl.setText("[ERR] Prerequisite ID must be an integer.");
            }
        });

        p.add(form, BorderLayout.CENTER);
        setView(p);
    }

    private void showIntelligencePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(7, 20, 42));
        top.setPreferredSize(new Dimension(0, 56));
        JLabel title = new JLabel("LIVE SYSTEM WORKLOAD TELEMETRY", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        top.add(title, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        DefaultTableModel nodeModel = new DefaultTableModel(
                new Object[]{"Employee ID", "Employee Name", "Assigned Skills", "Active Workload State"}, 0);
        JTable nodeTable = new JTable(nodeModel);
        tabs.addTab("Individual Node Matrices", new JScrollPane(nodeTable));

        DefaultTableModel clusterModel = new DefaultTableModel(
                new Object[]{"Project ID", "Entity Title", "Skill Dependency", "Execution State"}, 0);
        JTable clusterTable = new JTable(clusterModel);
        tabs.addTab("Project Clusters", new JScrollPane(clusterTable));

        DefaultTableModel roadModel = new DefaultTableModel(
                new Object[]{"Execution Path", "Task ID", "Task Title", "Skill Node", "Assigned Resource", "Status"}, 0);
        JTable roadTable = new JTable(roadModel);
        tabs.addTab("Task Dependency Roadmap", new JScrollPane(roadTable));

        Runnable reload = () -> {
            nodeModel.setRowCount(0);
            for (Employee emp : MainAppBridge.getAllEmployees()) {
                nodeModel.addRow(new Object[]{
                        emp.getId(),
                        emp.getName(),
                        emp.getSkillsFormatted(),
                        emp.getActiveWorkload() + " Active Tasks"
                });
            }

            clusterModel.setRowCount(0);
            for (ProjectCluster pc : MainAppBridge.getProjectClusters()) {
                clusterModel.addRow(new Object[]{
                        pc.getProjectId(),
                        pc.getClusterKey(),
                        "[" + pc.getPrimarySkill() + "]",
                        pc.getExecutionState()
                });
            }

            roadModel.setRowCount(0);
            List<TaskNode> ordered = MainAppBridge.getTopologicalRoadmap();
            for (int i = 0; i < ordered.size(); i++) {
                TaskNode t = ordered.get(i);
                roadModel.addRow(new Object[]{
                        "Step " + (i + 1),
                        t.getTaskId(),
                        t.getTitle(),
                        "[" + t.getRequiredSkill() + "]",
                        "Emp ID: " + t.getAssignedEmployeeId(),
                        t.getStatus()
                });
            }
        };

        reload.run();
        p.add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        JButton refreshBtn = new JButton("Refresh Telemetry");
        refreshBtn.setBackground(new Color(16, 163, 108));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        refreshBtn.addActionListener(e -> reload.run());
        bottom.add(refreshBtn);
        p.add(bottom, BorderLayout.SOUTH);

        setView(p);
    }
}