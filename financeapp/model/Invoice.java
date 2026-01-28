
package financeapp.model;

import java.io.Serializable;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String clientName;
    private double amount;
    private int cui;

    public Invoice(int id, String clientName, double amount,int cui) {
        this.id = id;
        this.clientName = clientName;
        this.amount = amount;
        this.cui = cui;
    }

    public int getId() { return id; }
    public String getClientName() { return clientName; }
    public double getAmount() { return amount; }
    public int getCui() { return cui; }

    @Override
    public String toString() {
        return "Invoice{id=" + id + ", client='" + clientName +", CUI=" +cui + "', amount=" + amount + "}";
    }
}
