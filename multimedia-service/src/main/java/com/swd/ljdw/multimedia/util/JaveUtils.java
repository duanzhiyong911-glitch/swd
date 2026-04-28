package com.swd.ljdw.multimedia.util;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import ws.schild.jave.Encoder;
import ws.schild.jave.EncoderException;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.Version;
import ws.schild.jave.encode.AudioAttributes;
import ws.schild.jave.encode.EncodingAttributes;
import ws.schild.jave.encode.VideoAttributes;
import ws.schild.jave.info.MultimediaInfo;
import ws.schild.jave.process.ProcessLocator;
import ws.schild.jave.process.ProcessWrapper;
import ws.schild.jave.process.ffmpeg.DefaultFFMPEGLocator;
import ws.schild.jave.process.ffmpeg.FFMPEGProcess;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public class JaveUtils {

    /**
     * wav 转 flac
     *
     * @param wavFilePath
     * @param flacFilePath
     * @return
     */
    public static boolean convertWavToFlac(String wavFilePath, String flacFilePath) {
        File source = new File(wavFilePath);
        File target = new File(flacFilePath);
        return convertWavToFlac(source, target);
    }

    /**
     * 音频格式转换
     *
     * @param source
     * @param target
     * @return
     */
    public static boolean audioFormatConvert(File source, File target, String inputFormat, String outputFormat) {
        boolean result = false;
        Encoder encoder = new Encoder();
        String sourcePath = source.getAbsolutePath();
        try {
            // 音频属性
            AudioAttributes audio = new AudioAttributes();
            audio.setCodec(outputFormat);

            // 编码属性
            EncodingAttributes attrs = new EncodingAttributes();
            // 设置输入格式
            attrs.setInputFormat(inputFormat);
            // 设置输出格式
            attrs.setOutputFormat(outputFormat);
            attrs.setAudioAttributes(audio);

            // 执行编码
            encoder.encode(new MultimediaObject(source, ThreadLocalFFMPEGLocator.getInstant()), target, attrs);
            result = true;
        } catch (Exception e) {
            LogUtil.error("文件：" + sourcePath + "，转换出错:" + e);
            e.printStackTrace();
            if (e instanceof EncoderException) {
                String executablePath = ThreadLocalFFMPEGLocator.getInstant().getExecutablePath();
                File file = new File(executablePath);
                if (!file.exists()) {
                    LogUtil.info("文件：" + sourcePath + "，ffmpeg可执行文件:" + executablePath + " 不存在，触发错误补偿机制，重新创建ffmpeg文件.");
                    // 覆盖原有ffmpeg实例
                    ThreadLocalFFMPEGLocator.THREAD_LOCAL.set(new ThreadLocalFFMPEGLocator());
                    result = audioFormatConvertTry(source, target, inputFormat, outputFormat);
                }
            }
        }
        return result;
    }

    /**
     * 录音转码错误补偿
     *
     * @param source
     * @param target
     * @param inputFormat
     * @param outputFormat
     * @return
     */
    public static boolean audioFormatConvertTry(File source, File target, String inputFormat, String outputFormat) {
        boolean result = false;
        Encoder encoder = new Encoder();
        String sourcePath = source.getAbsolutePath();
        try {
            // 音频属性
            AudioAttributes audio = new AudioAttributes();
            audio.setCodec(outputFormat);

            // 编码属性
            EncodingAttributes attrs = new EncodingAttributes();
            // 设置输入格式
            attrs.setInputFormat(inputFormat);
            // 设置输出格式
            attrs.setOutputFormat(outputFormat);
            attrs.setAudioAttributes(audio);

            // 执行编码
            encoder.encode(new MultimediaObject(source, ThreadLocalFFMPEGLocator.getInstant()), target, attrs);
            result = true;
            LogUtil.info("文件：{}，ffmpeg文件不存在错误补偿：重新创建ffmpeg文件,文件转码成功! ", sourcePath);
        } catch (Exception e) {
            e.printStackTrace();
            LogUtil.error("文件：" + sourcePath + "，错误补偿失败！:" + e);
        }
        return result;
    }

    /**
     * wav 转 flac
     *
     * @param source
     * @param target
     * @return
     */
    public static boolean convertWavToFlac(File source, File target) {
        boolean result = false;
        Encoder encoder = new Encoder();
        try {
            // Audio Attributes
            AudioAttributes audio = new AudioAttributes();
            audio.setCodec("flac");

            // Encoding attributes
            EncodingAttributes attrs = new EncodingAttributes();
            // Set the input format
            attrs.setInputFormat("wav");
            // Set the output format
            attrs.setOutputFormat("flac");
            attrs.setAudioAttributes(audio);

            // Perform encoding
            encoder.encode(new MultimediaObject(source, ThreadLocalFFMPEGLocator.getInstant()), target, attrs);
            result = true;
        } catch (Exception e) {
            e.printStackTrace();
            LogUtil.error("Error converting file: " + e.getMessage());
        }
        return result;
    }

    /**
     * 合并ogg录音文件
     *
     * @param sourceFiles
     * @param targetFile
     * @param tempFilePath
     * @return
     */
    public static boolean mergeOggFiles(List<File> sourceFiles, File targetFile, String tempFilePath) {
        boolean result = false;

        if (sourceFiles.size() == 1) {
            return true;
        }
        // 创建临时文件
        File mergeTempFile = new File(tempFilePath);
        String mergeTempFileName = mergeTempFile.getAbsolutePath();
        try {
            try (FileWriter writer = new FileWriter(mergeTempFile, false)) {
                for (File sourceFile : sourceFiles) {
                    writer.write("file '" + sourceFile.getAbsolutePath() + "'\n");
                }
            }

            ProcessLocator instant = ThreadLocalFFMPEGLocator.getInstant();
            String ffmpegPath = instant.getExecutablePath();

            // 构建 FFmpeg 合并命令
            String command = String.format("%s -f concat -safe 0 -i %s -c copy %s",
                    ffmpegPath,
                    mergeTempFileName,
                    targetFile.getAbsolutePath());
            LogUtil.debug("ffmpeg 执行合并命令：{}", command);
            // 使用 ProcessBuilder 执行命令
            ProcessBuilder processBuilder = new ProcessBuilder(command.split(" "));
            Process process = processBuilder.start();
            // 此处会阻塞
//            int exitCode = process.waitFor();
//            if (exitCode == 0) {
//                result = true;
//            } else {
//                LogUtil.error("FFmpeg 合并 OGG 文件失败，退出代码：" + exitCode);
//            }

            boolean exitCodeRes = process.waitFor(5, TimeUnit.MINUTES);
            if (exitCodeRes) {
                result = true;
            } else {
                LogUtil.error("FFmpeg 合并 OGG 文件失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            LogUtil.error("录音合并 OGG 文件失败: ", e);
        } finally {
            // 删除临时的列表文件
            if (mergeTempFile.exists()) {
                mergeTempFile.delete();
                LogUtil.info("删除临时文件成功,删除文件：{}", mergeTempFileName);
            }
        }
        return result;
    }


    public static boolean convert(String localFilePath, String targetPath) {
        boolean result = false;
        //Encode
        Encoder encoder = new Encoder(ThreadLocalFFMPEGLocator.getInstant());
        try {
            File source = new File(localFilePath);
            File target = new File(targetPath);

            //Audio Attributes
            AudioAttributes audio = new AudioAttributes();
            audio.setCodec("libmp3lame");
            audio.setBitRate(16000);

            //Encoding attributes
            EncodingAttributes attrs = new EncodingAttributes();
            attrs.setOutputFormat("mp3");
            attrs.setAudioAttributes(audio);

            encoder.encode(new MultimediaObject(source, ThreadLocalFFMPEGLocator.getInstant()), target, attrs);
            result = true;
        } catch (Exception e) {
            log.error("JaveUtils.convert failed;localFilePath={},targetPath={},异常={}", localFilePath, targetPath, e.getMessage());
        } finally {
            encoder.abortEncoding();
        }

        return result;
    }

    public static MultimediaInfo getInfo(String path) {
        MultimediaObject multimediaObject = new MultimediaObject(new File(path), ThreadLocalFFMPEGLocator.getInstant());
        try {
            return multimediaObject.getInfo();
        } catch (EncoderException e) {
            log.error("JaveUtils.getInfo failed;path={}", path, e);
            return null;
        }
    }

    /**
     * 转换文件格式
     *
     * @param localFilePath
     * @param targetPath
     * @return
     */
    public static String convert2H264(String localFilePath, String targetPath) {
        boolean isDone = false;
        ProcessLocator instant = ThreadLocalFFMPEGLocator.getInstant();
        Encoder encoder = new Encoder(instant);
        try {
            File source = new File(localFilePath);
            File target = new File(targetPath);

            AudioAttributes audioAttributes = new AudioAttributes();
            audioAttributes.setCodec(AudioAttributes.DIRECT_STREAM_COPY);
            VideoAttributes videoAttributes = new VideoAttributes();
            videoAttributes.setCodec("libx264");
            EncodingAttributes attrs = new EncodingAttributes();
            attrs.setOutputFormat("mp4");
            attrs.setVideoAttributes(videoAttributes);
            attrs.setAudioAttributes(audioAttributes);

            //2. 记录完整命令和文件信息
            encoder.encode(new MultimediaObject(source, instant), target, attrs);
            isDone = true;
        } catch (Exception e) {
            log.error("JaveUtils.convert2H264 failed;localFilePath={},targetPath={},异常={}", localFilePath, targetPath, e.getMessage());
        } finally {
            encoder.abortEncoding();
        }
        if (isDone) {
            FileUtil.delFile(localFilePath);
            return targetPath;
        } else {
            FileUtil.delFile(targetPath);
            return localFilePath;
        }
    }


    /**
     * 仅重新封装为MP4格式（不重新编码）
     */
    public static String repackageToMP4(String localFilePath, String targetPath) {
        boolean isDone = false;
        Encoder encoder = new Encoder(ThreadLocalFFMPEGLocator.getInstant());
        try {
            File source = new File(localFilePath);
            File target = new File(targetPath);

            AudioAttributes audioAttributes = new AudioAttributes();
            audioAttributes.setCodec(AudioAttributes.DIRECT_STREAM_COPY);
            VideoAttributes videoAttributes = new VideoAttributes();
            videoAttributes.setCodec(VideoAttributes.DIRECT_STREAM_COPY); // 直接复制视频流

            EncodingAttributes attrs = new EncodingAttributes();
            attrs.setOutputFormat("mp4");
            attrs.setVideoAttributes(videoAttributes);
            attrs.setAudioAttributes(audioAttributes);

            encoder.encode(new MultimediaObject(source, ThreadLocalFFMPEGLocator.getInstant()), target, attrs);
            isDone = true;
        } catch (Exception e) {
            log.error("JaveUtils.repackageToMP4 failed;localFilePath={},targetPath={},异常={}", localFilePath, targetPath, e.getMessage());
        } finally {
            encoder.abortEncoding();
        }

        if (isDone) {
            FileUtil.delFile(localFilePath);
            return targetPath;
        } else {
            FileUtil.delFile(targetPath);
            return localFilePath;
        }
    }

    /**
     * 检查是否是有效文件
     *
     * @param file
     * @param localFilePath
     * @param info
     * @return
     */
    public static boolean isValidVideoFile(File file, String localFilePath, MultimediaInfo info) {
        try {
            if (info == null) {
                log.warn("无法解析文件信息，文件可能损坏或格式不支持，文件地址: {}", localFilePath);
                return false;
            }
            // 检查是否为视频文件
            if (info.getVideo() == null) {
                log.warn("文件不是视频文件或没有视频流，跳过转码: {}", localFilePath);
                return false;
            }
            long duration = info.getDuration();
            // 如果能读到 duration，则说明是有效视频
            if (duration <= 0) {
                log.error("ffprobe 未返回有效时长，文件可能损坏: {}", localFilePath);
                return false;
            }
            log.info("ffprobe 预检通过，文件: {}, 大小: {}KB, 时长: {}",
                    localFilePath,
                    file.length() / 1024,
                    duration);
            return true;
        } catch (Exception e) {
            log.error("ffprobe 执行异常: {}", e.getMessage());
            return true;
        }

    }

    /**
     * 视频文件是否为 H264编码
     *
     * @param localFilePath
     * @param info
     * @return
     */
    public static boolean videoFileIsH264Codec(String localFilePath, MultimediaInfo info) {
        // 检查视频编码格式
        String videoDecoder = info.getVideo().getDecoder();
        if (videoDecoder != null) {
            String lowerDecoder = videoDecoder.toLowerCase();
            log.info("视频编码格式: {}, 文件: {}", videoDecoder, localFilePath);

            // 判断是否已经是 H.264 编码
            return isH264Codec(lowerDecoder);
        }
        return false;
    }

    /**
     * 容器格式是否为 MP4
     *
     * @param localFilePath
     * @param info
     * @return
     */
    public static boolean isMp4VideoFormat(String localFilePath, MultimediaInfo info) {
        // 检查容器格式是否为 mp4
        String format = info.getFormat();
        if (format != null) {
            String lowerFormat = format.toLowerCase();
            // ffprobe 会把基于 ISO-BMFF 的容器标成 mov，mp4 也是同一族；这里一并视为 mp4 容器
            // AVE 的 info.getFormat() 只取第一个标识，所以返回 mov。但这串其实表示“容器是 ISO-BMFF 家族，兼容 mov/mp4/m4a...
            if (lowerFormat.contains("mp4") || lowerFormat.contains("mov") || lowerFormat.contains("isom")) {
                log.info("文件已经是 H.264 编码且容器格式为 MP4/MOV（ISO-BMFF），智能跳过转码: {}，探测到格式: {}",
                        localFilePath, format);
                return true;
            }
        }
        log.info("当前文件：{} 当前文件格式：{}，非mp4/mov容器，需转码", localFilePath, format);
        return false;
    }


    @Nullable
    public static boolean preValidVideoFileCheck(String localFilePath,MultimediaInfo info) {
        File source = new File(localFilePath);
        if (!source.exists()) {
            log.error("文件不存在，跳过转码: {}", localFilePath);
            return false;
        }
        if (!source.canRead()) {
            log.error("文件不可读，跳过转码: {}", localFilePath);
            return false;
        }
        if (source.length() == 0) {
            log.error("文件大小为0，跳过转码: {}", localFilePath);
            return false;
        }
//        String fileName = source.getName();
//        String ext = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
//        List<String> validExt = Arrays.asList("mp4", "avi", "mkv", "mov", "wmv", "flv", "webm");
//        if (!validExt.contains(ext)) {
//            log.warn("文件：{} 不支持的视频格式: {}, 建议使用 mp4/avi/mkv 等", localFilePath, ext);
//            return false;
//        }

        if (info == null) {
            log.warn("无法解析文件信息，文件可能损坏或格式不支持，文件地址: {}", localFilePath);
            return false;
        }

        // 检查是否为视频文件
        if (info.getVideo() == null) {
            log.warn("文件不是视频文件或没有视频流，跳过转码: {}", localFilePath);
            return false;
        }

        // 如果能读到 duration，则说明是有效视频
        long duration = info.getDuration();
        if (duration <= 0) {
            log.error("ffprobe 未返回有效时长，文件可能损坏: {}", localFilePath);
            return false;
        }

        log.info("ffprobe 预检通过，文件: {}, 大小: {}KB, 时长: {}",
                localFilePath,
                source.length() / 1024,
                duration);
        return true;
    }

    /**
     * 判断是否为 H.264 编码格式
     *
     * @param codec 编码格式字符串（已转换为小写）
     * @return 是否为 H.264 编码
     */
    private static boolean isH264Codec(String codec) {
        if (codec == null || codec.isEmpty()) {
            return false;
        }
        // H.264 的常见编码标识
        return codec.contains("h264") ||
                codec.contains("avc") ||
                codec.equals("libx264") ||
                codec.contains("x264") ||
                codec.equals("avc1") ||
                codec.contains("avc1");
    }

    /**
     * 和{@link DefaultFFMPEGLocator}仅有的差别是：
     * 通过{@link ThreadLocalFFMPEGLocator#ATOMIC_LONG}改变dirFolder变量
     * 并使用{@link ThreadLocal}保存及获取
     * 从而控制每个线程对应不同的ffmpeg执行文件
     * <p/>
     * <b>需要避免过多线程使用此类实例</b>
     * <p/>
     *
     * @see DefaultFFMPEGLocator
     */
    @SuppressWarnings("AlibabaClassNamingShouldBeCamel")
    static class ThreadLocalFFMPEGLocator implements ProcessLocator {
        private static final AtomicLong ATOMIC_LONG = new AtomicLong();

        public static final ThreadLocal<ProcessLocator> THREAD_LOCAL = ThreadLocal.withInitial(ThreadLocalFFMPEGLocator::new);

        private final String path;

        private ThreadLocalFFMPEGLocator() {
            String os = System.getProperty("os.name").toLowerCase();
            boolean isWindows = os.contains("windows");
            boolean isMac = os.contains("mac");
            log.debug("Os name is <{}> isWindows: {} isMac: {}", os, isWindows, isMac);

            // Dir Folder
            File dirFolder = new File(System.getProperty("java.io.tmpdir"), "jave" + ATOMIC_LONG.getAndIncrement() + "/");
            if (!dirFolder.exists()) {
                log.debug(
                        "Creating jave temp folder to place executables in <{}>", dirFolder.getAbsolutePath());
                dirFolder.mkdirs();
            } else {
                log.debug("Jave temp folder exists in <{}>", dirFolder.getAbsolutePath());
            }

            // -----------------ffmpeg executable export on disk.-----------------------------
            String suffix = isWindows ? ".exe" : (isMac ? "-osx" : "");
            String arch = System.getProperty("os.arch");

            // File
            File ffmpegFile = new File(dirFolder, "ffmpeg-" + arch + "-" + Version.getVersion() + suffix);
            log.debug("Executable path: {}", ffmpegFile.getAbsolutePath());

            // Check the version of existing .exe file
            if (ffmpegFile.exists()) {
                // OK, already present
                log.debug("Executable exists in <{}>", ffmpegFile.getAbsolutePath());
            } else {
                log.debug("Need to copy executable to <{}>", ffmpegFile.getAbsolutePath());
                copyFile("ffmpeg-" + arch + suffix, ffmpegFile);
            }

            // Need a chmod?
            if (!isWindows) {
                try {
                    Runtime.getRuntime().exec(new String[]{"/bin/chmod", "755", ffmpegFile.getAbsolutePath()});
                } catch (IOException e) {
                    log.error("Error setting executable via chmod", e);
                }
            }

            // Everything seems okay
            path = ffmpegFile.getAbsolutePath();
            if (ffmpegFile.exists()) {
                log.debug("ffmpeg executable found: {}", path);
            } else {
                log.error("ffmpeg executable NOT found: {}", path);
            }
        }

        @Override
        public String getExecutablePath() {
            return path;
        }

        /**
         * Copies a file bundled in the package to the supplied destination.
         *
         * @param path The name of the bundled file.
         * @param dest The destination.
         * @throws RuntimeException If an unexpected error occurs.
         */
        private void copyFile(String path, File dest) {
            String resourceName = "nativebin/" + path;
            try {
                log.debug("Copy from resource <{}> to target <{}>", resourceName, dest.getAbsolutePath());
                InputStream is = getClass().getResourceAsStream(resourceName);
                if (is == null) {
                    // Use this for Java 9+ only if required
                    resourceName = "ws/schild/jave/nativebin/" + path;
                    log.debug(
                            "Alternative copy from SystemResourceAsStream <{}> to target <{}>",
                            resourceName,
                            dest.getAbsolutePath());
                    is = ClassLoader.getSystemResourceAsStream(resourceName);
                }
                if (is == null) {
                    // Use this for spring boot with different class loaders
                    resourceName = "ws/schild/jave/nativebin/" + path;
                    log.debug(
                            "Alternative copy from Thread.currentThread().getContextClassLoader() <{}> to target <{}>",
                            resourceName,
                            dest.getAbsolutePath());
                    ClassLoader classloader = Thread.currentThread().getContextClassLoader();
                    is = classloader.getResourceAsStream(resourceName);
                }

                if (is != null) {
                    if (copy(is, dest.getAbsolutePath())) {
                        if (dest.exists()) {
                            log.debug("Target <{}> exists", dest.getAbsolutePath());
                        } else {
                            log.error("Target <{}> does not exist", dest.getAbsolutePath());
                        }
                    } else {
                        log.error("Copy resource to target <{}> failed", dest.getAbsolutePath());
                    }
                    try {
                        is.close();
                    } catch (IOException ioex) {
                        log.warn("Error in closing input stream", ioex);
                    }
                } else {
                    log.error("Could not find ffmpeg platform executable in resources for <{}>", resourceName);
                }
            } catch (NullPointerException ex) {
                log.error(
                        "Could not find ffmpeg executable for {} is the correct platform jar included?",
                        resourceName);
                throw ex;
            }
        }

        /**
         * Copy a file from source to destination.
         *
         * @param source      The name of the bundled file.
         * @param destination the destination
         * @return True if succeeded , False if not
         */
        private boolean copy(InputStream source, String destination) {
            boolean success = true;

            try {
                Files.copy(source, Paths.get(destination), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                log.error("Cannot write file " + destination, ex);
                success = false;
            }

            return success;
        }

        @Override
        public ProcessWrapper createExecutor() {
            return new FFMPEGProcess(getExecutablePath());
        }

        public static ProcessLocator getInstant() {
            return THREAD_LOCAL.get();
        }
    }


}
