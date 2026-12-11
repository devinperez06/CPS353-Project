package project.implementations;

import io.grpc.stub.StreamObserver;
import network.Common;
import network.ComputeServiceGrpc;
import network.ComputeServiceOuterClass;
import project.ResponseCode;
import project.network.ComputeEngine;
import project.network.Delimiters;
import project.network.InputSource;
import project.network.JobSubmissionResponse;
import project.network.OutputDestination;

import java.nio.file.Path;

public class ComputeServiceImpl extends ComputeServiceGrpc.ComputeServiceImplBase {
    private final ComputeEngine computeEngine;

    public ComputeServiceImpl(ComputeEngine computeEngine) {
        this.computeEngine = computeEngine;
    }

    @Override
    public void submitJob(ComputeServiceOuterClass.JobSubmissionRequest req,
                          StreamObserver<ComputeServiceOuterClass.JobSubmissionResponse> obs) {
        ComputeServiceOuterClass.JobSubmissionResponse.Builder resp = ComputeServiceOuterClass.JobSubmissionResponse.newBuilder();
        Path tempInput = null;
        try {
            if (!req.hasOutputDestination() || !req.getOutputDestination().hasFilePath()) {
                finish(obs, resp, Common.ResponseCode.INVALID_ARGUMENT, "Missing output file");
                return;
            }

            String inputPath;
            if (req.hasInputSource() && req.getInputSource().hasFilePath()) {
                inputPath = req.getInputSource().getFilePath();
            } else {
                finish(obs, resp, Common.ResponseCode.INVALID_ARGUMENT, "No input provided");
                return;
            }

            char delim = (req.hasDelimiters() && req.getDelimiters().hasChar()
                && !req.getDelimiters().getChar().isEmpty())
                ? req.getDelimiters().getChar().charAt(0) : ',';

            JobSubmissionResponse result = computeEngine.submitJob(new InputSource(inputPath),
                new OutputDestination(req.getOutputDestination().getFilePath()),
                new Delimiters(delim));

            ResponseCode responseCode = result.getResponseCode();

            finish(obs, resp, ProtoMapper.toProto(responseCode),
                responseCode == ResponseCode.SUCCESS ? "Job completed" : "Job failed: " + responseCode);
        } catch (Exception e) {
            finish(obs, resp, Common.ResponseCode.INTERNAL_ERROR, String.valueOf(e.getMessage()));
        }
    }

    private static void finish(StreamObserver<ComputeServiceOuterClass.JobSubmissionResponse> obs,
                               ComputeServiceOuterClass.JobSubmissionResponse.Builder resp,
                               Common.ResponseCode code, String message) {
        obs.onNext(resp.setResponseCode(code).setResponse(message).build());
        obs.onCompleted();
    }
}
