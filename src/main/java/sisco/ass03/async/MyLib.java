package sisco.ass03.async;

import io.vertx.core.Vertx;

public class MyLib {
    private final Vertx vertx;

    public MyLib(Vertx vertx) {
        this.vertx = vertx;
    }

    public void getPDFInventory(String dir) {
        this.vertx.deployVerticle(new Scanner(dir));
    }
}
