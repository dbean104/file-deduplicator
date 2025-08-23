package com.dbean104.filededuplicator;

import java.io.*;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ReportGenerator {

    public void generateReport(Path masterFolder, Path duplicateFolder, DeduplicationOutput output) {
        final Map<String, List<FileProperties>> duplicatesInMasterFolder = output.duplicatesInMasterFolder();
        final List<DuplicateEntry> duplicates = output.duplicates();
        writeOutput(masterFolder, duplicateFolder, duplicatesInMasterFolder, duplicates);
    }

    private void writeOutput(Path masterFolder, Path duplicateFolder, Map<String, List<FileProperties>> duplicatesInMasterFolder, List<DuplicateEntry> duplicates) {
        if (duplicatesInMasterFolder.isEmpty() && duplicates.isEmpty()) {
            // do nothing
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("deduplication_report.txt"))) {
            if (!duplicatesInMasterFolder.isEmpty()) {
                bw.write("Duplicates found in master folder " + masterFolder + ":");
                bw.newLine();
                bw.write("Checksum,Size,Path");
                bw.newLine();
                for (Map.Entry<String, List<FileProperties>> e : duplicatesInMasterFolder.entrySet()) {
                    write(bw, e.getKey(), e.getValue());
                }
                bw.newLine();
            }
            if (duplicates.isEmpty()) {
                bw.write("No duplicates found in " + duplicateFolder.toString());
            } else {
                bw.write("Checksum,Master File Size,Master File Path,Duplicate File Path");
                bw.newLine();
                for (DuplicateEntry de : duplicates) {
                    write(bw, de);
                }
            }
        } catch (IOException ioe) {
            throw new IllegalStateException("Unable to write report", ioe);
        }
    }

    private void write(BufferedWriter writer, String checksum, List<FileProperties> duplicates) throws IOException {
        for (FileProperties duplicate : duplicates) {
            final String output = String.join(",", checksum, Long.toString(duplicate.numberOfBytes()), duplicate.path().toString());
            writer.write(output);
            writer.newLine();
        }
    }

    private void write(BufferedWriter writer, DuplicateEntry duplicateEntry) throws IOException {
        final List<Path> duplicates = duplicateEntry.duplicates();
        final String initialLine = String.join(",", duplicateEntry.checksum(), Long.toString(duplicateEntry.size()), duplicateEntry.masterFilePath().toString(), duplicates.get(0).toString());
        writer.write(initialLine);
        writer.newLine();
        for (int i = 1; i < duplicates.size(); i++) {
            final String nextLine = ",,," + duplicates.get(i).toString();
            writer.write(nextLine);
            writer.newLine();
        }
    }

}
