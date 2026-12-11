package impserver;

import project.datastore.DataStoreApi;
import project.datastore.LoadDataResponse;
import project.datastore.StoreDataResponse;
import project.server.JobHandlerApi;
import project.server.JobResponseCode;
import project.server.SubmitJobRequest;
import project.server.SubmitJobResponse;
import project.server.computation.ComputationApi;
import project.server.computation.ComputeResponse;

public class JobHandlerMultiThread extends AbstractJobHandler implements JobHandlerApi{

    private static final int MAX_THREADS = 4;

    public JobHandlerMultiThread(DataStoreApi dataStore, ComputationApi computeEngine) {
        super(dataStore, computeEngine);
    }

    /*
    Only returns response code of SUCCESS if all steps of process were also successful.
    */
   @Override 
    public SubmitJobResponse runJob(SubmitJobRequest request) {

        try {

            // Returns a real SubmitJobResponse if request is invalid, otherwise null.
            // Hence, return the response only if it exists.
            SubmitJobResponse invalidResp = validateRequest(request);
            if (invalidResp != null) {
                return invalidResp;
            }

            LoadDataResponse loadResp = loadInputData(request.getSource());

            //  Check if data was loaded correctly
            if (!loadResp.getResponseCode().successful) {
                return new SubmitJobResponseImp(JobResponseCode.LOAD_FAILURE, loadResp.getMessage());
            }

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
            ComputeResponse computeResp = compute(loadResp.getData(), request.getDelimiters());
            

            // Check if computation occurred successfully
            if (!computeResp.getResponseCode().successful) {
                return new SubmitJobResponseImp(JobResponseCode.COMPUTE_FAILURE, computeResp.getMessage());
            }

            StoreDataResponse storeResp = storeOutputData(computeResp.getOutput(), request.getDestination());

            // Check if data was stored correctly
            if (!storeResp.getResponseCode().successful) {
                return new SubmitJobResponseImp(JobResponseCode.STORE_FAILURE, storeResp.getMessage());
            } else {
                return new SubmitJobResponseImp(JobResponseCode.SUCCESS);
            }
        
        } catch (Exception e) {

            return new SubmitJobResponseImp(JobResponseCode.FAILURE, e.getMessage());
        
        }

    }
    
}
