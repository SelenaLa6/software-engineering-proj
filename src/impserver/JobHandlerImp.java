package impserver;
import project.server.JobHandlerApi;
import project.server.JobResponseCode;
import project.server.SubmitJobRequest;
import project.server.SubmitJobResponse;

import java.util.Collection;
import java.util.List;

import impdatastore.LoadDataRequestImp;
import impdatastore.StoreDataRequestImp;
import impserver.impcompute.ComputeRequestImp;
import project.datastore.DataStoreApi;
import project.datastore.LoadDataRequest;
import project.datastore.LoadDataResponse;
import project.datastore.StoreDataRequest;
import project.datastore.StoreDataResponse;
import project.server.computation.ComputationApi;
import project.server.computation.ComputeRequest;
import project.server.computation.ComputeResponse;

public class JobHandlerImp implements JobHandlerApi {
    
    private DataStoreApi dataStore;
    private ComputationApi computeEngine;

    public JobHandlerImp(DataStoreApi dataStore, ComputationApi computeEngine) {
        this.dataStore = dataStore;
        this.computeEngine = computeEngine;
    }

    /*
    Only returns response code of SUCCESS if all steps of process were also successful.
    No response codes with more info yet, like if file didn't exist.
    */
    public SubmitJobResponse runJob(SubmitJobRequest request) {

        try {

            if (request == null ||
                request.getSource() == null ||
                request.getDestination() == null ||
                request.getDelimiters() == null
            ) {
                return new SubmitJobResponseImp(JobResponseCode.MISSING_PARAMETER_OR_INFO);
            }

            // Ask DataStore to load
            LoadDataRequest loadReq = new LoadDataRequestImp(request.getSource());
            LoadDataResponse loadResp = dataStore.load(loadReq);

            //  Check if data was loaded correctly
            if (!loadResp.getResponseCode().successful) {
                return new SubmitJobResponseImp(JobResponseCode.LOAD_FAILURE);
            }
            
            // If successfully loaded, try to pass to ComputeEngine
            List<String> delims = request.getDelimiters();

            /*
            Delimiters in List format must be in this order:
            0 - Field
            1 - Record
            2 - Open block
            3 - Close block
            Missing delimiters are treated as null.
            null delimiter is effectively an empty string.
            May want to change how delimiters are handled in SubmitJobRequest.
            */
            ComputeRequest computeReq = new ComputeRequestImp(
                loadResp.getData(),
                getDelimSafely(delims, 0),
                getDelimSafely(delims, 1),
                getDelimSafely(delims, 2),
                getDelimSafely(delims, 3)
            );

            ComputeResponse computeResp = computeEngine.compute(computeReq);

            // Check if computation occurred successfully
            if (!computeResp.getResponseCode().successful) {
                return new SubmitJobResponseImp(JobResponseCode.COMPUTE_FAILURE);
            }

            // If successfully computed, ask DataStore to store
            Collection<String> output = computeResp.getOutput();

            StoreDataRequest storeReq = new StoreDataRequestImp(
                request.getDestination(),
                output);

            StoreDataResponse storeResp = dataStore.store(storeReq);

            // Check if data was stored correctly
            if (!storeResp.getResponseCode().successful) {
                return new SubmitJobResponseImp(JobResponseCode.STORE_FAILURE);
            } else {
                return new SubmitJobResponseImp(JobResponseCode.SUCCESS);
            }
        
        } catch (Exception e) {

            return new SubmitJobResponseImp(JobResponseCode.FAILURE);
        
        }

    }

    /*
    Used to prevent IndexOutOfBoundsException when accessing delimiters
    from a List in order to construct a ComputeRequest.
    null is interpreted as a missing delimiter.
    */
    private String getDelimSafely(List<String> delims, int i) {

        if (i < delims.size()) {
            return delims.get(i);
        } else {
            return null;
        }

    }

}
