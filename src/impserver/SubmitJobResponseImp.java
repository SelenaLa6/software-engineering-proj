package impserver;
import project.server.JobResponseCode;
import project.server.SubmitJobResponse;

public class SubmitJobResponseImp implements SubmitJobResponse{

    private JobResponseCode responseCode;
    private String message;

    public SubmitJobResponseImp(JobResponseCode responseCode, String message) {
        this.responseCode = responseCode;
        this.message = message;
    }

    public SubmitJobResponseImp(JobResponseCode responseCode) {
        this(responseCode, "");
    }

    @Override
    public JobResponseCode getResponseCode() {
        return responseCode;
    }

    public String getMessage() {
        return message;
    }
    
}
