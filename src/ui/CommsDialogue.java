package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;

public class CommsDialog extends JDialog {
    private final String currentNode;
    private final JComboBox<String> targetCombo;
    private final JTextArea logArea = new JTextArea();
    private final JTextField inputField = new JTextField();

    public CommsDialog(Frame owner, String currentNode, boolean isEmployee) {
        super(owner, "Encrypted Channel - Node: " + currentNode, true);
        this.currentNode = currentNode;

        setSize(580, 410);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        topBar.setBackground(new Color(10, 22, 42));
        JLabel lbl = new JLabel("Target Socket:");
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        topBar.add(lbl);

        if (isEmployee) {
            targetCombo = new JComboBox<>(new String[]{"Admin"});
        } else {
            List<String> names = MainAppBridge.getAllEmployees().stream()
                    .map(models.Employee::getName)
                    .toArray(java.util.stream.Stream<String>::toArray) != null
                    ? MainAppBridge.getAllEmployees().stream().map(models.Employee::getName).toList()
                    : List.of("haseeb");
            targetCombo = new JComboBox<>(names.toArray(new String[0]));
        }
        targetCombo.setPreferredSize(new Dimension(130, 28));
        topBar.add(targetCombo);
        add(topBar, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout(8, 0));
        bottomBar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bottomBar.add(inputField, BorderLayout.CENTER);

        JButton sendBtn = new JButton("Transmit Packet");
        sendBtn.setBackground(new Color(47, 111, 228));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        bottomBar.add(sendBtn, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);

        targetCombo.addActionListener(e -> refreshChannel());
        sendBtn.addActionListener(e -> sendPacket());

        refreshChannel();
    }

    private void refreshChannel() {
        String target = targetCombo.getSelectedItem() != null ? targetCombo.getSelectedItem().toString() : "Admin";
        StringBuilder sb = new StringBuilder();
        sb.append("=======================================================\n");
        sb.append("   HANDSHAKE SECURED: ").append(target.toUpperCase()).append("\n");
        sb.append("=======================================================\n\n");

        List<String> incoming = MainAppBridge.getMessagesFrom(target, currentNode);
        for (String msg : incoming) {
            sb.append("[IN] ").append(target).append(": ").append(msg).append("\n");
        }
        logArea.setText(sb.toString());
    }

    private void sendPacket() {
        String text = inputField.getText().trim();
        String target = targetCombo.getSelectedItem() != null ? targetCombo.getSelectedItem().toString() : "Admin";
        if (text.isEmpty()) return;

        MainAppBridge.recordMessage(currentNode, target, text);
        logArea.append("[OUT] " + currentNode + ": " + text + "\n");
        inputField.setText("");
    }
}