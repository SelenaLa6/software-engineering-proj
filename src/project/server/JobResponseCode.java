package project.server;

public enum JobResponseCode {
    
    SUCCESS(true),
    FAILURE(false),
    MISSING_PARAMETER_OR_INFO(false);

    public final boolean successful;

    private JobResponseCode(boolean successful) {
        this.successful = successful;
    }

}
