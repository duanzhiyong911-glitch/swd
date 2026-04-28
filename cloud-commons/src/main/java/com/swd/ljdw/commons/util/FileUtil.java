package com.swd.ljdw.commons.util;

import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.*;
import java.nio.channels.FileChannel;

@Slf4j
public class FileUtil {

    public static final String SEPARATOR = "/";

    public static final String FILE_EXT_DELIMITER = ".";

    /**
     * 写入二进制字符
     */
    public static void byteToFile(byte[] data, String path) {
        if (data.length < 3 || StringUtil.isBlank(path)) {
            return;
        }
        File file = new File(path);
        try {
            if (!file.exists()) {
                // 先得到文件的上级目录，并创建上级目录，在创建文件
                file.getParentFile().mkdir();
                file.createNewFile();
            }

            FileOutputStream outputStream = new FileOutputStream(file);
            outputStream.write(data, 0, data.length);
            outputStream.close();
        } catch (Exception ex) {
            log.info("byteToFile exception():" + ex);
        }
    }

    public static void byteToFile(byte[] data, String dir, String fileName) {
        if (data.length < 3 || StringUtil.isBlank(dir) || StringUtil.isBlank(fileName)) {
            return;
        }
        File dirFile = new File(dir);
        File file = new File(dir + fileName);
        try {
            if (!dirFile.exists()) {
                dirFile.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }

            FileOutputStream outputStream = new FileOutputStream(file);
            outputStream.write(data, 0, data.length);
            outputStream.close();
        } catch (Exception ex) {
            log.info("byteToFile exception():" + ex);
        }
    }


    public static void createFile(String dir, String fileName) {
        File dirFile = new File(dir);
        File file = new File(dir + fileName);
        try {
            if (!dirFile.exists()) {
                dirFile.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }

        } catch (Exception ex) {
            log.error("createFile exception:{}" + ex);
        }
    }

    public static void prepareFile(String dir, String name, long size) {
        File directory = new File(dir);

        // 如果目录不存在，则创建目录
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                log.error("无法创建目录: {}", dir);
                return;
            }
        }

        try (RandomAccessFile accessFile = new RandomAccessFile(dir + SEPARATOR + name, "rw")) {
            accessFile.setLength(size);
        } catch (IOException e) {
            log.error("创建文件失败,name={},size={}", name, size, e);
        }
    }

    public static boolean seekAndWrite(String dir, String name, long offset, byte[] content){
        try (RandomAccessFile accessFile = new RandomAccessFile(dir + SEPARATOR + name, "rw")) {
            accessFile.seek(offset);
            accessFile.write(content);
        } catch (IOException e) {
            log.error("写入文件失败,name={},offset={}", name, offset, e);
            return false;
        }
        return true;
    }

    public static void delFile(String fileName) {
        FileUtils.deleteQuietly(new File(fileName));
    }

    public static void writeChunkFile(String dir, String name, String chunk, byte[] content) {
        try (RandomAccessFile accessFile = new RandomAccessFile(dir + SEPARATOR + name + FILE_EXT_DELIMITER + chunk, "rw")) {
            accessFile.setLength(content.length);
            accessFile.write(content);
        } catch (IOException e) {
            log.error("创建文件失败,name={},chunk={}", name, chunk, e);
        }
    }

    public static void mergeChunkFile(String dir, String name, Integer chunkNum) {
        String fileName = dir + SEPARATOR + name;
        try (FileOutputStream fileOutputStream = new FileOutputStream(fileName, true);
             FileChannel outFileChannel = fileOutputStream.getChannel()) {
            for (int chunk = 0; chunk < chunkNum; chunk++) {
                String chunkFileName = fileName + FILE_EXT_DELIMITER + chunk;
                try (FileInputStream fileInputStream = new FileInputStream(chunkFileName);
                    FileChannel inFileChannel = fileInputStream.getChannel()) {
                    outFileChannel.transferFrom(inFileChannel, outFileChannel.position(), inFileChannel.size());
                } catch (IOException e) {
                    log.error("合并文件缺失,name={},chunkNum={},chunk={}", name, chunkNum, chunk, e);
                } finally {
                    delFile(chunkFileName);
                }
            }
        } catch (IOException e) {
            log.error("合并文件失败,name={},chunkNum={}", name, chunkNum, e);
        }
    }

    public static byte[] getChunkFileByteArray(String dir, String name, Integer chunkNum) {
        String fileName = dir + SEPARATOR + name;

        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            for (int chunk = 0; chunk < chunkNum; chunk++) {
                String chunkFileName = fileName + FILE_EXT_DELIMITER + chunk;
                try {
                    byte[] bytes = FileUtils.readFileToByteArray(new File(chunkFileName));
                    byteArrayOutputStream.write(bytes);
                } catch (IOException e) {
                    log.error("合并文件缺失,name={},chunkNum={},chunk={}", name, chunkNum, chunk, e);
                } finally {
                    delFile(chunkFileName);
                }
            }
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            // never reach here as java.io.ByteArrayOutputStream.close() never throws an IOException
            log.error("合并文件失败,name={},chunkNum={}", name, chunkNum, e);
            return null;
        }
    }
}
