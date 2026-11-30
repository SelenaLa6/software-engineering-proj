package impserver.impcompute;
import java.util.Collection;

import project.server.computation.ComputeResponse;
import project.server.computation.ComputeResponseCode;

public class ComputeResponseImp implements ComputeResponse {

    private Collection<String> output;
    private ComputeResponseCode responseCode;
    private String message;

    public ComputeResponseImp(Collection<String> output, ComputeResponseCode responseCode, String message) {
        this.output = output;
        this.responseCode = responseCode;
        this.message = message;
    }

     public ComputeResponseImp(Collection<String> output, ComputeResponseCode responseCode) {
        this(output, responseCode, "");
    }

    @Override
    public ComputeResponseCode getResponseCode() {
        return responseCode;
    }

    @Override
    public Collection<String> getOutput() {
        return output;
    }

    public String getMessage() {
        return message;
    }

}
