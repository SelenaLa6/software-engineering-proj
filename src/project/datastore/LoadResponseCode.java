package project.datastore;

public enum LoadResponseCode {
    
    SUCCESS(true),
    FAILURE(false),
    LOCATION_NOT_FOUND(false),
    MISSING_PARAMETER_OR_INFO(false),
    INCOMPATIBLE_DATA_LOCATION(false);

    public final boolean successful;

    private LoadResponseCode(boolean successful) {
        this.successful = successful;
    }

}
