
package financeapp.protocol;

import java.io.Serializable;

public class Request implements Serializable {
    public String action;
    public Object payload;
    public String token;

    public Request(String action, Object payload, String token) {
        this.action = action;
        this.payload = payload;
        this.token = token;
    }
}
