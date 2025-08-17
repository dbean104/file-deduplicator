package com.dbean104.filededuplicator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Deduplicator {

    private static final Logger LOGGER = LoggerFactory.getLogger(Deduplicator.class);

    private final FileSystemAccessor fileSystemAccessor;

    public Deduplicator() {
        this(new FileSystemAccessor());
    }

    Deduplicator(FileSystemAccessor fileSystemAccessor) {
        this.fileSystemAccessor = fileSystemAccessor;
    }

    public DeduplicationOutput runDeduplication(Path masterPath, Path duplicatePath, boolean delete) {
        LOGGER.info("Starting deduplication with arguments: masterPath=[{}]; duplicatePath=[{}]; deleteDuplicates={}", masterPath, duplicatePath, delete);

        final Map<String, List<FileProperties>> checksumsFromMasterPath = readChecksums(masterPath);
        final Map<String, List<FileProperties>> checksumsFromDuplicatePath = readChecksums(duplicatePath);

        // Highlight any duplicates within the master folder
        final Map<String, List<FileProperties>> duplicatesInMasterFolder = checksumsFromMasterPath.entrySet().stream()
                .filter(e -> e.getValue().size() > 1)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (!duplicatesInMasterFolder.isEmpty()) {
            LOGGER.info("Found {} files with duplicates in master folder. Adding to report", duplicatesInMasterFolder.size());
        }

        // Flag up duplicates between master and duplicates folder
        final List<DuplicateEntry> duplicates = new LinkedList<>();
        for (Map.Entry<String, List<FileProperties>> masterFolderEntry : checksumsFromMasterPath.entrySet()) {
            final List<FileProperties> duplicatesForEntry = checksumsFromDuplicatePath.get(masterFolderEntry.getKey());
            if (duplicatesForEntry != null) {
                final FileProperties masterFileProperties = masterFolderEntry.getValue().getFirst();
                final List<Path> pathsOfDuplicates = duplicatesForEntry.stream().map(FileProperties::path).toList();
                duplicates.add(new DuplicateEntry(masterFolderEntry.getKey(), masterFileProperties.path(), masterFileProperties.numberOfBytes(), pathsOfDuplicates));
            }
        }
        LOGGER.info("Found {} duplicate files in {}", duplicates.size(), duplicatePath);

        if (delete && !duplicates.isEmpty()) {
            final List<Path> pathsToDelete = duplicates.stream().map(DuplicateEntry::duplicates).flatMap(List::stream).toList();
            LOGGER.info("Deleting {} files", pathsToDelete.size());
            fileSystemAccessor.deleteFiles(pathsToDelete);
        }
        return new DeduplicationOutput(duplicatesInMasterFolder, duplicates);
    }

    private Map<String, List<FileProperties>> readChecksums(Path p) {
        LOGGER.info("Scanning {} and calculating checksums", p);
        final Map<String, List<FileProperties>> checksums = fileSystemAccessor.getChecksums(p);
        final long fileCount = checksums.values().stream().mapToInt(List::size).sum();
        LOGGER.info("Found {} unique files from {} total", checksums.size(), fileCount);
        return checksums;
    }
}
