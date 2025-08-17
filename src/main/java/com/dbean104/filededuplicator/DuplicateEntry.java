package com.dbean104.filededuplicator;

import java.nio.file.Path;
import java.util.List;

public record DuplicateEntry(String checksum, Path masterFilePath, long size, List<Path> duplicates) {
}
