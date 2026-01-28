
package financeapp.protocol;

import java.io.Serializable;

public class Response implements Serializable {
    public boolean success;
    public Object data;
    public String message;

    public Response(boolean success, Object data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }
}
