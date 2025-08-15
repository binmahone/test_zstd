# ZSTD Compression and Decompression Performance Comparison

This Maven project demonstrates and compares two ZSTD approaches using the zstd-jni library for both compression and decompression:

1. **Baseline**: Using `Zstd.compress()` and `Zstd.decompress()` static methods
2. **Context Reuse**: Using reusable `ZstdCompressCtx` and `ZstdDecompressCtx` for better performance

The program creates 100,000 random 64KB byte arrays and tests both compression and decompression using both methods to provide comprehensive performance comparison.

## Requirements

- Java 8 or higher
- Maven 3.x

## Dependencies

- `zstd-jni` (version 1.5.5-5) - Java Native Interface bindings for ZSTD compression

## Building and Running

### Compile the project:
```bash
mvn compile
```

### Run the performance comparison test:
```bash
mvn exec:java
```

### Alternative ways to run:
```bash
# Package as JAR and run
mvn package
java -cp target/classes:target/dependency/* com.example.ZstdCompressionTest

# Or run with explicit main class
mvn exec:java -Dexec.mainClass="com.example.ZstdCompressionTest"
```

## What the program does

1. **Data Generation**: Creates 100,000 random byte arrays, each 64KB in size
2. **Compression Tests**:
   - **Baseline**: Compresses all arrays using `Zstd.compress()` static method
   - **Context Reuse**: Compresses the same arrays using reusable `ZstdCompressCtx`
3. **Decompression Tests**:
   - **Baseline**: Decompresses all arrays using `Zstd.decompress()` static method
   - **Context Reuse**: Decompresses the same arrays using reusable `ZstdDecompressCtx`
4. **Performance Analysis**: Provides detailed comparison of:
   - Compression/Decompression time
   - Overall execution time  
   - Throughput (MB/s)
   - Performance improvement metrics
5. **Cross-Compatibility Verification**: Tests all combinations to ensure compatibility:
   - Baseline compress → Baseline decompress
   - Context compress → Context decompress
   - Baseline compress → Context decompress
   - Context compress → Baseline decompress

## Performance Results

Based on test runs, the context reuse approach shows significant performance improvements:

### Compression Performance
- **1.77x faster** compression time (3,798ms → 2,152ms)
- **76.18% higher** throughput (1,641 MB/s → 2,891 MB/s)

### Decompression Performance  
- **1.19x faster** decompression time (990ms → 829ms)
- **19.24% higher** throughput (6,264 MB/s → 7,469 MB/s)

### Overall Benefits
- **Identical compression quality** and correctness
- **Full cross-compatibility** between methods
- **Significant performance gains** for both operations

## Sample Output

```
ZSTD Compression and Decompression Performance Comparison
========================================================
Testing with 100000 arrays of 65536 bytes each...

=== COMPRESSION PERFORMANCE COMPARISON ===
Method                    | Compression Time | Overall Time | Throughput
--------------------------|------------------|--------------|------------
Baseline (Zstd.compress)  |  3797.71 ms      |  3808.40 ms  | 1641.11 MB/s
Context Reuse (ZstdCompressCtx) |  2151.56 ms      |  2161.66 ms  | 2891.30 MB/s

=== DECOMPRESSION PERFORMANCE COMPARISON ===
Method                      | Decompression Time | Overall Time | Throughput
----------------------------|-------------------|--------------|------------
Baseline (Zstd.decompress)  |   989.81 ms        |   997.80 ms  | 6263.79 MB/s
Context Reuse (ZstdDecompressCtx) |   829.09 ms        |   836.79 ms  | 7469.00 MB/s

=== OVERALL PERFORMANCE SUMMARY ===
Operation    | Method        | Time (ms) | Throughput (MB/s) | Speedup
-------------|---------------|-----------|-------------------|--------
Compression  | Baseline      | 3797.71   |       1641.11     | 1.00x
Compression  | Context Reuse | 2151.56   |       2891.30     | 1.77x
Decompression| Baseline      |  989.81   |       6263.79     | 1.00x
Decompression| Context Reuse |  829.09   |       7469.00     | 1.19x
```

## Key Benefits of Context Reuse

### Compression Benefits
- **1.77x Performance Boost**: Eliminates context creation/destruction overhead
- **76% Throughput Increase**: More efficient resource utilization
- **Resource Efficiency**: Reuses compression dictionaries and internal buffers

### Decompression Benefits  
- **1.19x Performance Boost**: Reduced context initialization overhead
- **19% Throughput Increase**: Optimized decompression pipeline
- **Memory Efficiency**: Reduces garbage collection pressure

### Overall Advantages
- **Scalability**: Performance gains increase with more operations
- **Cross-Compatibility**: All method combinations work seamlessly
- **Production Ready**: Significant benefits for high-throughput applications

Note: Since the input data is random, compression ratios are close to 1:1 as random data is not easily compressible. The performance comparison focuses on compression/decompression speed rather than compression effectiveness.
