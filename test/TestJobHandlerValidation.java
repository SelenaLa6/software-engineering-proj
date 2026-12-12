import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.util.List;

import org.junit.jupiter.api.Test;

import impdatastore.DataStoreImp;
import impserver.JobHandlerImp;
import impserver.SubmitJobRequestImp;
import impserver.impcompute.ComputeEngineImp;
import project.server.DataLocation;
import project.server.JobHandlerApi;
import project.server.JobResponseCode;
import project.server.SubmitJobRequest;
import project.server.SubmitJobResponse;

public class TestJobHandlerValidation {

    @Test
    public void nullApiTest() {

        // Remove test on datastore for now due to new changes for networking calls.
        // It'd probably be better to have a field to explicitly state whether datastore is local or remote,
        // and then change behavior depending on that.

        // JobHandlerApi jobHandlerA = new JobHandlerImp(null, mock(ComputeEngineImp.class));
        
        // SubmitJobRequest requestA = mock(SubmitJobRequestImp.class);
        // SubmitJobResponse responseA = assertDoesNotThrow(() -> jobHandlerA.runJob(requestA));
        // assertEquals(JobResponseCode.MISSING_API, responseA.getResponseCode());

        JobHandlerApi jobHandlerB = new JobHandlerImp(mock(DataStoreImp.class), null);
        
        SubmitJobRequest requestB = mock(SubmitJobRequestImp.class);
        SubmitJobResponse responseB = assertDoesNotThrow(() -> jobHandlerB.runJob(requestB));
        assertEquals(JobResponseCode.MISSING_API, responseB.getResponseCode());

    }

    @SuppressWarnings("unchecked")
    @Test 
    public void missingRequestParametersTest() {

        JobHandlerApi jobHandler = new JobHandlerImp(
            mock(DataStoreImp.class),
            mock(ComputeEngineImp.class)
        );

        DataLocation mockSource = mock(DataLocation.class);
        DataLocation mockDestination = mock(DataLocation.class);
        List<String> mockDelimiters = mock(List.class);

        SubmitJobRequest requestA = new SubmitJobRequestImp(null, mockDestination, mockDelimiters);
        SubmitJobRequest requestB = new SubmitJobRequestImp(mockSource, null, mockDelimiters);
        SubmitJobRequest requestC = new SubmitJobRequestImp(mockSource, mockDestination, null);

        SubmitJobResponse responseNull = assertDoesNotThrow(() -> jobHandler.runJob(null));
        assertEquals(JobResponseCode.MISSING_PARAMETER_OR_INFO, responseNull.getResponseCode());

        SubmitJobResponse responseA = assertDoesNotThrow(() -> jobHandler.runJob(requestA));
        assertEquals(JobResponseCode.MISSING_PARAMETER_OR_INFO, responseA.getResponseCode());

        SubmitJobResponse responseB = assertDoesNotThrow(() -> jobHandler.runJob(requestB));
        assertEquals(JobResponseCode.MISSING_PARAMETER_OR_INFO, responseB.getResponseCode());
        
        SubmitJobResponse responseC = assertDoesNotThrow(() -> jobHandler.runJob(requestC));
        assertEquals(JobResponseCode.MISSING_PARAMETER_OR_INFO, responseC.getResponseCode());

    }

}