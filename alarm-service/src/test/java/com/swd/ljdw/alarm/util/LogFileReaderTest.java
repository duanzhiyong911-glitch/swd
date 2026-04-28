package com.swd.ljdw.alarm.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LogFileReader 单元测试
 * 使用 C:\Users\zch\Downloads\data 目录下的测试文件
 */
class LogFileReaderTest {

    private static final Path TEST_DATA_DIR = Paths.get("C:", "Users", "zch", "Downloads", "data");

    private Path testFile1;
    private Path testFile2;
    private Path emptyFile;
    private Path nonExistentFile;

    @BeforeEach
    void setUp() {
        // 直接构造文件路径，无需创建实际文件
        testFile1 = TEST_DATA_DIR.resolve("860014093160885.log");
        testFile2 = TEST_DATA_DIR.resolve("863010000290127.log");
        emptyFile = TEST_DATA_DIR.resolve("emptyFile.log");
        nonExistentFile = TEST_DATA_DIR.resolve("nonexistent.log");
    }

    // ========== Consumer 方式测试 ==========
    @Test
    void testReadFiles_WithValidFiles_ShouldProcessAllLines() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> files = Arrays.asList(testFile1, testFile2);
        LogFileReader.readFiles(files, collectedLines::add);
        System.out.println(collectedLines);
        System.out.println(collectedLines.size());
    }

    @Test
    void testReadFiles_WithEmptyFileList_ShouldNotProcess() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> emptyFileList = new ArrayList<>();

        LogFileReader.readFiles(emptyFileList, collectedLines::add);
        System.out.println(collectedLines);
        System.out.println(collectedLines.size());
    }

    @Test
    void testReadFiles_WithNullFileList_ShouldNotProcess() {
        List<String> collectedLines = new ArrayList<>();
        LogFileReader.readFiles(null, collectedLines::add);
        System.out.println(collectedLines);
        System.out.println(collectedLines.size());

    }

    @Test
    void testReadFiles_WithEmptyFile_ShouldProcessEmpty() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> files = Arrays.asList(emptyFile);

        LogFileReader.readFiles(files, collectedLines::add);

        System.out.println(collectedLines);
        System.out.println(collectedLines.size());
    }

    @Test
    void testReadFiles_WithNullFileInList_ShouldSkipNullFile() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> files = Arrays.asList(testFile1, null, testFile2);

        LogFileReader.readFiles(files, collectedLines::add);

        // 应该只处理有效的文件
        System.out.println(collectedLines);
        System.out.println(collectedLines.size());
    }

    @Test
    void testReadFiles_WithNonExistentFile_ShouldContinueProcessing() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> files = Arrays.asList(testFile1, nonExistentFile, testFile2);

        // 不应该抛出异常，应该继续处理其他文件
        LogFileReader.readFiles(files, collectedLines::add);

        // 应该只处理存在的文件
        System.out.println(collectedLines);
        System.out.println(collectedLines.size());
    }

    // ========== 高性能版本测试 ==========
    @Test
    void testReadFilesHighPerformance_WithValidFiles_ShouldProcessAllLines() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> files = Arrays.asList(testFile1, testFile2);

        LogFileReader.readFilesHighPerformance(files, collectedLines::add);
        System.out.println(collectedLines);
    }

    @Test
    void testReadFilesHighPerformance_WithCustomBufferSize_ShouldWork() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> files = Arrays.asList(testFile1);

        LogFileReader.readFilesHighPerformance(files, collectedLines::add, StandardCharsets.UTF_8, 16384);

        assertEquals(3, collectedLines.size());
    }

    @Test
    void testReadFiles_WithCustomCharset_ShouldWork() {
        List<String> collectedLines = new ArrayList<>();
        List<Path> files = Arrays.asList(testFile1);

        LogFileReader.readFiles(files, collectedLines::add, StandardCharsets.UTF_8);
        System.out.println(collectedLines);
    }


}
