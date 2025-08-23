package com.dbean104.filededuplicator;

import java.nio.file.Path;

public class DeduplicatorStart {

    private final ReportGenerator reportGenerator;

    public DeduplicatorStart(ReportGenerator reportGenerator) {
        this.reportGenerator = reportGenerator;
    }

    private DeduplicatorStart() {
        this(new ReportGenerator());
    }

    public void run(Path masterPath, Path duplicatePath, boolean delete) {
        final Deduplicator deduplicator = new Deduplicator();
        final DeduplicationOutput output = deduplicator.runDeduplication(masterPath, duplicatePath, delete);
        reportGenerator.generateReport(masterPath, duplicatePath, output);
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            System.exit(-1);
        }
        final Path masterPath = Path.of(args[0]);
        final Path duplicatePath = Path.of(args[1]);
        final boolean delete = extractDeleteArgument(args);
        new DeduplicatorStart().run(masterPath, duplicatePath, delete);

    }

    private static void printUsage() {
        System.out.println("""
                Usage: master_folder duplicates_folder delete[true|false]""");
    }

    private static boolean extractDeleteArgument(String[] args) {
        if (args.length >= 3) {
            return Boolean.parseBoolean(args[2]);
        } else {
            return false;
        }
    }
}
