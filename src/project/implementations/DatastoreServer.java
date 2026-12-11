package project.implementations;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import project.process.Datastore;

public class DatastoreServer {
    public static void main(String[] args) throws Exception {
        int port = 50052;
        Datastore store = new DatastoreImp();
        Server server = ServerBuilder.forPort(port)
            .addService(new DatastoreServiceImpl(store))
            .build()
            .start();
        System.out.println("Datastore listening on " + port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));
        server.awaitTermination();
    }
}
