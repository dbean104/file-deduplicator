package com.dbean104.filededuplicator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class FileSystemAccessorTest {

    @Mock
    private ChecksumCalculator checksumCalculator;

    private FileSystemAccessor fileSystemAccessor;

    @BeforeEach
    void setup() {
        this.fileSystemAccessor = new FileSystemAccessor(checksumCalculator);
    }

    @Test
    void test() throws URISyntaxException {
        // given
        Mockito.when(checksumCalculator.checksum(Mockito.any())).thenReturn("Checksum1").thenReturn("Checksum2");
        final Path testPath = Path.of(getClass().getClassLoader().getResource("FileReadTest").toURI());

        // when
        final Map<String, List<FileProperties>> properties = fileSystemAccessor.getChecksums(testPath);

        // then
        assertThat(properties).isNotNull().isNotEmpty().hasSize(2).containsOnlyKeys("Checksum1", "Checksum2");
    }

    @Test
    void testWhenChecksumsMatch() throws URISyntaxException {
        // given
        Mockito.when(checksumCalculator.checksum(Mockito.any())).thenReturn("Checksum");
        final Path testPath = Path.of(getClass().getClassLoader().getResource("FileReadTest").toURI());

        // when
        final Map<String, List<FileProperties>> properties = fileSystemAccessor.getChecksums(testPath);

        // then
        assertThat(properties).isNotNull().isNotEmpty().hasSize(1).containsOnlyKeys("Checksum");
    }
}
