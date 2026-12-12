package impserver;

import impdatastore.DataStoreImp;
import impserver.JobHandler.JobResponseCode;
import impserver.JobHandler.SubmitJobRequest;
import impserver.JobHandler.SubmitJobResponse;
import impserver.RunJobServiceGrpc.RunJobServiceImplBase;
import impserver.impcompute.ComputeEngineImp;
import io.grpc.stub.StreamObserver;

public class RunJobServiceImpl extends RunJobServiceImplBase {

    @Override
    public void runJob(SubmitJobRequest request, StreamObserver<SubmitJobResponse> responseObserver) {

        project.server.SubmitJobRequest parsedReq = parseFromProto(request);

        project.server.SubmitJobResponse serverResp = new JobHandlerImp(new DataStoreImp(), new ComputeEngineImp()).runJob(parsedReq);

        JobResponseCode responseCode;
        switch (serverResp.getResponseCode()) {
            case SUCCESS:
                responseCode = JobResponseCode.SUCCESS;
                break;
            case FAILURE:
                responseCode = JobResponseCode.FAILURE;
                break;
            case MISSING_PARAMETER_OR_INFO:
                responseCode = JobResponseCode.MISSING_PARAMETER_OR_INFO;
                break;
            case LOAD_FAILURE:
                responseCode = JobResponseCode.LOAD_FAILURE;
                break;
            case COMPUTE_FAILURE:
                responseCode = JobResponseCode.COMPUTE_FAILURE;
                break;
            case STORE_FAILURE:
                responseCode = JobResponseCode.STORE_FAILURE;
                break;
            case MISSING_API:
                responseCode = JobResponseCode.MISSING_API;
                break;
            default:
                responseCode = JobResponseCode.UNKNOWN;
                break;
        }

        SubmitJobResponse response = SubmitJobResponse.newBuilder()
        .setResponseCode(responseCode)
        .setMessage(serverResp.getMessage())
        .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();

    }

    private project.server.SubmitJobRequest parseFromProto(SubmitJobRequest request) {
        // TODO: implement
        return null;
    }

}