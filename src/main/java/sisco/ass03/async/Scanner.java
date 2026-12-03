package sisco.ass03.async;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;

public class Scanner extends VerticleBase {

    private final String dir;

    public Scanner(String dir) {
        this.dir = dir;
    }

    @Override
    public Future<?> start() throws Exception {
        new MyLib(this.vertx).getPDFInventory(this.dir)
                .onSuccess(System.out::println)
                .onFailure(Throwable::printStackTrace);

        return super.start();
    }

    private void log(String msg) {
        System.out.println("[ " + Thread.currentThread().getName() + " ] " + msg);
    }
}
