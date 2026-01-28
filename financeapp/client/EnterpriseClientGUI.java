
package financeapp.client;

import financeapp.protocol.Request;
import financeapp.protocol.Response;

import javax.swing.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class EnterpriseClientGUI extends JFrame {

    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String token;
    private JTextArea area = new JTextArea(15, 40);

    public EnterpriseClientGUI() throws Exception {

        Socket socket = new Socket("localhost", 5000);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());

        JButton loginBtn = new JButton("Autentificare");
        JButton addBtn = new JButton("Trimite Factura");
        JButton listBtn = new JButton("Listeaza Facturi");

        loginBtn.addActionListener(e -> login());
        addBtn.addActionListener(e -> addInvoice());
        listBtn.addActionListener(e -> listInvoices());

        JPanel panel = new JPanel();
        panel.add(loginBtn);
        panel.add(addBtn);
        panel.add(listBtn);

        add(panel, "North");
        add(new JScrollPane(area), "Center");

        setTitle("Finance Client");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void login() {
        try {
            JTextField usernameField = new JTextField();
            JPasswordField passwordField = new JPasswordField();

            Object[] message = {
                    "Username:", usernameField,
                    "Parola:", passwordField
            };

            int option = JOptionPane.showConfirmDialog(
                    this,
                    message,
                    "Autentificare",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option == JOptionPane.OK_OPTION) {

                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                out.writeObject(new Request("LOGIN",
                        new String[]{username, password},
                        null));

                Response response = (Response) in.readObject();

                if (response.success) {
                    token = (String) response.data;
                    area.append("Autentificare reusita.\n");
                } else {
                    area.append("Eroare login: " + response.message + "\n");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            area.append("Eroare conexiune server.\n");
        }
    }


    private void addInvoice() {

        if (token == null) {
            area.append("Trebuie sa va autentificati mai intai.\n");
            return;
        }

        try {
            JTextField clientField = new JTextField();
            JTextField amountField = new JTextField();
            JTextField cuiField = new JTextField();

            Object[] message = {
                    "Nume client:", clientField,
                    "Cui:", cuiField,
                    "Suma:", amountField
            };

            int option = JOptionPane.showConfirmDialog(
                    this,
                    message,
                    "Adauga Factura",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option == JOptionPane.OK_OPTION) {

                String client = clientField.getText().trim();
                String cuiText = cuiField.getText().trim();
                String amountText = amountField.getText().trim();

                if (client.isEmpty() || cuiText.isEmpty() || amountText.isEmpty()) {
                    area.append("Campuri incomplete.\n");
                    return;
                }

                int cui;
                try {
                    cui = Integer.parseInt(cuiText);
                } catch (NumberFormatException ex) {
                    area.append("Cui-ul trebuie sa fie valid.\n");
                    return;
                }

                double amount;
                try {
                    amount = Double.parseDouble(amountText);
                } catch (NumberFormatException ex1) {
                    area.append("Suma trebuie sa fie numar valid.\n");
                    return;
                }

                out.writeObject(new Request(
                        "ADD_INVOICE",
                        new String[]{client, String.valueOf(amount), String.valueOf(cui),},
                        token
                ));

                Response response = (Response) in.readObject();
                area.append(response.message + "\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
            area.append("Eroare comunicare cu serverul.\n");
        }
    }


    private void listInvoices() {
        try {
            out.writeObject(new Request("LIST_INVOICES", null, token));
            Response response = (Response) in.readObject();
            if (response.success) {
                List<?> list = (List<?>) response.data;
                area.append("Facturi:\n");
                for (Object o : list)
                    area.append(o.toString() + "\n");
            } else {
                area.append(response.message + "\n");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void main(String[] args) throws Exception {
        new EnterpriseClientGUI();
    }
}
