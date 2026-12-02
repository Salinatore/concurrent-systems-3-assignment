package sisco.ass03.async;

import io.vertx.core.Vertx;

public class AsyncMain {

    static void main(String[] args) {
        String folder = args.length > 0 ? args[0] : "/home/gardoo/University/sessione/ingegneria-del-software/slides";

        Vertx vertx = Vertx.vertx();

        new MyLib(vertx).getPDFInventory(folder);
    }
}