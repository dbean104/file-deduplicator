package com.dbean104.filededuplicator;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class FileSystemAccessor {

    private final ChecksumCalculator checksumCalculator;

    public FileSystemAccessor() {
        this(new ChecksumCalculator());
    }

    FileSystemAccessor(ChecksumCalculator checksumCalculator) {
        this.checksumCalculator = checksumCalculator;
    }

    public Map<String, List<FileProperties>> getChecksums(Path parentFolder) {
        // TODO : Implement

        return Map.of();
    }

    public void deleteFiles(List<Path> pathsToDelete) {

    }
}
