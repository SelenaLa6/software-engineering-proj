package impdatastore;
import project.datastore.StoreDataResponse;
import project.datastore.StoreResponseCode;

public class StoreDataResponseImp implements StoreDataResponse {

    private StoreResponseCode responseCode;
    private String message;

    public StoreDataResponseImp(StoreResponseCode responseCode, String message) {
        this.responseCode = responseCode;
        this.message= message;
    }

    public StoreDataResponseImp(StoreResponseCode responseCode) {
        this(responseCode, "");
    }

    @Override
    public StoreResponseCode getResponseCode() {
        return responseCode;
    }

    public String getMessage() {
        return message;
    }
    
}
