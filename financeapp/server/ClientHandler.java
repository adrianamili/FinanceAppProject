
package financeapp.server;

import financeapp.model.Invoice;
import financeapp.protocol.Request;
import financeapp.protocol.Response;
import financeapp.repository.InvoiceRepository;
import financeapp.security.AuthService;

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {

    private Socket socket;
    private InvoiceRepository repository;

    public ClientHandler(Socket socket, InvoiceRepository repository) {
        this.socket = socket;
        this.repository = repository;
    }

    @Override
    public void run() {
        try (
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
        ) {
            while (true) {
                Request request = (Request) in.readObject();

                switch (request.action) {
                    case "LOGIN":
                        String[] credentials = (String[]) request.payload;
                        String token = AuthService.login(credentials[0], credentials[1]);
                        if (token != null)
                            out.writeObject(new Response(true, token, "Login OK"));
                        else
                            out.writeObject(new Response(false, null, "Invalid credentials"));
                        break;

                    case "ADD_INVOICE":
                        if (!AuthService.validateToken(request.token)) {
                            out.writeObject(new Response(false, null, "Unauthorized"));
                            break;
                        }
                        String[] data = (String[]) request.payload;
                        repository.saveInvoice(data[0], Double.parseDouble(data[1]), Integer.parseInt(data[2]));
                        out.writeObject(new Response(true, null, "Invoice saved"));
                        break;

                    case "LIST_INVOICES":
                        if (!AuthService.validateToken(request.token)) {
                            out.writeObject(new Response(false, null, "Unauthorized"));
                            break;
                        }
                        List<Invoice> invoices = repository.getAllInvoices();
                        out.writeObject(new Response(true, invoices, "OK"));
                        break;
                }
            }
        } catch (Exception e) {
            System.out.println("Client disconnected.");
        }
    }
}
