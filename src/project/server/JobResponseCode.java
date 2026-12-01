package project.server;

public enum JobResponseCode {
    
    SUCCESS(true),
    FAILURE(false),
    MISSING_PARAMETER_OR_INFO(false),
    LOAD_FAILURE(false),
    COMPUTE_FAILURE(false),
    STORE_FAILURE(false),
    MISSING_API(false);

    public final boolean successful;

    private JobResponseCode(boolean successful) {
        this.successful = successful;
    }

}
