package impserver;

import java.util.Arrays;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

import impserver.JobHandler.ConInput;
import impserver.JobHandler.JobResponseCode;
import impserver.JobHandler.SubmitJobRequest;
import impserver.JobHandler.SubmitJobResponse;
import impserver.RunJobServiceGrpc.RunJobServiceBlockingStub;
import io.grpc.Channel;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;


public class RunJobClient {
    private final RunJobServiceBlockingStub blockingStub;

    public RunJobClient(Channel channel) {
        blockingStub = RunJobServiceGrpc.newBlockingStub(channel); 
    }

    public void submitJob(SubmitJobRequest request) {     
        SubmitJobResponse response;
        try {
            response = blockingStub.runJob(request);
        } catch (StatusRuntimeException e) {
            e.printStackTrace();
            return;
        }
        if (response.getResponseCode() != JobResponseCode.SUCCESS) {
            System.err.println("Error: " + response.getMessage());
        } else {
            System.out.println("Job ran successfully.");
        }
    }

    public void submitJob(String[] args) {

        if (args.length < 2) {
            System.err.println("Invalid number of args.");
            return;
        }

        // Parse args
        // args: -s source -d destination -fde field -rde record -ode open -cde close
        // args: -cin 1 2 3 4 ...
        try {
            Iterator<String> argIte = Arrays.stream(args).iterator();
            SubmitJobRequest.Builder builder = SubmitJobRequest.newBuilder();
            boolean skipFlag = false;
            String flag = "";
            while (argIte.hasNext()) {
                if (!skipFlag) {
                    flag = argIte.next();
                    skipFlag = false;
                }
                if (!flag.matches("^-.*")) {
                    System.err.println("Error: Expected argument flag, got " + flag + " instead.");
                    return;
                }
                switch (flag) {
                    case "-cin":
                        ConInput.Builder cinBuilder = ConInput.newBuilder();
                        while (argIte.hasNext()) {
                            String token = argIte.next();
                            if (token.matches("^-.*")) {
                                flag = token;
                                skipFlag = true;
                                break;
                            } else {
                                cinBuilder.addValues(Integer.parseInt(token));
                            }
                        }
                        builder.setCinput(cinBuilder);
                        break;
                    case "-s":
                        builder.setSource(argIte.next());
                        break;
                    case "-d":
                        builder.setDestination(argIte.next());
                        break;
                    case "-fde":
                        builder.setFieldDelim(argIte.next());
                        break;
                    case "-rde":
                        builder.setRecordDelim(argIte.next());
                        break;
                    case "-ode":
                        builder.setOpenDelim(argIte.next());
                        break;
                    case "-cde":
                        builder.setCloseDelim(argIte.next());
                        break;
                    default:
                        break;
                }
            }

            submitJob(builder.build());

        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

    }

    public static void main(String[] args) throws Exception {
        String target = "localhost:50051"; 

        ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create())
                .build();
        try {
            RunJobClient client = new RunJobClient(channel);
            client.submitJob(args);
        } finally {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}