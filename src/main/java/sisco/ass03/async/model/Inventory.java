package sisco.ass03.async.model;

import java.util.Comparator;
import java.util.List;

public record Inventory(List<PdfInfo> files) {

    public int totalPdfCount() {
        return files.size();
    }

    public int totalPages() {
        return files.stream().mapToInt(PdfInfo::numPages).sum();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("PDF inventory: ")
                .append(totalPdfCount()).append(" file(s), ")
                .append(totalPages()).append(" page(s)\n");

        files.stream()
                .sorted(Comparator.comparing(PdfInfo::location)
                        .thenComparing(PdfInfo::name))
                .forEach(f -> sb.append(String.format(
                        "  - %s (%d pages)  [%s]%n",
                        f.name(), f.numPages(), f.location())));

        return sb.toString();
    }
}