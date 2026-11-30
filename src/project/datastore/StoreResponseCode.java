package project.datastore;

public enum StoreResponseCode {
    
    SUCCESS(true),
    FAILURE(false),
    LOCATION_NOT_FOUND(false),
    MISSING_PARAMETER_OR_INFO(false),
    INCOMPATIBLE_DATA_LOCATION(false);

    public final boolean successful;

    private StoreResponseCode(boolean successful) {
        this.successful = successful;
    }

}
