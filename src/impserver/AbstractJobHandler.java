package impserver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import impdatastore.LoadDataRequestImp;
import impdatastore.LoadDataResponseImp;
import impdatastore.StoreDataRequestImp;
import impdatastore.StoreDataResponseImp;
import impserver.impcompute.ComputeRequestImp;
import project.datastore.DataStoreApi;
import project.datastore.LoadDataRequest;
import project.datastore.LoadDataResponse;
import project.datastore.LoadResponseCode;
import project.datastore.StoreDataRequest;
import project.datastore.StoreDataResponse;
import project.datastore.StoreResponseCode;
import project.server.DataLocation;
import project.server.JobResponseCode;
import project.server.SubmitJobRequest;
import project.server.SubmitJobResponse;
import project.server.computation.ComputationApi;
import project.server.computation.ComputeRequest;
import project.server.computation.ComputeResponse;

public abstract class AbstractJobHandler {
    
    private DataStoreApi dataStore;
    private ComputationApi computeEngine;

    public AbstractJobHandler(DataStoreApi dataStore, ComputationApi computeEngine) {
        this.dataStore = dataStore;
        this.computeEngine = computeEngine;
    }

    // null means request is valid; returning a response indicates invalid request
    protected SubmitJobResponse validateRequest(SubmitJobRequest request) {
        if (dataStore == null) {
            return new SubmitJobResponseImp(JobResponseCode.MISSING_API, "Missing data store API");
        } else if (computeEngine == null) {
            return new SubmitJobResponseImp(JobResponseCode.MISSING_API, "Missing compute engine API");
        }

        if (request == null) {
            return new SubmitJobResponseImp(JobResponseCode.MISSING_PARAMETER_OR_INFO, "Missing request");
        } else if (request.getSource() == null) {
            return new SubmitJobResponseImp(JobResponseCode.MISSING_PARAMETER_OR_INFO, "Missing input source");
        } else if (request.getDestination() == null) {
            return new SubmitJobResponseImp(JobResponseCode.MISSING_PARAMETER_OR_INFO, "Missing output destination");
        } else if (request.getDelimiters() == null) {
            return new SubmitJobResponseImp(JobResponseCode.MISSING_PARAMETER_OR_INFO, "Missing delimiters");
        }

        return null;
    }

    protected LoadDataResponse loadInputData(DataLocation location) {
        if (location instanceof StringList) {
            Collection<Integer> data = new ArrayList<>();
            for (String item : ((StringList) location).readValues()) {
                data.add(Integer.parseInt(item));
            }
            return new LoadDataResponseImp(data, LoadResponseCode.SUCCESS);
        }
        LoadDataRequest loadReq = new LoadDataRequestImp(location);
        return dataStore.load(loadReq);
    }

    protected ComputeResponse compute(Collection<Integer> input, List<String> delims) {
        ComputeRequest computeReq = new ComputeRequestImp(
            input,
            getDelimSafely(delims, 0),
            getDelimSafely(delims, 1),
            getDelimSafely(delims, 2),
            getDelimSafely(delims, 3)
        );
        return computeEngine.compute(computeReq);
    }

    private String getDelimSafely(List<String> delims, int i) {
        if (i < delims.size()) {
            return delims.get(i);
        } else {
            return null;
        }
    }

    protected StoreDataResponse storeOutputData(Collection<String> output, DataLocation location) {
        if (location instanceof StringList) {
            ((StringList) location).writeValues(output);
            return new StoreDataResponseImp(StoreResponseCode.SUCCESS);
        }
        StoreDataRequest storeReq = new StoreDataRequestImp(location, output);
        return dataStore.store(storeReq);
    }

    public abstract SubmitJobResponse runJob(SubmitJobRequest request);

}
