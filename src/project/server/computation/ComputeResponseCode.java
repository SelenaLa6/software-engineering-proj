package project.server.computation;

public enum ComputeResponseCode {
    
    SUCCESS(true),
    FAILURE(false),
    MISSING_PARAMETER_OR_INFO(false),
    MISSING_DELIMITER(false),
    ILLEGAL_INPUT(false);

    public final boolean successful;

    private ComputeResponseCode(boolean successful) {
        this.successful = successful;
    }

}
