
package financeapp.server;

import financeapp.repository.InvoiceRepository;
import java.net.ServerSocket;
import java.net.Socket;

public class EnterpriseServer {

    private static final int PORT = 5000;
    private static InvoiceRepository repository = new InvoiceRepository();

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started...");
        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(new ClientHandler(clientSocket, repository)).start();
        }
    }
}
