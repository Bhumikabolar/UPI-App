import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Interface
interface UPIPayment {
    boolean verifyUPI(String upiID);
    boolean transferAmount(double amount);
    String generateReceipt();
}

// Custom Exception
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}

// Implementation Class
class UPITransaction implements UPIPayment {

    private String senderName;
    private String senderUPI;
    private String receiverUPI;
    private double balance;
    private double amountTransferred;

    public UPITransaction(String senderName, String senderUPI, double balance) {
        this.senderName = senderName;
        this.senderUPI = senderUPI;
        this.balance = balance;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public boolean verifyUPI(String upiID) {
        if (upiID != null && upiID.contains("@")) {
            receiverUPI = upiID;
            return true;
        }
        return false;
    }

    @Override
    public boolean transferAmount(double amount) {
        try {
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be > 0");
            }
            if (amount > balance) {
                throw new InsufficientBalanceException("Insufficient Balance");
            }

            balance -= amount;
            amountTransferred = amount;
            return true;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    @Override
    public String generateReceipt() {
        return "----- TRANSACTION RECEIPT -----\n"
                + "Sender Name   : " + senderName + "\n"
                + "Sender UPI    : " + senderUPI + "\n"
                + "Receiver UPI  : " + receiverUPI + "\n"
                + "Amount Sent   : ₹" + amountTransferred + "\n"
                + "Balance Left  : ₹" + balance + "\n"
                + "Status        : SUCCESS\n"
                + "-------------------------------";
    }
}

// GUI Class
public class UPIAppUI {

    public static void main(String[] args) {

        JFrame frame = new JFrame("UPI Payment System");
        frame.setSize(400, 400);
        frame.setLayout(new GridLayout(8, 2, 5, 5));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Fields
        JTextField nameField = new JTextField();
        JTextField senderUPIField = new JTextField();
        JTextField balanceField = new JTextField();
        JTextField receiverUPIField = new JTextField();
        JTextField amountField = new JTextField();

        JTextArea outputArea = new JTextArea();
        outputArea.setEditable(false);

        JButton processBtn = new JButton("Transfer");

        // Add components
        frame.add(new JLabel("Sender Name:"));
        frame.add(nameField);

        frame.add(new JLabel("Sender UPI:"));
        frame.add(senderUPIField);

        frame.add(new JLabel("Initial Balance:"));
        frame.add(balanceField);

        frame.add(new JLabel("Receiver UPI:"));
        frame.add(receiverUPIField);

        frame.add(new JLabel("Amount:"));
        frame.add(amountField);

        frame.add(processBtn);
        frame.add(new JLabel(""));

        frame.add(new JLabel("Output:"));
        frame.add(new JScrollPane(outputArea));

        // Button Action
        processBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = nameField.getText();
                    String senderUPI = senderUPIField.getText();
                    double balance = Double.parseDouble(balanceField.getText());
                    String receiverUPI = receiverUPIField.getText();
                    double amount = Double.parseDouble(amountField.getText());

                    UPITransaction txn = new UPITransaction(name, senderUPI, balance);

                    if (!txn.verifyUPI(receiverUPI)) {
                        JOptionPane.showMessageDialog(frame, "Invalid Receiver UPI!");
                        return;
                    }

                    if (txn.transferAmount(amount)) {
                        outputArea.setText(txn.generateReceipt());
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Enter valid numeric values!");
                }
            }
        });

        frame.setVisible(true);
    }
}