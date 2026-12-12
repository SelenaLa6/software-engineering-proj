package impserver;

import java.util.Collection;

import impdatastore.StoreDataResponseImp;
import impdatastore.StoreDataServiceGrpc;
import impdatastore.DataStore.StoreFileDataRequest;
import impdatastore.DataStore.StoreFileDataResponse;
import impdatastore.StoreDataServiceGrpc.StoreDataServiceBlockingStub;
import io.grpc.Channel;
import io.grpc.StatusRuntimeException;

import project.datastore.StoreDataResponse;

public class StoreDataClient { 
    private final StoreDataServiceBlockingStub blockingStub; 

    public StoreDataClient(Channel channel) {
        blockingStub = StoreDataServiceGrpc.newBlockingStub(channel);  
    }

    public StoreDataResponse storeData(String filename, Collection<String> data) {        

        StoreFileDataRequest protoReq = StoreFileDataRequest.newBuilder()
            .setFilename(filename)
            .addAllData(data)
            .build();

        StoreFileDataResponse protoResp;

        try {
            protoResp = blockingStub.storeData(protoReq);
            
            project.datastore.StoreResponseCode responseCode;
            switch (protoResp.getResponseCode()) {
                case STORE_SUCCESS:
                    responseCode = project.datastore.StoreResponseCode.SUCCESS;
                    break;
                case STORE_FAILURE:
                    responseCode = project.datastore.StoreResponseCode.FAILURE;
                    break;
                case STORE_INCOMPATIBLE_DATA_LOCATION:
                    responseCode = project.datastore.StoreResponseCode.INCOMPATIBLE_DATA_LOCATION;
                    break;
                case STORE_LOCATION_NOT_FOUND:
                    responseCode = project.datastore.StoreResponseCode.LOCATION_NOT_FOUND;
                    break;
                case STORE_MISSING_PARAMETER_OR_INFO:
                    responseCode = project.datastore.StoreResponseCode.MISSING_PARAMETER_OR_INFO;
                    break;
                case STORE_UNKNOWN:
                    responseCode = project.datastore.StoreResponseCode.FAILURE;
                    break;
                default:
                    responseCode = project.datastore.StoreResponseCode.FAILURE;
                    break;
                
            }

            return new StoreDataResponseImp(responseCode, protoResp.getMessage());

        } catch (StatusRuntimeException e) {

            return new StoreDataResponseImp(project.datastore.StoreResponseCode.FAILURE, e.getMessage());
        }
    }
}
