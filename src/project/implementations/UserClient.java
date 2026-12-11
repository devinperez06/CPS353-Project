package project.implementations;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import network.Common;
import network.ComputeServiceGrpc;
import network.ComputeServiceOuterClass;

import java.io.File;

public class UserClient {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: UserClient <input file | comma-separated numbers> <output file> [delimiter]");
            System.exit(1);
        }

        ComputeServiceOuterClass.JobSubmissionRequest.Builder req = ComputeServiceOuterClass.JobSubmissionRequest.newBuilder();

        if (new File(args[0]).isFile()) {
            req.setInputSource(Common.InputSource.newBuilder().setFilePath(args[0]));
        }
        req.setOutputDestination(Common.OutputDestination.newBuilder().setFilePath(args[1]));
        if (args.length > 2 && !args[2].isEmpty()) {
            req.setDelimiters(Common.Delimiters.newBuilder().setChar(args[2]));
        }

        ManagedChannel channel = ManagedChannelBuilder
            .forAddress("localhost", 50051).usePlaintext().build();
        try {
            ComputeServiceGrpc.ComputeServiceBlockingStub stub = ComputeServiceGrpc.newBlockingStub(channel);
            ComputeServiceOuterClass.JobSubmissionResponse res = stub.submitJob(req.build());
            boolean ok = res.getResponseCode() == Common.ResponseCode.SUCCESS;
            System.out.println((ok ? "SUCCESS: " : "FAILED (" + res.getResponseCode() + "): ") + res.getResponse());
        } catch (StatusRuntimeException e) {
            System.err.println("Could not reach the compute engine: " + e.getStatus());
        } finally {
            channel.shutdownNow();
        }
    }
}