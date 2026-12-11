package project.implementations;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import project.JobHandler;
import project.network.ComputeEngine;
import project.process.Datastore;

public class ComputeServer {
    public static void main(String[] args) throws Exception {
        Datastore store = new GrpcDatastoreClient("localhost", 50052);
        ComputeEngine computeEngine = new ComputeEngineImp(new JobHandler(store, new CalculatorImp()));   // ADAPT

        Server server = ServerBuilder.forPort(50051)
            .addService(new ComputeServiceImpl(computeEngine))
            .build()
            .start();
        System.out.println("Compute engine listening on 50051");

        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));
        server.awaitTermination();
    }
}