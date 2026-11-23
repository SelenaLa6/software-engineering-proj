package project.datastore;

public enum LoadResponseCode {
    
    SUCCESS(true),
    FAILURE(false),
    LOCATION_NOT_FOUND(false);

    public final boolean successful;

    private LoadResponseCode(boolean successful) {
        this.successful = successful;
    }

}
