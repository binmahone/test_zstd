package com.example;

import com.github.luben.zstd.Zstd;
import com.github.luben.zstd.ZstdCompressCtx;
import com.github.luben.zstd.ZstdDecompressCtx;
import java.util.Random;

/**
 * ZSTD Compression and Decompression Performance Test
 * 
 * This program creates 100,000 random 64KB byte arrays and tests both
 * compression and decompression using two different approaches:
 * 1. Baseline: Using Zstd.compress()/decompress() static methods
 * 2. Context Reuse: Using reusable ZstdCompressCtx/ZstdDecompressCtx for better performance
 */
public class ZstdCompressionTest {
    
    private static final int ARRAY_COUNT = 100_000;
    private static final int ARRAY_SIZE = 64 * 1024; // 64KB
    private static final int COMPRESSION_LEVEL = 3; // Default compression level
    
    public static void main(String[] args) {
        System.out.println("ZSTD Compression and Decompression Performance Comparison");
        System.out.println("========================================================");
        System.out.printf("Testing with %d arrays of %d bytes each...%n", 
                         ARRAY_COUNT, ARRAY_SIZE);
        
        // Pre-generate all test data to ensure fair comparison
        System.out.println("Pre-generating test data...");
        byte[][] testData = generateTestData();
        
        // === COMPRESSION TESTS ===
        System.out.println("\n==================================================");
        System.out.println("COMPRESSION PERFORMANCE TESTS");
        System.out.println("==================================================");
        
        // Test 1: Baseline compression using Zstd.compress()
        System.out.println("\n=== BASELINE: Zstd.compress() ===");
        CompressionResult baselineCompression = testBaselineCompression(testData);
        
        // Test 2: Context reuse compression using ZstdCompressCtx
        System.out.println("\n=== CONTEXT REUSE: ZstdCompressCtx ===");
        CompressionResult contextCompression = testContextReuseCompression(testData);
        
        // Compression performance comparison
        System.out.println("\n=== COMPRESSION PERFORMANCE COMPARISON ===");
        printCompressionComparison(baselineCompression, contextCompression);
        
        // === DECOMPRESSION TESTS ===
        System.out.println("\n==================================================");
        System.out.println("DECOMPRESSION PERFORMANCE TESTS");
        System.out.println("==================================================");
        
        // Pre-compress data for decompression tests using context method for consistency
        System.out.println("Pre-compressing data for decompression tests...");
        byte[][] compressedData = preCompressData(testData);
        
        // Test 3: Baseline decompression using Zstd.decompress()
        System.out.println("\n=== BASELINE: Zstd.decompress() ===");
        DecompressionResult baselineDecompression = testBaselineDecompression(compressedData);
        
        // Test 4: Context reuse decompression using ZstdDecompressCtx
        System.out.println("\n=== CONTEXT REUSE: ZstdDecompressCtx ===");
        DecompressionResult contextDecompression = testContextReuseDecompression(compressedData);
        
        // Decompression performance comparison
        System.out.println("\n=== DECOMPRESSION PERFORMANCE COMPARISON ===");
        printDecompressionComparison(baselineDecompression, contextDecompression);
        
        // === OVERALL SUMMARY ===
        System.out.println("\n==================================================");
        System.out.println("OVERALL PERFORMANCE SUMMARY");
        System.out.println("==================================================");
        printOverallSummary(baselineCompression, contextCompression, 
                           baselineDecompression, contextDecompression);
        
        // Verification
        System.out.println("\n=== VERIFICATION ===");
        verifyBothMethods(testData[testData.length - 1]);
        
        System.out.println("\nTest completed successfully!");
    }
    
    /**
     * Pre-generate all test data to ensure fair comparison between methods
     */
    private static byte[][] generateTestData() {
        Random random = new Random(12345); // Fixed seed for reproducibility
        byte[][] testData = new byte[ARRAY_COUNT][];
        
        for (int i = 0; i < ARRAY_COUNT; i++) {
            testData[i] = new byte[ARRAY_SIZE];
            random.nextBytes(testData[i]);
            
            if ((i + 1) % 10000 == 0) {
                System.out.printf("Generated %d arrays...%n", i + 1);
            }
        }
        
        return testData;
    }
    
    /**
     * Test compression using the baseline Zstd.compress() method
     */
    private static CompressionResult testBaselineCompression(byte[][] testData) {
        long totalOriginalSize = 0;
        long totalCompressedSize = 0;
        long totalCompressionTime = 0;
        
        System.out.println("Starting baseline compression...");
        long overallStart = System.nanoTime();
        
        for (int i = 0; i < testData.length; i++) {
            byte[] originalData = testData[i];
            
            // Compress the data
            long startTime = System.nanoTime();
            byte[] compressedData = Zstd.compress(originalData, COMPRESSION_LEVEL);
            long endTime = System.nanoTime();
            
            // Update statistics
            totalOriginalSize += originalData.length;
            totalCompressedSize += compressedData.length;
            totalCompressionTime += (endTime - startTime);
            
            // Print progress
            if ((i + 1) % 10000 == 0) {
                System.out.printf("Baseline processed %d arrays...%n", i + 1);
            }
        }
        
        long overallEnd = System.nanoTime();
        
        return new CompressionResult("Baseline (Zstd.compress)", 
                                   totalOriginalSize, totalCompressedSize, 
                                   totalCompressionTime, overallEnd - overallStart);
    }
    
    /**
     * Test compression using reusable ZstdCompressCtx
     */
    private static CompressionResult testContextReuseCompression(byte[][] testData) {
        long totalOriginalSize = 0;
        long totalCompressedSize = 0;
        long totalCompressionTime = 0;
        
        System.out.println("Starting context reuse compression...");
        long overallStart = System.nanoTime();
        
        // Create reusable compression context
        try (ZstdCompressCtx compressCtx = new ZstdCompressCtx()) {
            compressCtx.setLevel(COMPRESSION_LEVEL);
            
            for (int i = 0; i < testData.length; i++) {
                byte[] originalData = testData[i];
                
                // Compress using reusable context
                long startTime = System.nanoTime();
                byte[] compressedData = compressCtx.compress(originalData);
                long endTime = System.nanoTime();
                
                // Update statistics
                totalOriginalSize += originalData.length;
                totalCompressedSize += compressedData.length;
                totalCompressionTime += (endTime - startTime);
                
                // Print progress
                if ((i + 1) % 10000 == 0) {
                    System.out.printf("Context reuse processed %d arrays...%n", i + 1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error with compression context: " + e.getMessage());
            e.printStackTrace();
        }
        
        long overallEnd = System.nanoTime();
        
        return new CompressionResult("Context Reuse (ZstdCompressCtx)", 
                                   totalOriginalSize, totalCompressedSize, 
                                   totalCompressionTime, overallEnd - overallStart);
    }
    
    /**
     * Pre-compress data using context method for decompression tests
     */
    private static byte[][] preCompressData(byte[][] testData) {
        byte[][] compressedData = new byte[testData.length][];
        
        try (ZstdCompressCtx compressCtx = new ZstdCompressCtx()) {
            compressCtx.setLevel(COMPRESSION_LEVEL);
            
            for (int i = 0; i < testData.length; i++) {
                compressedData[i] = compressCtx.compress(testData[i]);
                
                if ((i + 1) % 10000 == 0) {
                    System.out.printf("Pre-compressed %d arrays...%n", i + 1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error pre-compressing data: " + e.getMessage());
            e.printStackTrace();
        }
        
        return compressedData;
    }
    
    /**
     * Test decompression using the baseline Zstd.decompress() method
     */
    private static DecompressionResult testBaselineDecompression(byte[][] compressedData) {
        long totalDecompressedSize = 0;
        long totalDecompressionTime = 0;
        
        System.out.println("Starting baseline decompression...");
        long overallStart = System.nanoTime();
        
        for (int i = 0; i < compressedData.length; i++) {
            byte[] compressed = compressedData[i];
            
            // Decompress the data
            long startTime = System.nanoTime();
            byte[] decompressed = Zstd.decompress(compressed, ARRAY_SIZE);
            long endTime = System.nanoTime();
            
            // Update statistics
            totalDecompressedSize += decompressed.length;
            totalDecompressionTime += (endTime - startTime);
            
            // Print progress
            if ((i + 1) % 10000 == 0) {
                System.out.printf("Baseline decompressed %d arrays...%n", i + 1);
            }
        }
        
        long overallEnd = System.nanoTime();
        
        return new DecompressionResult("Baseline (Zstd.decompress)", 
                                     totalDecompressedSize, 
                                     totalDecompressionTime, 
                                     overallEnd - overallStart);
    }
    
    /**
     * Test decompression using reusable ZstdDecompressCtx
     */
    private static DecompressionResult testContextReuseDecompression(byte[][] compressedData) {
        long totalDecompressedSize = 0;
        long totalDecompressionTime = 0;
        
        System.out.println("Starting context reuse decompression...");
        long overallStart = System.nanoTime();
        
        // Create reusable decompression context
        try (ZstdDecompressCtx decompressCtx = new ZstdDecompressCtx()) {
            for (int i = 0; i < compressedData.length; i++) {
                byte[] compressed = compressedData[i];
                
                // Decompress using reusable context
                long startTime = System.nanoTime();
                byte[] decompressed = decompressCtx.decompress(compressed, ARRAY_SIZE);
                long endTime = System.nanoTime();
                
                // Update statistics
                totalDecompressedSize += decompressed.length;
                totalDecompressionTime += (endTime - startTime);
                
                // Print progress
                if ((i + 1) % 10000 == 0) {
                    System.out.printf("Context reuse decompressed %d arrays...%n", i + 1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error with decompression context: " + e.getMessage());
            e.printStackTrace();
        }
        
        long overallEnd = System.nanoTime();
        
        return new DecompressionResult("Context Reuse (ZstdDecompressCtx)", 
                                     totalDecompressedSize, 
                                     totalDecompressionTime, 
                                     overallEnd - overallStart);
    }
    
    /**
     * Print detailed comparison between two compression results
     */
    private static void printCompressionComparison(CompressionResult baseline, 
                                                  CompressionResult contextReuse) {
        System.out.println("Method                    | Compression Time | Overall Time | Throughput");
        System.out.println("--------------------------|------------------|--------------|------------");
        System.out.printf("%-25s | %8.2f ms      | %8.2f ms  | %6.2f MB/s%n",
                         baseline.methodName,
                         baseline.compressionTimeMs,
                         baseline.overallTimeMs,
                         baseline.throughputMBps);
        System.out.printf("%-25s | %8.2f ms      | %8.2f ms  | %6.2f MB/s%n",
                         contextReuse.methodName,
                         contextReuse.compressionTimeMs,
                         contextReuse.overallTimeMs,
                         contextReuse.throughputMBps);
        
        // Performance improvement calculation
        double compressionSpeedup = baseline.compressionTimeMs / contextReuse.compressionTimeMs;
        double overallSpeedup = baseline.overallTimeMs / contextReuse.overallTimeMs;
        
        System.out.println("\nCompression Performance Improvement:");
        System.out.printf("Compression time speedup: %.2fx%n", compressionSpeedup);
        System.out.printf("Overall time speedup: %.2fx%n", overallSpeedup);
        System.out.printf("Throughput improvement: %.2f%%%n", 
                         (contextReuse.throughputMBps - baseline.throughputMBps) / 
                         baseline.throughputMBps * 100);
    }
    
    /**
     * Print detailed comparison between two decompression results
     */
    private static void printDecompressionComparison(DecompressionResult baseline, 
                                                    DecompressionResult contextReuse) {
        System.out.println("Method                      | Decompression Time | Overall Time | Throughput");
        System.out.println("----------------------------|-------------------|--------------|------------");
        System.out.printf("%-27s | %8.2f ms        | %8.2f ms  | %6.2f MB/s%n",
                         baseline.methodName,
                         baseline.decompressionTimeMs,
                         baseline.overallTimeMs,
                         baseline.throughputMBps);
        System.out.printf("%-27s | %8.2f ms        | %8.2f ms  | %6.2f MB/s%n",
                         contextReuse.methodName,
                         contextReuse.decompressionTimeMs,
                         contextReuse.overallTimeMs,
                         contextReuse.throughputMBps);
        
        // Performance improvement calculation
        double decompressionSpeedup = baseline.decompressionTimeMs / contextReuse.decompressionTimeMs;
        double overallSpeedup = baseline.overallTimeMs / contextReuse.overallTimeMs;
        
        System.out.println("\nDecompression Performance Improvement:");
        System.out.printf("Decompression time speedup: %.2fx%n", decompressionSpeedup);
        System.out.printf("Overall time speedup: %.2fx%n", overallSpeedup);
        System.out.printf("Throughput improvement: %.2f%%%n", 
                         (contextReuse.throughputMBps - baseline.throughputMBps) / 
                         baseline.throughputMBps * 100);
    }
    
    /**
     * Print overall performance summary for all tests
     */
    private static void printOverallSummary(CompressionResult baselineComp, 
                                           CompressionResult contextComp,
                                           DecompressionResult baselineDecomp, 
                                           DecompressionResult contextDecomp) {
        System.out.println("Operation    | Method        | Time (ms) | Throughput (MB/s) | Speedup");
        System.out.println("-------------|---------------|-----------|-------------------|--------");
        System.out.printf("Compression  | %-13s | %7.2f   | %13.2f     | %.2fx%n",
                         "Baseline", baselineComp.compressionTimeMs, 
                         baselineComp.throughputMBps, 1.0);
        System.out.printf("Compression  | %-13s | %7.2f   | %13.2f     | %.2fx%n",
                         "Context Reuse", contextComp.compressionTimeMs, 
                         contextComp.throughputMBps,
                         baselineComp.compressionTimeMs / contextComp.compressionTimeMs);
        System.out.printf("Decompression| %-13s | %7.2f   | %13.2f     | %.2fx%n",
                         "Baseline", baselineDecomp.decompressionTimeMs, 
                         baselineDecomp.throughputMBps, 1.0);
        System.out.printf("Decompression| %-13s | %7.2f   | %13.2f     | %.2fx%n",
                         "Context Reuse", contextDecomp.decompressionTimeMs, 
                         contextDecomp.throughputMBps,
                         baselineDecomp.decompressionTimeMs / contextDecomp.decompressionTimeMs);
        
        System.out.println("\nOverall Context Reuse Benefits:");
        System.out.printf("Compression improvement: %.2fx speedup, %.1f%% throughput gain%n",
                         baselineComp.compressionTimeMs / contextComp.compressionTimeMs,
                         (contextComp.throughputMBps - baselineComp.throughputMBps) / 
                         baselineComp.throughputMBps * 100);
        System.out.printf("Decompression improvement: %.2fx speedup, %.1f%% throughput gain%n",
                         baselineDecomp.decompressionTimeMs / contextDecomp.decompressionTimeMs,
                         (contextDecomp.throughputMBps - baselineDecomp.throughputMBps) / 
                         baselineDecomp.throughputMBps * 100);
    }
    
    /**
     * Verify that both compression and decompression work correctly with both methods
     */
    private static void verifyBothMethods(byte[] originalData) {
        try {
            // Test baseline compression + baseline decompression
            byte[] compressed1 = Zstd.compress(originalData, COMPRESSION_LEVEL);
            byte[] decompressed1 = Zstd.decompress(compressed1, ARRAY_SIZE);
            boolean baseline_baseline = java.util.Arrays.equals(originalData, decompressed1);
            
            // Test context compression + context decompression
            byte[] compressed2;
            byte[] decompressed2;
            try (ZstdCompressCtx compressCtx = new ZstdCompressCtx();
                 ZstdDecompressCtx decompressCtx = new ZstdDecompressCtx()) {
                compressCtx.setLevel(COMPRESSION_LEVEL);
                compressed2 = compressCtx.compress(originalData);
                decompressed2 = decompressCtx.decompress(compressed2, ARRAY_SIZE);
            }
            boolean context_context = java.util.Arrays.equals(originalData, decompressed2);
            
            // Test cross-compatibility: baseline compression + context decompression
            byte[] decompressed3;
            try (ZstdDecompressCtx decompressCtx = new ZstdDecompressCtx()) {
                decompressed3 = decompressCtx.decompress(compressed1, ARRAY_SIZE);
            }
            boolean baseline_context = java.util.Arrays.equals(originalData, decompressed3);
            
            // Test cross-compatibility: context compression + baseline decompression
            byte[] decompressed4 = Zstd.decompress(compressed2, ARRAY_SIZE);
            boolean context_baseline = java.util.Arrays.equals(originalData, decompressed4);
            
            System.out.printf("Baseline compress + Baseline decompress: %s%n", 
                             baseline_baseline ? "PASSED" : "FAILED");
            System.out.printf("Context compress + Context decompress: %s%n", 
                             context_context ? "PASSED" : "FAILED");
            System.out.printf("Baseline compress + Context decompress: %s%n", 
                             baseline_context ? "PASSED" : "FAILED");
            System.out.printf("Context compress + Baseline decompress: %s%n", 
                             context_baseline ? "PASSED" : "FAILED");
                             
            boolean allPassed = baseline_baseline && context_context && 
                               baseline_context && context_baseline;
            System.out.printf("Overall verification: %s%n", 
                             allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED");
        } catch (Exception e) {
            System.err.println("Verification failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Helper class to store compression results
     */
    private static class CompressionResult {
        final String methodName;
        final long totalOriginalSize;
        final long totalCompressedSize;
        final double compressionTimeMs;
        final double overallTimeMs;
        final double compressionRatio;
        final double throughputMBps;
        
        CompressionResult(String methodName, long totalOriginalSize, 
                         long totalCompressedSize, long compressionTimeNs, 
                         long overallTimeNs) {
            this.methodName = methodName;
            this.totalOriginalSize = totalOriginalSize;
            this.totalCompressedSize = totalCompressedSize;
            this.compressionTimeMs = compressionTimeNs / 1_000_000.0;
            this.overallTimeMs = overallTimeNs / 1_000_000.0;
            this.compressionRatio = (double) totalOriginalSize / totalCompressedSize;
            this.throughputMBps = (totalOriginalSize / (1024.0 * 1024.0)) / 
                                 (overallTimeMs / 1000.0);
        }
    }
    
    /**
     * Helper class to store decompression results
     */
    private static class DecompressionResult {
        final String methodName;
        final long totalDecompressedSize;
        final double decompressionTimeMs;
        final double overallTimeMs;
        final double throughputMBps;
        
        DecompressionResult(String methodName, long totalDecompressedSize, 
                           long decompressionTimeNs, long overallTimeNs) {
            this.methodName = methodName;
            this.totalDecompressedSize = totalDecompressedSize;
            this.decompressionTimeMs = decompressionTimeNs / 1_000_000.0;
            this.overallTimeMs = overallTimeNs / 1_000_000.0;
            this.throughputMBps = (totalDecompressedSize / (1024.0 * 1024.0)) / 
                                 (overallTimeMs / 1000.0);
        }
    }
}
