package com.dbean104.filededuplicator;

import java.nio.file.Path;

public class DeduplicatorStart {

    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            System.exit(-1);
        }
        final Path masterPath = Path.of(args[0]);
        final Path duplicatePath = Path.of(args[1]);
        final boolean delete = extractDeleteArgument(args);
        final Deduplicator deduplicator = new Deduplicator();
        deduplicator.runDeduplication(masterPath, duplicatePath, delete);
    }

    private static void printUsage() {
        System.out.println("""
                Usage: master_folder duplicates_folder delete[true|false]""");
    }

    private static boolean extractDeleteArgument(String[] args) {
        if (args.length >= 2) {
            return Boolean.parseBoolean(args[3]);
        } else {
            return false;
        }
    }
}
