package sisco.ass03.async;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.file.FileSystem;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import sisco.ass03.async.model.Inventory;
import sisco.ass03.async.model.PdfInfo;

import java.io.File;
import java.util.List;

public class MyLib {

    private final Vertx vertx;
    private final boolean debug;

    public MyLib(Vertx vertx, boolean debug) {
        this.vertx = vertx;
        this.debug = debug;
    }

    public MyLib(Vertx vertx) {
        this.vertx = vertx;
        this.debug = false;
    }

    public Future<Inventory> getPDFInventory(String dir) {
        log("Start folder exploration");
        return scan(this.vertx.fileSystem(), dir)
                .map(Inventory::new);
    }

    private Future<List<PdfInfo>> scan(FileSystem fs, String path) {
        return fs.lprops(path).compose(props -> {
            if (props.isDirectory()) {
                return fs.readDir(path).compose(children -> {
                    List<Future<List<PdfInfo>>> futures = children.stream()
                            .map(child -> scan(fs, child))
                            .toList();
                    return Future.all(futures)
                            .map(_ -> futures.stream().flatMap(f -> f.result().stream()).toList());
                }).recover(_ -> Future.succeededFuture(List.of()));
            }
            if (props.isRegularFile() && path.toLowerCase().endsWith(".pdf")) {
                log("PDF file found");
                return analyze(path)
                        .map(List::of)
                        .recover(err -> {
                            log("skipping " + path + ": " + err.getMessage());
                            return Future.succeededFuture(List.of());
                        });
            }
            return Future.succeededFuture(List.of());
        });
    }

    private Future<PdfInfo> analyze(String path) {
        return vertx.executeBlocking(() -> {
            File file = new File(path);
            try (PDDocument doc = Loader.loadPDF(file)) {
                log("analyzing " + path);
                return new PdfInfo(
                        file.getName(),
                        file.getAbsoluteFile().getParent(),
                        doc.getNumberOfPages());
            }
        }, false);
    }

    private void log(String msg) {
        if (debug) {
            System.out.println("[ " + Thread.currentThread().getName() + " ] " + msg);
        }
    }
}
