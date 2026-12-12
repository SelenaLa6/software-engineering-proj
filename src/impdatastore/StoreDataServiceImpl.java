package impdatastore;

import java.util.ArrayList;
import java.util.Collection;

import impdatastore.DataStore.StoreFileDataRequest;
import impdatastore.DataStore.StoreFileDataResponse;
import impdatastore.DataStore.StoreResponseCode;
import impdatastore.StoreDataServiceGrpc.StoreDataServiceImplBase;
import impserver.FileLocation;
import io.grpc.stub.StreamObserver;
import project.datastore.StoreDataRequest;
import project.datastore.StoreDataResponse;
import project.server.DataLocation;

public class StoreDataServiceImpl extends StoreDataServiceImplBase{
    
    @Override
    public void storeData(StoreFileDataRequest request, StreamObserver<StoreFileDataResponse> responseObserver) {
        
        StoreDataRequest parsedReq = parseFromProto(request);

        StoreDataResponse serverResp = new DataStoreImp().store(parsedReq);

        // Parse response code
        StoreResponseCode responseCode;
        switch (serverResp.getResponseCode()) {
            case SUCCESS:
                responseCode = StoreResponseCode.STORE_SUCCESS;
                break;
            case FAILURE:
                responseCode = StoreResponseCode.STORE_FAILURE;
                break;
            case LOCATION_NOT_FOUND:
                responseCode = StoreResponseCode.STORE_LOCATION_NOT_FOUND;
                break;
            case MISSING_PARAMETER_OR_INFO:
                responseCode = StoreResponseCode.STORE_MISSING_PARAMETER_OR_INFO;
                break;
            case INCOMPATIBLE_DATA_LOCATION:
                responseCode = StoreResponseCode.STORE_INCOMPATIBLE_DATA_LOCATION;
                break;
            default:
                responseCode = StoreResponseCode.STORE_UNKNOWN;
                break;
        }

        StoreFileDataResponse response = StoreFileDataResponse.newBuilder()
            .setResponseCode(responseCode)
            .setMessage(serverResp.getMessage())
            .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
        
    }

    private StoreDataRequest parseFromProto(StoreFileDataRequest request) {

        DataLocation location;
        Collection<String> dataToWrite = new ArrayList<>();

        // Parse location
        location = new FileLocation(request.getFilename());

        // Parse data
        dataToWrite.addAll(request.getDataList());

        return new StoreDataRequestImp(location, dataToWrite);

    }

}
