
package financeapp.repository;

import financeapp.model.Invoice;
import java.util.*;
import java.util.concurrent.Semaphore;

public class InvoiceRepository {

    private List<Invoice> invoices = new ArrayList<>();
    private int currentId = 1;
    private final Object monitor = new Object();
    private final Semaphore semaphore = new Semaphore(1);

    public void saveInvoice(String client, double amount, int cui) throws InterruptedException {
        semaphore.acquire();
        try {
            synchronized (monitor) {
                Invoice invoice = new Invoice(currentId++, client, amount, cui);
                invoices.add(invoice);
            }
        } finally {
            semaphore.release();
        }
    }

        public List<Invoice> getAllInvoices() {
            synchronized (monitor) {
                return new ArrayList<>(invoices);
            }
        }

    }

