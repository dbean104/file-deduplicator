package com.dbean104.filededuplicator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class DeduplicatorTest {

    @Mock
    private FileSystemAccessor fileSystemAccessor;

    private Deduplicator deduplicator;

    @BeforeEach
    void setup() {
        this.deduplicator = new Deduplicator(fileSystemAccessor);
    }

    @Test
    void test() {
        // given
        final Path masterPath = Path.of("path", "to", "master");
        final Path duplicatePath = Path.of("duplicate" ,"path");
        final String duplicateChecksum = "ABC123";
        final long duplicateFileSize = 9876L;
        final Map<String, List<FileProperties>> masterFiles = Map.ofEntries(
                Map.entry(duplicateChecksum, List.of(
                        new FileProperties(masterPath.resolve("file1.txt"), duplicateFileSize),
                        new FileProperties(masterPath.resolve("file2.txt"), duplicateFileSize)))
        );
        final Map<String, List<FileProperties>> duplicateFiles = Map.ofEntries(
                Map.entry(duplicateChecksum, List.of(
                        new FileProperties(duplicatePath.resolve("file3.out"), duplicateFileSize),
                        new FileProperties(duplicatePath.resolve("file4.out"), duplicateFileSize)))
        );
        Mockito.when(fileSystemAccessor.getChecksums(masterPath)).thenReturn(masterFiles);
        Mockito.when(fileSystemAccessor.getChecksums(duplicatePath)).thenReturn(duplicateFiles);

        // when
        final DeduplicationOutput output = deduplicator.runDeduplication(masterPath, duplicatePath, true);

        // then
        assertThat(output).isNotNull();
        final Map<String, List<FileProperties>> duplicatesInMasterFolder = output.duplicatesInMasterFolder();
        assertThat(duplicatesInMasterFolder).hasSize(1).containsKey(duplicateChecksum);
        final List<String> duplicateMasterFileNames = duplicatesInMasterFolder.get(duplicateChecksum).stream().map(fp -> fp.path().getFileName().toString()).toList();
        assertThat(duplicateMasterFileNames).hasSize(2).contains("file1.txt","file2.txt");
        final List<DuplicateEntry> duplicateEntries = output.duplicates();
        assertThat(duplicateEntries).hasSize(1);
        final List<String> duplicateFileNames = duplicateEntries.getFirst().duplicates().stream().map(p -> p.getFileName().toString()).toList();
        assertThat(duplicateFileNames).contains("file3.out", "file4.out");
    }

}
