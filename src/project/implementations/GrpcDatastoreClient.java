package project.implementations;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import network.DatastoreServiceGrpc;
import network.DatastoreServiceOuterClass;
import project.InputValue;
import project.Job;
import project.OutputValue;
import project.ResponseCode;
import project.process.Datastore;
import project.process.ReadJobResponse;
import project.process.WriteJobResponse;

import java.util.ArrayList;


public class GrpcDatastoreClient implements Datastore {
    private final ManagedChannel channel;
    private final DatastoreServiceGrpc.DatastoreServiceBlockingStub stub;

    public GrpcDatastoreClient(String host, int port) {
        this(ManagedChannelBuilder.forAddress(host, port).usePlaintext().build());
    }

    public GrpcDatastoreClient(ManagedChannel channel) {
        this.channel = channel;
        this.stub = DatastoreServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public WriteJobResponse writeJob(OutputValue val, Job job) {
        DatastoreServiceOuterClass.WriteJobRequest.Builder req = DatastoreServiceOuterClass.WriteJobRequest.newBuilder();
        if (val != null && val.getOutput() != null) {
            req.setOutputValue(DatastoreServiceOuterClass.OutputValue.newBuilder().addAllOutput(val.getOutput()));
        }
        if (job != null) {
            req.setJob(ProtoMapper.toProto(job));
        }
        ResponseCode code;
        try {
            DatastoreServiceOuterClass.WriteJobResponse res = stub.writeJob(req.build());
            code = res.hasResponseCode()
                ? ProtoMapper.toDomain(res.getResponseCode())
                : ResponseCode.INTERNAL_ERROR;
        } catch (StatusRuntimeException e) {
            code = ResponseCode.IO_ERROR;
        }
        final ResponseCode result = code;
        return () -> result;
    }

    @Override
    public ReadJobResponse readJob(Job job) {
        if (job == null) {
            return new Response(ResponseCode.INVALID_ARGUMENT, null);
        }
        try {
            DatastoreServiceOuterClass.ReadJobResponse res = stub.readJob(ProtoMapper.toProto(job));
            ResponseCode code = res.hasResponseCode()
                ? ProtoMapper.toDomain(res.getResponseCode())
                : ResponseCode.INTERNAL_ERROR;
            InputValue input = res.hasInputValue()
                ? new InputValue(new ArrayList<>(res.getInputValue().getOutputList()))
                : null;
            return new Response(code, input);
        } catch (StatusRuntimeException e) {
            return new Response(ResponseCode.IO_ERROR, null);
        }
    }

    public void shutdown() {
        channel.shutdownNow();
    }

    private static final class Response implements ReadJobResponse {
        private final ResponseCode code;
        private final InputValue input;

        Response(ResponseCode code, InputValue input) {
            this.code = code;
            this.input = input;
        }

        @Override
        public ResponseCode getResponseCode() {
            return code;
        }

        @Override
        public InputValue getInput() {
            return input;
        }
    }
}
