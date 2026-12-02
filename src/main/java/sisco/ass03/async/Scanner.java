package sisco.ass03.async;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.file.FileSystem;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import sisco.ass03.async.model.PdfInfo;

import java.io.File;
import java.util.List;

public class Scanner extends VerticleBase {

    private final String dir;

    public Scanner(String dir) {
        this.dir = dir;
    }

    @Override
    public Future<?> start() throws Exception {
        scan(this.vertx.fileSystem(), dir)
                .onSuccess(System.out::println)
                .onFailure(Throwable::printStackTrace);

        return super.start();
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
                log("here2");
                return new PdfInfo(
                        file.getName(),
                        file.getAbsoluteFile().getParent(),
                        doc.getNumberOfPages());
            }
        }, false);
    }

    private void log(String msg) {
        System.out.println("[ " + Thread.currentThread().getName() + " ] " + msg);
    }
}
