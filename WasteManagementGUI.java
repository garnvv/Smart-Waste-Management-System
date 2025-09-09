import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

class WasteRequest {
    private String requestId;
    private String residentName;
    private String address;
    private String requestType;
    private String status;
    private String assignedWorker;
    private String timestamp;

    public WasteRequest(String residentName, String address, String requestType) {
        this.requestId = UUID.randomUUID().toString().substring(0, 8);
        this.residentName = residentName;
        this.address = address;
        this.requestType = requestType;
        this.status = "Pending";
        this.assignedWorker = "Not assigned";
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getRequestId() { return requestId; }
    public String getResidentName() { return residentName; }
    public String getAddress() { return address; }
    public String getRequestType() { return requestType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAssignedWorker() { return assignedWorker; }
    public void setAssignedWorker(String worker) { this.assignedWorker = worker; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.join(",",
                requestId, residentName, address, requestType, status, assignedWorker, timestamp);
    }

    public static WasteRequest fromString(String str) {
        String[] parts = str.split(",");
        WasteRequest request = new WasteRequest(parts[1], parts[2], parts[3]);
        request.requestId = parts[0];
        request.status = parts[4];
        request.assignedWorker = parts[5];
        request.timestamp = parts[6];
        return request;
    }
}

class Worker {
    private String workerId;
    private String name;
    private String contact;
    private boolean available;

    public Worker(String name, String contact) {
        this.workerId = UUID.randomUUID().toString().substring(0, 8);
        this.name = name;
        this.contact = contact;
        this.available = true;
    }

    public String getWorkerId() { return workerId; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.join(",", workerId, name, contact, String.valueOf(available));
    }

    public static Worker fromString(String str) {
        String[] parts = str.split(",");
        Worker worker = new Worker(parts[1], parts[2]);
        worker.workerId = parts[0];
        worker.available = Boolean.parseBoolean(parts[3]);
        return worker;
    }
}

class WasteManagementSystem {
    private static final String REQUESTS_FILE = "requests.txt";
    private static final String WORKERS_FILE = "workers.txt";
    private List<WasteRequest> requests;
    private List<Worker> workers;

    public WasteManagementSystem() {
        this.requests = new ArrayList<>();
        this.workers = new ArrayList<>();
        loadData();
    }

    private void loadData() {
        // Load requests
        try (BufferedReader reader = new BufferedReader(new FileReader(REQUESTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                requests.add(WasteRequest.fromString(line));
            }
        } catch (FileNotFoundException e) {
            System.out.println("No existing requests file found. A new one will be created.");
        } catch (IOException e) {
            System.out.println("Error reading requests file: " + e.getMessage());
        }

        // Load workers
        try (BufferedReader reader = new BufferedReader(new FileReader(WORKERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                workers.add(Worker.fromString(line));
            }
        } catch (FileNotFoundException e) {
            // Initialize with some default workers if file doesn't exist
            workers.add(new Worker("John Doe", "555-0101"));
            workers.add(new Worker("Jane Smith", "555-0102"));
            workers.add(new Worker("Mike Johnson", "555-0103"));
            saveWorkers();
        } catch (IOException e) {
            System.out.println("Error reading workers file: " + e.getMessage());
        }
    }

    private void saveRequests() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REQUESTS_FILE))) {
            for (WasteRequest request : requests) {
                writer.write(request.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving requests: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveWorkers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(WORKERS_FILE))) {
            for (Worker worker : workers) {
                writer.write(worker.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving workers: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void createRequest(String residentName, String address, String requestType) {
        WasteRequest request = new WasteRequest(residentName, address, requestType);
        requests.add(request);
        assignWorker(request);
        saveRequests();
        JOptionPane.showMessageDialog(null, 
            "Request created successfully.\nRequest ID: " + request.getRequestId(), 
            "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void assignWorker(WasteRequest request) {
        for (Worker worker : workers) {
            if (worker.isAvailable()) {
                request.setAssignedWorker(worker.getName());
                request.setStatus("Assigned");
                worker.setAvailable(false);
                saveWorkers();
                return;
            }
        }
        request.setAssignedWorker("No available workers");
    }

    public List<WasteRequest> getAllRequests() {
        return requests;
    }

    public List<WasteRequest> getPendingRequests() {
        List<WasteRequest> pendingRequests = new ArrayList<>();
        for (WasteRequest request : requests) {
            if (request.getStatus().equals("Pending")) {
                pendingRequests.add(request);
            }
        }
        return pendingRequests;
    }

    public void completeRequest(String requestId) {
        for (WasteRequest request : requests) {
            if (request.getRequestId().equals(requestId)) {
                request.setStatus("Completed");
                // Mark worker as available
                for (Worker worker : workers) {
                    if (worker.getName().equals(request.getAssignedWorker())) {
                        worker.setAvailable(true);
                        break;
                    }
                }
                saveRequests();
                saveWorkers();
                JOptionPane.showMessageDialog(null, 
                    "Request marked as completed.", "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(null, 
            "Request not found with ID: " + requestId, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

public class WasteManagementGUI {
    private WasteManagementSystem system;
    private JFrame mainFrame;
    private JPanel mainPanel;
    private CardLayout cardLayout;

    public WasteManagementGUI() {
        system = new WasteManagementSystem();
        createGUI();
    }

    private void createGUI() {
        mainFrame = new JFrame("Smart Waste Management System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(800, 600);
        mainFrame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create different panels
        mainPanel.add(createMainMenuPanel(), "MainMenu");
        mainPanel.add(createResidentPanel(), "Resident");
        mainPanel.add(createAdminPanel(), "Admin");
        mainPanel.add(createViewRequestsPanel(false), "AllRequests");
        mainPanel.add(createViewRequestsPanel(true), "PendingRequests");
        mainPanel.add(createCompleteRequestPanel(), "CompleteRequest");

        mainFrame.add(mainPanel);
        mainFrame.setVisible(true);
    }

    private JPanel createMainMenuPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("Smart Waste Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        JButton residentButton = new JButton("Resident - Report Garbage Collection");
        residentButton.addActionListener(e -> cardLayout.show(mainPanel, "Resident"));
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(residentButton, gbc);

        JButton adminButton = new JButton("Admin - View All Requests");
        adminButton.addActionListener(e -> {
            refreshRequestsTable(false);
            cardLayout.show(mainPanel, "AllRequests");
        });
        gbc.gridy = 2;
        panel.add(adminButton, gbc);

        JButton pendingButton = new JButton("Admin - View Pending Requests");
        pendingButton.addActionListener(e -> {
            refreshRequestsTable(true);
            cardLayout.show(mainPanel, "PendingRequests");
        });
        gbc.gridy = 3;
        panel.add(pendingButton, gbc);

        JButton completeButton = new JButton("Admin - Complete Request");
        completeButton.addActionListener(e -> cardLayout.show(mainPanel, "CompleteRequest"));
        gbc.gridy = 4;
        panel.add(completeButton, gbc);

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));
        gbc.gridy = 5;
        panel.add(exitButton, gbc);

        return panel;
    }

    private JPanel createResidentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Report Garbage Collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Name:"), gbc);

        JTextField nameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Address:"), gbc);

        JTextField addressField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(addressField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Waste Type:"), gbc);

        String[] wasteTypes = {"Regular", "Recyclable", "Hazardous"};
        JComboBox<String> typeCombo = new JComboBox<>(wasteTypes);
        gbc.gridx = 1;
        panel.add(typeCombo, gbc);

        JButton submitButton = new JButton("Submit Request");
        submitButton.addActionListener(e -> {
            if (nameField.getText().isEmpty() || addressField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(panel, 
                    "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            system.createRequest(nameField.getText(), addressField.getText(), 
                (String) typeCombo.getSelectedItem());
            nameField.setText("");
            addressField.setText("");
        });
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(submitButton, gbc);

        JButton backButton = new JButton("Back to Main Menu");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        gbc.gridy = 5;
        panel.add(backButton, gbc);

        return panel;
    }

    private JPanel createAdminPanel() {
        // Not used directly, replaced by specific admin panels
        return new JPanel();
    }

    private JPanel createViewRequestsPanel(boolean pendingOnly) {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columnNames = {"ID", "Resident", "Address", "Type", "Status", "Worker", "Timestamp"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        List<WasteRequest> requests = pendingOnly ? system.getPendingRequests() : system.getAllRequests();
        for (WasteRequest request : requests) {
            model.addRow(new Object[]{
                request.getRequestId(),
                request.getResidentName(),
                request.getAddress(),
                request.getRequestType(),
                request.getStatus(),
                request.getAssignedWorker(),
                request.getTimestamp()
            });
        }

        panel.add(scrollPane, BorderLayout.CENTER);

        JButton backButton = new JButton("Back to Main Menu");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        panel.add(backButton, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshRequestsTable(boolean pendingOnly) {
        JPanel currentPanel = pendingOnly ? 
            (JPanel) mainPanel.getComponent(4) : (JPanel) mainPanel.getComponent(3);
        JScrollPane scrollPane = (JScrollPane) currentPanel.getComponent(0);
        JTable table = (JTable) scrollPane.getViewport().getView();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        
        model.setRowCount(0); // Clear existing data
        
        List<WasteRequest> requests = pendingOnly ? system.getPendingRequests() : system.getAllRequests();
        for (WasteRequest request : requests) {
            model.addRow(new Object[]{
                request.getRequestId(),
                request.getResidentName(),
                request.getAddress(),
                request.getRequestType(),
                request.getStatus(),
                request.getAssignedWorker(),
                request.getTimestamp()
            });
        }
    }

    private JPanel createCompleteRequestPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel titleLabel = new JLabel("Complete Request");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        panel.add(new JLabel("Request ID:"), gbc);

        JTextField idField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        JButton completeButton = new JButton("Mark as Completed");
        completeButton.addActionListener(e -> {
            if (idField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(panel, 
                    "Please enter a request ID", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            system.completeRequest(idField.getText().trim());
            idField.setText("");
        });
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(completeButton, gbc);

        JButton backButton = new JButton("Back to Main Menu");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "MainMenu"));
        gbc.gridy = 3;
        panel.add(backButton, gbc);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WasteManagementGUI());
    }
}