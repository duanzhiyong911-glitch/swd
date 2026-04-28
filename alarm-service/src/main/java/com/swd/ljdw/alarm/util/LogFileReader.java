package com.swd.ljdw.alarm.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * 日志文件读取工具类
 * 用于按行读取指定的 .log 文件并逐行交付给调用方
 *
 * <h3>使用示例</h3>
 * <pre>{@code
 * // 示例1: 逐行处理文件内容（内存友好，适合大文件）
 * List<Path> logFiles = Arrays.asList(Paths.get("app.log"), Paths.get("error.log"));
 * LogFileReader.readFiles(logFiles, line -> {
 *     // 处理每一行日志
 *     System.out.println("处理行: " + line);
 *     // 可以在这里进行解析、过滤、写入数据库等操作
 *     return false; // 返回 false 继续处理，返回 true 停止处理当前文件
 * });
 *
 * // 示例2: 统计所有文件的总行数
 * AtomicInteger totalLines = new AtomicInteger(0);
 * LogFileReader.readFiles(logFiles, line -> {
 *     totalLines.incrementAndGet();
 *     return false; // 继续处理所有行
 * });
 * System.out.println("总行数: " + totalLines.get());
 *
 * // 示例3: 使用 Stream API（需要手动关闭资源）
 * Path singleFile = Paths.get("app.log");
 * try (Stream<String> lines = LogFileReader.streamFile(singleFile)) {
 *     long errorCount = lines.filter(line -> line.contains("ERROR")).count();
 *     System.out.println("错误行数: " + errorCount);
 * }
 *
 * // 示例4: 并行处理多个文件
 * List<Path> largeLogFiles = getLargeLogFiles();
 * largeLogFiles.parallelStream().forEach(file -> {
 *     List<Path> singleFileList = Arrays.asList(file);
 *     LogFileReader.readFiles(singleFileList, line -> {
 *         processLine(line);
 *         return false; // 继续处理
 *     });
 * });
 * }</pre>
 *
 * <h3>性能特性</h3>
 * <ul>
 *   <li><b>内存效率</b>：使用 BufferedReader 逐行读取，内存使用量为 O(1)，不受文件大小影响</li>
 *   <li><b>I/O 效率</b>：默认缓冲区 8192 字节，减少系统调用次数；支持自定义缓冲区大小</li>
 *   <li><b>CPU 效率</b>：字符集转换仅在读取时进行，避免预处理开销</li>
 *   <li><b>容错性</b>：单个文件失败不影响其他文件处理</li>
 *   <li><b>串行处理</b>：文件按顺序处理，适合大多数日志分析场景</li>
 * </ul>
 *
 * <h3>性能优化建议</h3>
 * <ul>
 *   <li>对于大文件（GB 级）：使用 {@link #readFilesHighPerformance(List, Consumer)} 增大缓冲区</li>
 *   <li>对于多文件并发：调用方可使用 parallelStream() 并行处理文件列表</li>
 *   <li>对于简单过滤：优先使用 Predicate 而非 Stream，避免中间集合创建</li>
 *   <li>对于复杂分析：使用 Stream API，支持惰性求值和并行处理</li>
 * </ul>
 *
 * @author Assistant
 */
public final class LogFileReader {

    private static final Logger log = Logger.getLogger(LogFileReader.class.getName());

    private LogFileReader() {
        // 工具类，禁止实例化
    }

    // ========== Predicate 方式：支持中断读取 ==========

    /**
     * 【Predicate 方式】读取多个日志文件，使用默认 UTF-8 字符集
     * 特点：内存 O(1)，实时处理，适合大文件，支持多文件并行
     * 对每个文件按行读取并调用 Predicate 处理，每行文本不包含换行符
     * 如果 Predicate 返回 true，则停止读取当前文件
     * 如果某个文件读取失败，会记录错误并继续处理其他文件
     *
     * @param files         文件路径列表
     * @param lineProcessor 行处理器，每读取一行就会调用一次，返回 true 表示停止读取
     */
    public static void readFiles(List<Path> files, Predicate<String> lineProcessor) {
        readFiles(files, lineProcessor, StandardCharsets.UTF_8);
    }

    /**
     * 【Predicate 方式】读取多个日志文件，使用指定字符集
     * 特点：内存 O(1)，实时处理，适合大文件，支持多文件并行
     * 对每个文件按行读取并调用 Predicate 处理，每行文本不包含换行符
     * 如果 Predicate 返回 true，则停止读取当前文件
     * 如果某个文件读取失败，会记录错误并继续处理其他文件
     *
     * @param files         文件路径列表
     * @param lineProcessor 行处理器，每读取一行就会调用一次，返回 true 表示停止读取
     * @param charset       字符集
     */
    public static void readFiles(List<Path> files, Predicate<String> lineProcessor, Charset charset) {
        if (files == null || files.isEmpty()) {
            log.log(Level.WARNING, "[LOG_FILE_READER] 文件列表为空，无文件可读取");
            return;
        }

        for (Path file : files) {
            if (file == null) {
                log.log(Level.WARNING, "[LOG_FILE_READER] 发现空文件路径，跳过");
                continue;
            }

            readSingleFile(file, lineProcessor, charset);
        }
    }

    /**
     * 读取单个文件，提取方法以便重用和测试
     */
    private static void readSingleFile(Path file, Predicate<String> lineProcessor, Charset charset) {
        try (BufferedReader reader = Files.newBufferedReader(file, charset)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (lineProcessor.test(line)) {
                    break; // 如果返回 true，停止读取
                }
            }
            log.log(Level.FINE, "[LOG_FILE_READER] 成功读取文件: " + file);
        } catch (IOException e) {
            log.log(Level.SEVERE, "[LOG_FILE_READER] 读取文件失败: " + file + ", 错误: " + e.getMessage(), e);
            // 继续处理其他文件
        }
    }

    // ========== Stream 方式：惰性求值，支持行级并行 ==========

    /**
     * 【Stream 方式】将单个文件转换为 Stream，使用默认 UTF-8 字符集
     * 特点：惰性求值，内存 O(n)，支持函数式操作和行级并行
     * 注意：返回的 Stream 需要由调用方在使用后关闭，或在 try-with-resources 中使用
     *
     * @param file 文件路径
     * @return 文件行的 Stream
     * @throws IOException 如果文件读取失败
     */
    public static Stream<String> streamFile(Path file) throws IOException {
        return streamFile(file, StandardCharsets.UTF_8);
    }

    /**
     * 【Stream 方式】将单个文件转换为 Stream，使用指定字符集
     * 特点：惰性求值，内存 O(n)，支持函数式操作和行级并行
     * 注意：返回的 Stream 需要由调用方在使用后关闭，或在 try-with-resources 中使用
     *
     * @param file    文件路径
     * @param charset 字符集
     * @return 文件行的 Stream
     * @throws IOException 如果文件读取失败
     */
    public static Stream<String> streamFile(Path file, Charset charset) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        return Files.lines(file, charset);
    }

    // ========== 高性能版本：I/O 优化，适合大文件批量处理 ==========

    /**
     * 【高性能版本】读取多个日志文件，使用自定义缓冲区大小
     * 特点：I/O 效率最高，可自定义缓冲区，适合超大文件批量处理
     * 适合处理超大文件或需要更高性能的场景
     *
     * @param files         文件路径列表
     * @param lineProcessor 行处理器，返回 true 表示停止读取
     * @param charset       字符集
     * @param bufferSize    缓冲区大小（字节），默认 8192，增大可提高性能但增加内存使用
     */
    public static void readFilesHighPerformance(List<Path> files, Predicate<String> lineProcessor,
                                                Charset charset, int bufferSize) {
        if (files == null || files.isEmpty()) {
            log.log(Level.WARNING, "[LOG_FILE_READER] 文件列表为空，无文件可读取");
            return;
        }

        for (Path file : files) {
            if (file == null) {
                log.log(Level.WARNING, "[LOG_FILE_READER] 发现空文件路径，跳过");
                continue;
            }

            readSingleFileHighPerformance(file, lineProcessor, charset, bufferSize);
        }
    }

    /**
     * 【高性能版本】读取多个日志文件，使用默认缓冲区大小 8192
     * 特点：I/O 效率最高，适合大文件批量处理
     */
    public static void readFilesHighPerformance(List<Path> files, Predicate<String> lineProcessor, Charset charset) {
        readFilesHighPerformance(files, lineProcessor, charset, 8192);
    }

    /**
     * 【高性能版本】读取多个日志文件，使用默认 UTF-8 和缓冲区大小 8192
     * 特点：I/O 效率最高，适合大文件批量处理
     */
    public static void readFilesHighPerformance(List<Path> files, Predicate<String> lineProcessor) {
        readFilesHighPerformance(files, lineProcessor, StandardCharsets.UTF_8, 8192);
    }

    /**
     * 高性能单文件读取，使用自定义缓冲区大小的 BufferedReader
     */
    private static void readSingleFileHighPerformance(Path file, Predicate<String> lineProcessor,
                                                      Charset charset, int bufferSize) {
        try (BufferedReader reader = new BufferedReader(
                java.nio.file.Files.newBufferedReader(file, charset), bufferSize)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (lineProcessor.test(line)) {
                    break; // 如果返回 true，停止读取
                }
            }
            log.log(Level.FINE, "[LOG_FILE_READER] 成功读取文件: " + file);
        } catch (IOException e) {
            log.log(Level.SEVERE, "[LOG_FILE_READER] 读取文件失败: " + file + ", 错误: " + e.getMessage(), e);
        }
    }
}
