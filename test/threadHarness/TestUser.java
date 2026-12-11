package threadHarness;

import java.io.File;
import java.util.List;

import impserver.FileLocation;
import impserver.SubmitJobRequestImp;
import project.server.JobHandlerApi;
import project.server.SubmitJobRequest;


public class TestUser {
	
	private final JobHandlerApi coordinator;

	public TestUser(JobHandlerApi coordinator) {
		this.coordinator = coordinator;
	}

	public void run(String outputPath) {
		char delimiter = ';';
		String inputPath = "test" + File.separatorChar + "testInputFile.test";
		
		SubmitJobRequest req = new SubmitJobRequestImp(
			new FileLocation(inputPath),
			new FileLocation(outputPath),
			List.of(delimiter+"", "\n")
		);
		coordinator.runJob(req);
	}

}
