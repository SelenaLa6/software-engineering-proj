package impdatastore;

import impdatastore.DataStore.LoadFileDataRequest;
import impdatastore.DataStore.LoadFileDataResponse;
import impdatastore.DataStore.LoadResponseCode;
import impdatastore.LoadDataServiceGrpc.LoadDataServiceImplBase;
import impserver.FileLocation;
import io.grpc.stub.StreamObserver;
import project.datastore.LoadDataRequest;
import project.datastore.LoadDataResponse;
import project.server.DataLocation;

public class LoadDataServiceImpl extends LoadDataServiceImplBase{
    
    @Override
    public void loadData(LoadFileDataRequest request, StreamObserver<LoadFileDataResponse> responseObserver) {
        
        LoadDataRequest parsedReq = parseFromProto(request);

        LoadDataResponse serverResp = new DataStoreImp().load(parsedReq);

        LoadResponseCode responseCode;
        switch (serverResp.getResponseCode()) {
            case SUCCESS:
                responseCode = LoadResponseCode.LOAD_SUCCESS;
                break;
            case FAILURE:
                responseCode = LoadResponseCode.LOAD_FAILURE;
                break;
            case LOCATION_NOT_FOUND:
                responseCode = LoadResponseCode.LOAD_LOCATION_NOT_FOUND;
                break;
            case MISSING_PARAMETER_OR_INFO:
                responseCode = LoadResponseCode.LOAD_MISSING_PARAMETER_OR_INFO;
                break;
            case INCOMPATIBLE_DATA_LOCATION:
                responseCode = LoadResponseCode.LOAD_INCOMPATIBLE_DATA_LOCATION;
                break;
            default:
                responseCode = LoadResponseCode.LOAD_UNKNOWN;
                break;
        }

        LoadFileDataResponse response = LoadFileDataResponse.newBuilder()
            .addAllData(serverResp.getData())
            .setResponseCode(responseCode)
            .setMessage(serverResp.getMessage())
            .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();

    }

    private LoadDataRequest parseFromProto(LoadFileDataRequest request) {

        DataLocation location;

        // Parse location
        location = new FileLocation(request.getFilename());

        return new LoadDataRequestImp(location);

    }

}
