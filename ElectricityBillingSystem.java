import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

class Customer implements Serializable {
    int id;
    String name;
    double units;

    Customer(int id, String name, double units) {
        this.id = id;
        this.name = name;
        this.units = units;
    }

    double calculateBill() {
        double amount = 0;
        if (units <= 100) amount = units * 5;
        else if (units <= 200) amount = 100 * 5 + (units - 100) * 7;
        else amount = 100 * 5 + 100 * 7 + (units - 200) * 10;
        return amount;
    }

    public String toString() {
        return id + " - " + name + " | Units: " + units + " | Bill: ₹" + calculateBill();
    }
}

public class ElectricityBillingSystem extends JFrame implements ActionListener {

    private JTextField txtId, txtName, txtUnits;
    private JTextArea displayArea;
    private JButton btnAdd, btnShowAll, btnClear;
    private HashMap<Integer, Customer> customers = new HashMap<>();

    private final String DATA_FILE = "customers.dat";

    public ElectricityBillingSystem() {
        setTitle("Smart Electricity Billing System");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        loadData();

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Customer"));

        inputPanel.add(new JLabel("Customer ID:"));
        txtId = new JTextField();
        inputPanel.add(txtId);

        inputPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        inputPanel.add(txtName);

        inputPanel.add(new JLabel("Units Consumed:"));
        txtUnits = new JTextField();
        inputPanel.add(txtUnits);

        btnAdd = new JButton("Add & Calculate Bill");
        btnAdd.addActionListener(this);
        inputPanel.add(btnAdd);

        btnClear = new JButton("Clear Fields");
        btnClear.addActionListener(this);
        inputPanel.add(btnClear);

        add(inputPanel, BorderLayout.NORTH);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(displayArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Customer Records"));
        add(scroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        btnShowAll = new JButton("Show All Customers");
        btnShowAll.addActionListener(this);
        bottomPanel.add(btnShowAll);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        switch (cmd) {
            case "Add & Calculate Bill":
                addCustomer();
                break;
            case "Show All Customers":
                showAllCustomers();
                break;
            case "Clear Fields":
                clearFields();
                break;
        }
    }

    private void addCustomer() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String name = txtName.getText().trim();
            double units = Double.parseDouble(txtUnits.getText().trim());

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty!");
                return;
            }

            if (customers.containsKey(id)) {
                JOptionPane.showMessageDialog(this, "Customer ID already exists!");
                return;
            }

            Customer c = new Customer(id, name, units);
            customers.put(id, c);
            saveData();

            JOptionPane.showMessageDialog(this, "Bill Calculated: ₹" + c.calculateBill());
            clearFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input! Please enter correct values.");
        }
    }

    private void showAllCustomers() {
        if (customers.isEmpty()) {
            displayArea.setText("No customer records found!");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== Customer Records ===\n");
        for (Customer c : customers.values()) {
            sb.append(c.toString()).append("\n");
        }
        displayArea.setText(sb.toString());
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtUnits.setText("");
    }

    private void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(customers);
        } catch (Exception e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void loadData() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            customers = (HashMap<Integer, Customer>) in.readObject();
        } catch (Exception e) {
            customers = new HashMap<>();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ElectricityBillingSystem().setVisible(true));
    }
}
