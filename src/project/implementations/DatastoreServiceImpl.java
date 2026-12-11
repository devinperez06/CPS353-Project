package project.implementations;

import io.grpc.stub.StreamObserver;
import network.Common;
import network.DatastoreServiceGrpc;
import network.DatastoreServiceOuterClass;
import project.InputValue;
import project.Job;
import project.OutputValue;
import project.process.Datastore;
import project.process.ReadJobResponse;
import project.process.WriteJobResponse;

import java.io.IOException;
import java.util.ArrayList;

public class DatastoreServiceImpl extends DatastoreServiceGrpc.DatastoreServiceImplBase {
    private final Datastore datastore;

    public DatastoreServiceImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public void writeJob(DatastoreServiceOuterClass.WriteJobRequest req, StreamObserver<DatastoreServiceOuterClass.WriteJobResponse> obs) {
        Common.ResponseCode code;
        try {
            OutputValue val = req.hasOutputValue()
                ? new OutputValue(new ArrayList<>(req.getOutputValue().getOutputList()))
                : null;
            Job job = req.hasJob() ? ProtoMapper.toDomain(req.getJob()) : null;
            WriteJobResponse result = datastore.writeJob(val, job);
            code = ProtoMapper.toProto(result.getResponseCode());
        } catch (IOException e) {
            code = Common.ResponseCode.IO_ERROR;
        } catch (RuntimeException e) {
            code = Common.ResponseCode.INTERNAL_ERROR;
        }
        obs.onNext(DatastoreServiceOuterClass.WriteJobResponse.newBuilder().setResponseCode(code).build());
        obs.onCompleted();
    }

    @Override
    public void readJob(DatastoreServiceOuterClass.Job req,
                        StreamObserver<DatastoreServiceOuterClass.ReadJobResponse> obs) {
        DatastoreServiceOuterClass.ReadJobResponse.Builder resp = DatastoreServiceOuterClass.ReadJobResponse.newBuilder();
        try {
            ReadJobResponse result = datastore.readJob(ProtoMapper.toDomain(req));
            resp.setResponseCode(ProtoMapper.toProto(result.getResponseCode()));
            InputValue input = result.getInput();
            if (input != null) {
                resp.setInputValue(DatastoreServiceOuterClass.InputValue.newBuilder()
                    .addAllOutput(input.getInputs()));
            }
        } catch (IOException e) {
            resp.setResponseCode(Common.ResponseCode.IO_ERROR);
        } catch (RuntimeException e) {
            resp.setResponseCode(Common.ResponseCode.INTERNAL_ERROR);
        }
        obs.onNext(resp.build());
        obs.onCompleted();
    }
}