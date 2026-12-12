package impserver;

import impdatastore.LoadDataResponseImp;
import impdatastore.LoadDataServiceGrpc;
import impdatastore.DataStore.LoadFileDataRequest;
import impdatastore.DataStore.LoadFileDataResponse;
import impdatastore.LoadDataServiceGrpc.LoadDataServiceBlockingStub;
import io.grpc.Channel;
import io.grpc.StatusRuntimeException;

import project.datastore.LoadDataResponse;
import project.datastore.LoadResponseCode;

public class LoadDataClient { 
    private final LoadDataServiceBlockingStub blockingStub; 

    public LoadDataClient(Channel channel) {
        blockingStub = LoadDataServiceGrpc.newBlockingStub(channel);  
    }

    public LoadDataResponse loadData(String filename) {        

        LoadFileDataRequest protoReq = LoadFileDataRequest.newBuilder()
            .setFilename(filename)
            .build();

        LoadFileDataResponse protoResp;

        try {
            protoResp = blockingStub.loadData(protoReq);
            
            LoadResponseCode responseCode;
            switch (protoResp.getResponseCode()) {
                case LOAD_SUCCESS:
                    responseCode = LoadResponseCode.SUCCESS;
                    break;
                case LOAD_FAILURE:
                    responseCode = LoadResponseCode.FAILURE;
                    break;
                case LOAD_INCOMPATIBLE_DATA_LOCATION:
                    responseCode = LoadResponseCode.INCOMPATIBLE_DATA_LOCATION;
                    break;
                case LOAD_LOCATION_NOT_FOUND:
                    responseCode = LoadResponseCode.LOCATION_NOT_FOUND;
                    break;
                case LOAD_MISSING_PARAMETER_OR_INFO:
                    responseCode = LoadResponseCode.MISSING_PARAMETER_OR_INFO;
                    break;
                case LOAD_UNKNOWN:
                    responseCode = LoadResponseCode.FAILURE;
                    break;
                default:
                    responseCode = LoadResponseCode.FAILURE;
                    break;
                
            }

            return new LoadDataResponseImp(protoResp.getDataList(), responseCode, protoResp.getMessage());

        } catch (StatusRuntimeException e) {
            return new LoadDataResponseImp(null, LoadResponseCode.FAILURE, e.getMessage());
        }
    }
}
