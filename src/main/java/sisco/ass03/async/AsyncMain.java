package sisco.ass03.async;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;

public class AsyncMain {

    public static final int N_WORKERS_MULTIPLAYER = 2;
    public static final String DEFAULT_PATH = "/Users/gardo/Desktop/Local/Ale/Uni/26-27/Linguaggi/digest/pdfs";

    static void main(String[] args) {
        String dir = args.length > 0 ? args[0] : DEFAULT_PATH;

        Vertx vertx = Vertx.vertx();

        int nWorkers = Runtime.getRuntime().availableProcessors() * N_WORKERS_MULTIPLAYER;
        var options = new DeploymentOptions()
                .setWorkerPoolName("pdf-scanner") // without this the worker pool size has no affect
                .setWorkerPoolSize(nWorkers);
        vertx.deployVerticle(new Scanner(dir), options);
    }
}