package com.dbean104.filededuplicator;

import java.util.List;
import java.util.Map;

public record DeduplicationOutput(Map<String, List<FileProperties>> duplicatesInMasterFolder, List<DuplicateEntry> duplicates) {
}
