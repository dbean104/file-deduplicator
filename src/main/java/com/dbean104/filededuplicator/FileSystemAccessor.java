package com.dbean104.filededuplicator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class FileSystemAccessor {

    private final ChecksumCalculator checksumCalculator;

    public FileSystemAccessor() {
        this(new ChecksumCalculator());
    }

    FileSystemAccessor(ChecksumCalculator checksumCalculator) {
        this.checksumCalculator = checksumCalculator;
    }

    public Map<String, List<FileProperties>> getChecksums(Path parentFolder) {
        final Map<String, List<FileProperties>> checksums = new HashMap<>();
        final List<FileProperties> fileProperties = readAllFiles(parentFolder);
        for (FileProperties file : fileProperties) {
            final String checksum = getChecksum(file.path());
            checksums.computeIfAbsent(checksum, k -> new LinkedList<>()).add(file);
        }
        return checksums;
    }

    public void deleteFiles(List<Path> pathsToDelete) {
        pathsToDelete.forEach(this::deleteFile);
    }

    private List<FileProperties> readAllFiles(Path parentFolder) {
        try (Stream<Path> files = Files.walk(parentFolder)) {
            return files.filter(this::isFileOfInterest).map(p -> new FileProperties(p, getBytes(p))).toList();
        } catch (IOException ioe) {
            throw new IllegalStateException("Unable to read parent folder: " + parentFolder, ioe);
        }
    }

    private boolean isFileOfInterest(Path p) {
        try {
            return Files.isRegularFile(p) && !Files.isHidden(p);
        } catch (IOException ioe) {
            throw new IllegalStateException("Error processing file " + p, ioe);
        }
    }

    private long getBytes(Path p) {
        try {
            return Files.size(p);
        } catch (IOException ioe) {
            throw new IllegalStateException("Error processing file " + p, ioe);
        }
    }

    private String getChecksum(Path p) {
        try {
            return checksumCalculator.checksum(Files.readAllBytes(p));
        } catch (IOException ioe) {
            throw new IllegalStateException("Error processing file " + p, ioe);
        }
    }

    private void deleteFile(Path p) {
        try {
            Files.delete(p);
        } catch (IOException ioe) {
            throw new IllegalStateException("Error deleting file " + p, ioe);
        }
    }
}
