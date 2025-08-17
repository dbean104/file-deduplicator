package com.dbean104.filededuplicator;

import java.nio.file.Path;

public record FileProperties(Path path, long numberOfBytes) {
}
