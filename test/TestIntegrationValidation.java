import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import impdatastore.DataStoreImp;
import impserver.FileLocation;
import impserver.JobHandlerImp;
import impserver.SubmitJobRequestImp;
import impserver.impcompute.ComputeEngineImp;
import project.datastore.DataStoreApi;
import project.server.JobHandlerApi;
import project.server.JobResponseCode;
import project.server.SubmitJobRequest;
import project.server.SubmitJobResponse;
import project.server.computation.ComputationApi;

public class TestIntegrationValidation {
    
    JobHandlerApi jobHandler;

    @BeforeEach 
    public void setup() {

        DataStoreApi dataStore = new DataStoreImp();
        ComputationApi computeEngine = new ComputeEngineImp();

        jobHandler = new JobHandlerImp(dataStore, computeEngine);

    }

    @Test 
    public void nonexistentSourceFileTest() {

        FileLocation source = new FileLocation("fake-source.txt");
        FileLocation destination = new FileLocation("fake-destination.txt");

        SubmitJobRequest request = new SubmitJobRequestImp(source, destination);

        SubmitJobResponse response = assertDoesNotThrow(() -> jobHandler.runJob(request));
        assertEquals(JobResponseCode.LOAD_FAILURE, response.getResponseCode());
        assertEquals("Specified location does not exist", response.getMessage());

    }

    @Test 
    public void zeroInputTest() throws IOException {

        String sourceFilename = "test-source.txt";
        File sourceFile = new File(sourceFilename);
        sourceFile.createNewFile();
        sourceFile.deleteOnExit();

        // Initialize the load file with some input data
        FileWriter fl = new FileWriter(sourceFile);
        fl.write("1 0 3");
        fl.close();

        String destFilename = "test-dest.txt";
        File destFile = new File(destFilename);
        destFile.createNewFile();
        destFile.deleteOnExit();

        FileLocation sourceLocation = new FileLocation(sourceFilename);
        FileLocation destLocation = new FileLocation(destFilename);

        SubmitJobRequest request = new SubmitJobRequestImp(sourceLocation, destLocation);

        SubmitJobResponse response = assertDoesNotThrow(() -> jobHandler.runJob(request));
        assertEquals(JobResponseCode.COMPUTE_FAILURE, response.getResponseCode());
        assertEquals("Argument must be a positive integer", response.getMessage());

    }

}
