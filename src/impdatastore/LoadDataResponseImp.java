package impdatastore;
import java.util.Collection;

import project.datastore.LoadDataResponse;
import project.datastore.LoadResponseCode;

public class LoadDataResponseImp implements LoadDataResponse {

    private Collection<Integer> data;
    private LoadResponseCode responseCode;
    private String message;

    public LoadDataResponseImp(Collection<Integer> data, LoadResponseCode responseCode, String message) {
        this.data = data;
        this.responseCode = responseCode;
        this.message = message;
    }
    
    public LoadDataResponseImp(Collection<Integer> data, LoadResponseCode responseCode) {
        this(data, responseCode, "");
    }

    @Override
    public LoadResponseCode getResponseCode() {
        return responseCode;
    }

    @Override
    public Collection<Integer> getData() {
        return data;
    }
    
    public String getMessage() {
        return message;
    }

}
