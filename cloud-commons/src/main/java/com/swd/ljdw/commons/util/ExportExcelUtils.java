package com.swd.ljdw.commons.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.swd.ljdw.commons.easyexcel.CustomRowWriteHandler;
import com.swd.ljdw.commons.easyexcel.HeaderMergeStrategyHandler;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.ibatis.cursor.Cursor;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Consumer;
import java.util.stream.Collectors;


@Slf4j
public class ExportExcelUtils {
    public static void main(String[] args) {
        String tableHeads = "序号|0,0#设备名称|1,1#开始时间|2,2#结束时间|3,3#里程（km）|4,4#行驶时长|5,5#平均速度（km/h）|6,6#最高速度（km/h）|7,7#开始位置|8,8#结束位置|9,9";

        int totalRows = 1_000_000;

        long buildStart = System.currentTimeMillis();
        // 构造数据
        List<List<String>> values = new ArrayList<>(totalRows);
        for (int i = 0; i < totalRows; i++) {
            values.add(Arrays.asList(
                    String.valueOf(i + 1),
                    "R12L-F-664133",
                    "2025-10-13 17:30:02",
                    "2025-10-13 17:41:47",
                    "6.58",
                    "11分45秒",
                    "53km/h",
                    "108km/h",
                    "https://www.google.com/maps?",
                    "https://www.google.com/maps?"
            ));
        }
        long buildEnd = System.currentTimeMillis();
        String outDir = System.getProperty("user.home") + File.separator + "exports";
        File dir = new File(outDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String outPath = outDir + File.separator + "excel_million_rows.xlsx";

        long exportStart = System.currentTimeMillis();
        getExcelFileByEasyExcelList(tableHeads, values, outPath);

        long exportEnd = System.currentTimeMillis();
        File out = new File(outPath);
        System.out.println("构建数据耗时(ms): " + (buildEnd - buildStart));
        System.out.println("导出耗时(ms): " + (exportEnd - exportStart));
        System.out.println("导出文件路径: " + out.getAbsolutePath());
        System.out.println("导出文件大小(bytes): " + out.length());

        assert out.exists() && out.length() > 0;
    }
    
    private final static int AVAIL_PROCESSORS = Runtime.getRuntime().availableProcessors();
    private final static AtomicInteger threadNumber = new AtomicInteger(1);
    private static final int PAGE_SIZE = 5000;
    
    private static final ThreadPoolExecutor exportCustomThreadPool = new ThreadPoolExecutor(
            AVAIL_PROCESSORS + 1,
            (AVAIL_PROCESSORS << 2) + 1,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(200),
            r -> {
                Thread thread = new Thread(r, "exportCustom-" + threadNumber.getAndIncrement());
                thread.setUncaughtExceptionHandler((t, e) -> {
                    // 记录子线程异常
                    log.error("线程[" + t.getName() + "]抛出了异常：" + e.getMessage());
                });
                return thread;
                
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    /**
     * http下载excel文件
     *
     * @param response
     * @param fileName
     * @param values
     */
    public static void exportPosHisToExcel(HttpServletResponse response, String tableHeads, String fileName, List<String[]> values) {

        setHeaderAndFileName(response, fileName);
        exportPosHisToExcel(response, tableHeads, values);

    }

    /**
     * http下载excel文件
     */
    public static void exportPosHisToExcel(FileOutputStream pos, String tableHeads, String fileName, List<String[]> values) {
        exportPosHisToExcel(pos, tableHeads, values);
    }

    public static void exportPosHisToExcel(String filePath, String tableHeads, List<String[]> values){
        try(FileOutputStream fileOutputStream = new FileOutputStream(filePath)){
            exportPosHisToExcel(fileOutputStream, tableHeads, values);
        }catch (Exception e){
            throw new RuntimeException("导出异常");
        }
    }
    private static void exportPosHisToExcel(Object outputStream, String tableHeads, List<String[]> values) {
        try {
            OutputStream os = null;
            if (outputStream instanceof FileOutputStream){
                os = (FileOutputStream)outputStream;
            }else if(outputStream instanceof HttpServletResponse){
                os = ((HttpServletResponse)outputStream).getOutputStream();
            }else {
                return;
            }
            exportExcelByList(os, tableHeads, values.stream().map(Arrays::asList).collect(Collectors.toList()));
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常",e);
        }
    }

    public static void exportExcel(HttpServletResponse response, String fileName, List<String[]> values) {
        String tableHeads = "";
        if (!values.isEmpty()) {
            String[] tableHeaderArray = values.get(0);
            tableHeads = String.join("#", tableHeaderArray);
            values.remove(0);
        }
        exportExcel(response, fileName, tableHeads, values, false);
    }

    public static void exportExcel(HttpServletResponse response, String fileName, String tableHeads, List<String[]> values) {
        if (StringUtil.isBlank(tableHeads) && !values.isEmpty()) {
            String[] tableHeaderArray = values.get(0);
            tableHeads = String.join("#", tableHeaderArray);
            values.remove(0);
        }
        exportExcel(response, fileName, tableHeads, values, false);
    }

    /**
     * @param fileName 文件名称
     * @param isAppendTime 是否拼接日期
     * @author: saiuna
     * @Date: 2021/1/20  17:13
     */
    public static void exportExcel(HttpServletResponse response, String fileName, List<String[]> values, boolean isAppendTime) {
        String tableHeads = "";
        if (StringUtil.isBlank(tableHeads) && !values.isEmpty()) {
            String[] tableHeaderArray = values.get(0);
            tableHeads = String.join("#", tableHeaderArray);
            values.remove(0);
        }
        exportExcel(response, fileName, tableHeads, values, isAppendTime);
    }

    /**
     * @param isAppendTime 是否拼接日期
     * @param tableHeads 表头
     * @author: saiuna
     * @Date: 2021/1/20  17:13
     */
    public static void exportExcel(HttpServletResponse response, String fileName, String tableHeads, List<String[]> values, boolean isAppendTime) {
        setHeaderAndFileNameByEasyExcel(response, fileName, isAppendTime);
        try {
            List<List<String>> valueList = values.stream().map(Arrays::asList).collect(Collectors.toList());
            exportExcelByList(response.getOutputStream(), tableHeads, valueList);
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常");
        }
    }
    
    /**
     * 导出excel
     * @author: saiuna
     * @Date: 2020/9/29  13:40
     */
    public static void exportExcelByList(HttpServletResponse response, String tableHeads, String fileName, List<List<String>> values) {
        exportExcelByList(response, tableHeads, fileName, values, false);
    }

    /***
     * 导出excel
     * @param response
     * @param fileName
     * @param values
     * @param isAppendTime
     */
    public static void exportExcelByList(HttpServletResponse response, String fileName, List<List<String>> values, boolean isAppendTime) {
        exportExcelByList(response, null, fileName, values, isAppendTime);
    }

    /***
     * 导出excel
     * @param response
     * @param tableHeads 表头 为null则不设表头
     * @param fileName 文件名
     * @param values   List<List<String>> values
     * @param isAppendTime 是否拼接YMD时间
     */
    public static void exportExcelByList(HttpServletResponse response, String tableHeads, String fileName, List<List<String>> values, boolean isAppendTime) {
        setHeaderAndFileNameByEasyExcel(response, fileName, isAppendTime);
        // 创建工作薄
        try{
            if (StringUtil.isBlank(tableHeads) && !values.isEmpty()) {
                // 使用 # 拼接
                tableHeads = String.join("#", values.get(0));
                values.remove(0);
            }
            exportExcelByList(response.getOutputStream(), tableHeads, values);
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常");
        }
    }
    
    /**
     * 导出excel
     * @param fos 输出流
     * @param tableHeads 表头
     * @param values 数据内容
     */
    public static void exportExcelByList(OutputStream fos, String tableHeads, List<List<String>> values) {
        exportExcelByList(fos, tableHeads, values, null);
    }
    
    /**
     * 导出excel
     * @param fos 输出流
     * @param tableHeads 表头
     * @param values 数据内容
     * @param sheetName sheet名称
     */
    public static void exportExcelByList(OutputStream fos, String tableHeads, List<List<String>> values, String sheetName) {
        if (StringUtil.isBlank(tableHeads) && !values.isEmpty()) {
            // 使用 # 拼接
            tableHeads = String.join("#", values.get(0));
            values.remove(0);
        }
        List<List<String>> headers = getEasyExcelHeaders(tableHeads);
        
        long startTime = 0;
        // 创建工作薄
        try (ExcelWriter writer = EasyExcel.write(fos).registerWriteHandler(new CustomRowWriteHandler()).head(headers).build()){
            WriteSheet writeSheet = EasyExcel.writerSheet(StringUtil.isBlank(sheetName) ? "data" : sheetName).build();
            
            startTime = System.currentTimeMillis();
            
            // 流式写入（关闭前默认每次写入10000行）
            int pageOffset = 0;
            do {
                writer.write(values.subList(pageOffset, Math.min(pageOffset + PAGE_SIZE, values.size())), writeSheet);
                pageOffset = pageOffset + PAGE_SIZE;
            } while (pageOffset < values.size());
            writer.finish();
            long endTime = System.currentTimeMillis();
            log.info("导出excel时间: {} ms, 导出总数: {} 条", (endTime - startTime), values.size());
            
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常");
        }
    }
    
    public static <T> void exportExcelByStream(HttpServletResponse response, String tableHeads, String sheetName, Cursor<T> valueStream, Function<T, List<String>> getItems) {
        exportExcelByStream(response, false, tableHeads, sheetName, valueStream, getItems);
    }
    
    
    public static <T> void exportExcelByStream(HttpServletResponse response, boolean isAppendTime, String tableHeads, String sheetName, Cursor<T> valueStream, Function<T, List<String>> getItems) {
        try {
            setHeaderAndFileNameByEasyExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), isAppendTime);
            exportExcelByStream(response.getOutputStream(), tableHeads, sheetName, valueStream, getItems);
        } catch (IOException e) {
            log.error("导出任务失败:{}", e);
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 流式查询+导出excel
     * @param fos 输出流
     * @param tableHeads 表头
     * @param valueStream 数据查询的Stream流
     * @param getItems 实体类的操作方法
     * @param <T> 泛型
     */
    public static <T> void exportExcelByStream(OutputStream fos, String tableHeads, Cursor<T> valueStream, Function<T, List<String>> getItems) {
        exportExcelByStream(fos, tableHeads, null, valueStream, getItems);
    }
    
    /**
     * 流式查询+导出excel
     * @param fos 输出流
     * @param tableHeads 表头
     * @param valueStream 数据查询的Stream流
     * @param getItems 实体类的操作方法
     * @param sheetName sheet名称
     * @param <T> 泛型
     */
    public static <T> void exportExcelByStream(OutputStream fos, String tableHeads, String sheetName, Cursor<T> valueStream, Function<T, List<String>> getItems) {
        List<List<String>> headers = getEasyExcelHeaders(tableHeads);
        
        // 创建线程间的通信队列
        BlockingQueue<List<List<String>>> queue = new LinkedBlockingQueue<>(100);
        
        CountDownLatch latch = new CountDownLatch(2);
        
        // 生产者流式查询内容并生产数据
        exportCustomThreadPool.submit(() -> produceList(valueStream, getItems, queue, latch));
        
        // 消费者流式导出excel
        exportCustomThreadPool.submit(() -> consumer(fos, sheetName, headers, queue, latch));
        
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.info("导出任务退出失败:{}", e);
            throw new RuntimeException(e);
        }
    }

    public static void exportMultiSheetExcelByList(OutputStream fos, List<String> tableHeadList, List<List<List<String>>> valueList, List<String> sheetNameList) {
        int tableHeadSize = validate(tableHeadList, valueList, sheetNameList);

        try (ExcelWriter writer = EasyExcel.write(fos).build()) {
            for (int i = 0; i < tableHeadSize; i++) {
                String tableHead = tableHeadList.get(i);
                List<List<String>> value = valueList.get(i);
                String sheetName = sheetNameList.get(i);
                if (StringUtil.isBlank(tableHead) && !value.isEmpty()) {
                    tableHead = String.join("#", value.get(0));
                    value.remove(0);
                }
                List<List<String>> headers = getEasyExcelHeaders(tableHead);

                long startTime;
                try {
                    WriteSheet writeSheet = EasyExcel.writerSheet(StringUtil.isBlank(sheetName) ? "data" : sheetName)
                            .head(headers)
                            .registerWriteHandler(new CustomRowWriteHandler())
                            .registerWriteHandler(new HeaderMergeStrategyHandler(headers))
                            .build();
                    startTime = System.currentTimeMillis();
                    int pageOffset = 0;

                    do {
                        writer.write(value.subList(pageOffset, Math.min(pageOffset + PAGE_SIZE, value.size())), writeSheet);
                        pageOffset = pageOffset + PAGE_SIZE;
                    } while (pageOffset < value.size());
                    long endTime = System.currentTimeMillis();
                    log.info("导出excel时间: {} ms, 导出总数: {} 条", (endTime - startTime), value.size());
                } catch (Exception e) {
                    log.error("导出数据异常", e);
                    throw new RuntimeException("导出数据异常");
                }
            }
            writer.finish();
        }
    }

    /**
     * 以生产者回调的方式将批量数据流式写入到 Excel（EasyExcel），避免一次性加载全部数据到内存。
     * 生产者通过 sink.accept(batch) 逐批提交数据，方法内部负责写入与收尾。
     */
    public static void streamWriteExcel(OutputStream os, String tableHeads, String sheetName,
                                        Consumer<Consumer<List<List<String>>>> producer) {
        List<List<String>> headers = getEasyExcelHeaders(tableHeads);
        try (ExcelWriter writer = EasyExcel.write(os).registerWriteHandler(new CustomRowWriteHandler()).head(headers).build()) {
            WriteSheet writeSheet = EasyExcel.writerSheet(StringUtil.isBlank(sheetName) ? "data" : sheetName).build();
            AtomicInteger total = new AtomicInteger();
            long start = System.currentTimeMillis();
            Consumer<List<List<String>>> sink = batch -> {
                if (CollectionUtils.isEmpty(batch)) {
                    return;
                }
                writer.write(batch, writeSheet);
                total.addAndGet(batch.size());
            };
            producer.accept(sink);
            //当没有数据的时候，写入表头
            if (total.get() == 0) {
                writer.write(Collections.emptyList(), writeSheet);
            }
            writer.finish();
            long end = System.currentTimeMillis();
            log.info("生产者流式写入excel时间: {} ms, 写入总数: {} 条", (end - start), total.get());
        } catch (Exception e) {
            log.error("流式写入Excel异常", e);
            throw new RuntimeException("流式写入Excel异常", e);
        }
    }

    /**
     * 返回一个输入流（管道），后台线程通过生产者逐批写入 Excel 到输出端，调用方可一边读取一边上传，避免占用大量内存。
     */
    public static PipedInputStream getExcelInputStreamByProducer(String tableHeads, String sheetName,
                                                                 Consumer<Consumer<List<List<String>>>> producer) {
        try {
            PipedOutputStream pos = new PipedOutputStream();
            PipedInputStream pis = new PipedInputStream(pos, 128 * 1024);
            exportCustomThreadPool.submit(() -> {
                try (PipedOutputStream out = pos) {
                    streamWriteExcel(out, tableHeads, sheetName, producer);
                } catch (Exception e) {
                    log.error("生产者流式生成Excel失败", e);
                    try {
                        pos.close();
                    } catch (IOException ignored) {}
                }
            });
            return pis;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static int validate(List<String> tableHeadList, List<List<List<String>>> valueList, List<String> sheetNameList) {
        int tableHeadSize = CollectionUtils.size(tableHeadList);
        int valueSize = CollectionUtils.size(valueList);
        int sheetNameSize = CollectionUtils.size(sheetNameList);
        if (CollectionUtils.isEmpty(tableHeadList) || CollectionUtils.isEmpty(valueList) || CollectionUtils.isEmpty(sheetNameList)
                || tableHeadSize != valueSize
                || tableHeadSize != sheetNameSize
                || valueSize != sheetNameSize) {
            throw new RuntimeException("多sheet导出失败，数据大小非法，表头大小：" + tableHeadSize
                    + "，值大小：" + valueSize
                    + "，sheet大小：" + sheetNameSize);
        }
        return tableHeadSize;
    }
    
    /**
     * 消费者线程
     *
     * @param fos
     * @param sheetName
     * @param headers
     * @param queue
     * @param latch
     */
    private static void consumer(OutputStream fos, String sheetName, List<List<String>> headers, BlockingQueue<List<List<String>>> queue, CountDownLatch latch) {
        try (ExcelWriter writer = EasyExcel.write(fos).registerWriteHandler(new CustomRowWriteHandler()).head(headers).build()) {
            WriteSheet writeSheet = EasyExcel.writerSheet(StringUtil.isBlank(sheetName) ? "sheet" : sheetName).build();
            AtomicInteger size = new AtomicInteger();
            
            long startTime = System.currentTimeMillis();
            
            while (true) {
                List<List<String>> batch = queue.take();
                if (batch.isEmpty()) {
                    // 接收到结束标志
                    break;
                }
                writer.write(batch, writeSheet);
                size.addAndGet(batch.size());
            }
            
            // 结束导出资源
            writer.finish();
            
            long endTime = System.currentTimeMillis();
            log.info("流式导出excel时间: {} ms, 导出总数: {} 条", (endTime - startTime), size);
            
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常");
        } finally {
            latch.countDown();
        }
    }
    
    /**
     * 生产者线程
     *
     * @param <T>
     * @param valueStream
     * @param getItems
     * @param queue
     * @param latch
     */
    private static <T> void produceList(Cursor<T> valueStream, Function<T, List<String>> getItems, BlockingQueue<List<List<String>>> queue, CountDownLatch latch) {
        try {
            long cursorStartTime = System.currentTimeMillis();
            AtomicInteger size = new AtomicInteger();
            
            // 创建产品
            final List<List<String>>[] batch = new List[]{new ArrayList<>()};
            
            // 流式查询
            valueStream.forEach(t -> {
                List<String> items = getItems.apply(t);
                size.addAndGet(1);
                batch[0].add(items);
                
                if (batch[0].size() >= PAGE_SIZE) {
                    putBatch(queue, batch[0]);
                    batch[0] = new ArrayList<>();
                }
            });
            
            // 剩余数据
            if (!batch[0].isEmpty()) {
                putBatch(queue, batch[0]);
            }
            // 放置结束标记
            putBatch(queue, Collections.emptyList());
            long cursorEndTime = System.currentTimeMillis();
            log.info("流式查询总耗时: {} ms, 查询总数: {} 条", (cursorEndTime - cursorStartTime), size);
        } catch (Exception e) {
            log.info("流式查询失败:{}", e);
        } finally {
            latch.countDown();
        }
    }
    
    private static void putBatch(BlockingQueue<List<List<String>>> queue, List<List<String>> batch) {
        try {
            queue.put(batch);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    
    private static XSSFWorkbook createWorkbook(String tableHeads, List<List<String>> values) {
        // 创建工作薄
        try {
            XSSFWorkbook workbook = new XSSFWorkbook();
            // 创建工作表
            XSSFSheet sheet = workbook.createSheet("data");
            int headSize = 0;
            if (StringUtil.isNotBlank(tableHeads)) {
                // 以分号为换行
                String[] headLines = tableHeads.split("\\;");
                headSize = headLines.length;
                setTableHeader(headLines, sheet, workbook);
            }

            if (values.size() > 0){
                for (int row = 0; row < values.size(); row++) {
                    /** 行数 */
                    XSSFRow rows = sheet.createRow(row + headSize);
                    /** 列内容 */
                    List<String> line = values.get(row);
                    for (int col = 0; col < line.size(); col++) {
                        // 向工作表中添加数据
                        rows.createCell(col).setCellValue(line.get(col));
                    }
                }

                /** 调整自动适应宽度 */
                int cols = values.get(0).size();
                for (int i = 0; i < cols; i++) {
                    sheet.autoSizeColumn(i);
                }
            }
            return workbook;
        } catch (Exception e) {
            log.error("createWorkbook", e);
            throw new RuntimeException("createWorkbook");
        }
    }

    public static List<List<String>> getEasyExcelHeaders(String tableHeads) {
        // 创建工作薄内容对象
        List<List<String>> headers = new ArrayList<>();
        if (StringUtil.isNotBlank(tableHeads)) {
            // 以分号为换行
            String[] headLines = tableHeads.split(";");
            
            // 行级循环
            for (String headLine : headLines) {
                if (StringUtil.isBlank(headLine)) {
                    continue;
                }
                fillHeaders(headLine, headers);
            }
        }
        return headers;
    }
    
    private static void fillHeaders(String headLine, List<List<String>> headers) {
        String[] columns = headLine.split("#");
        
        // 列级循环
        for (int i = 0; i < columns.length; i++) {
            String column = columns[i];
            String[] split = column.split("\\|");
            // 第一个元素是列名
            String columnName = split[0];
            // 如果没有其他元素，则创造默认元素
            int columnIndex = i;
            int columnSize = 0;
            if (split.length >= 2) {
                String[] disposition = split[1].split(",");
                columnIndex = Integer.parseInt(disposition[0]);
                if (disposition.length >= 2) {
                    columnSize = Integer.parseInt(disposition[1]);
                }
            }
            checkListLength(columnSize + columnIndex + 1, headers);
            for (int j = columnIndex; j < columnSize + columnIndex + 1; j++) {
                headers.get(j).add(columnName);
            }
        }
    }
    
    /**
     * 检查集合长度
     * @param columnSize
     * @param headers
     */
    private static void checkListLength(int columnSize, List<List<String>> headers) {
        if (headers.size() < columnSize) {
            for (int i = headers.size(); i < columnSize; i++) {
                headers.add(new ArrayList<>());
            }
        }
    }

    /**
     * 获取excel输出流
     */
    public static ByteArrayOutputStream getExcelOutStreamByList(String tableHeads, List<List<String>> values) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            exportExcelByList(bos, tableHeads, values);
            return bos;
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常");
        }
    }
    
    /***
     * 获取excel的流
     * @param tableHeads 表头 为null则不设表头
     * @param values   List<List<String>> values
     */
    public static InputStream getExcelStreamByList(String tableHeads, List<List<String>> values) {
        // 创建工作薄（Poi）
        /*
        try(SXSSFWorkbook workbook = new SXSSFWorkbook (); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            // 创建工作表
            SXSSFSheet sheet = workbook.createSheet("data");
            int headSize = 0;
            if (StringUtil.isNotBlank(tableHeads)) {
                // 以分号为换行
                String[] headLines = tableHeads.split("\\;");
                headSize = headLines.length;
                setTableHeader(headLines, sheet, workbook);
            }

            // 创建数据行并设置字体和行高
            XSSFFont dataFont = (XSSFFont) workbook.createFont();
            dataFont.setFontName("Arial");
            dataFont.setFontHeightInPoints((short) 12);
            XSSFCellStyle dataCellStyle = (XSSFCellStyle) workbook.createCellStyle();
            dataCellStyle.setFont(dataFont);
            for (int row = 0; row < values.size(); row++) {
                //行数
                SXSSFRow rows = sheet.createRow(row + headSize);
                rows.setHeightInPoints(20);
                //列内容
                List<String> line = values.get(row);
                for (int col = 0; col < line.size(); col++) {
                    // 向工作表中添加数据
                    SXSSFCell cell = rows.createCell(col);
                    cell.setCellStyle(dataCellStyle);
                    cell.setCellValue(line.get(col) == null ? "" : line.get(col));

                }
            }
            workbook.write(bos);
        */
        try(ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            exportExcelByList(bos, tableHeads, values);
            return new ByteArrayInputStream(bos.toByteArray());
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常");
        }
    }

    /***
     * 获取excel的流
     * @param tableHeads 表头 为null则不设表头
     * @param values   List<List<String>> values
     */
    public static void getExcelFileByEasyExcelList(String tableHeads, List<List<String>> values,String path) {
        // 创建工作薄
        try(FileOutputStream bos = new FileOutputStream(path)) {
            exportExcelByList(bos, tableHeads, values, "data");
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常",e);
        }
    }

    /***
     * 获取excel的流
     * @param tableHeads 表头 为null则不设表头
     * @param values   List<List<String>> values
     */
    public static void getExcelFileByList(String tableHeads, List<List<String>> values,String path) {
        // 创建工作薄
        try(SXSSFWorkbook workbook = new SXSSFWorkbook ();
            FileOutputStream bos = new FileOutputStream(path)) {
            // 创建工作表
            SXSSFSheet sheet = workbook.createSheet("data");
            int headSize = 0;
            if (StringUtil.isNotBlank(tableHeads)) {
                // 以分号为换行
                String[] headLines = tableHeads.split("\\;");
                headSize = headLines.length;
                setTableHeader(headLines, sheet, workbook);
            }

            // 创建数据行并设置字体和行高
            XSSFFont dataFont = (XSSFFont) workbook.createFont();
            dataFont.setFontName("Arial");
            dataFont.setFontHeightInPoints((short) 12);
            XSSFCellStyle dataCellStyle = (XSSFCellStyle) workbook.createCellStyle();
            dataCellStyle.setFont(dataFont);
            for (int row = 0; row < values.size(); row++) {
                //行数
                SXSSFRow rows = sheet.createRow(row + headSize);
                rows.setHeightInPoints(20);
                //列内容
                List<String> line = values.get(row);
                for (int col = 0; col < line.size(); col++) {
                    // 向工作表中添加数据
                    SXSSFCell cell = rows.createCell(col);
                    cell.setCellStyle(dataCellStyle);
                    cell.setCellValue(line.get(col) == null ? "" : line.get(col));

                }
            }

            workbook.write(bos);
        } catch (Exception e) {
            log.error("导出数据异常", e);
            throw new RuntimeException("导出数据异常",e);
        }
    }

    private static void setTableHeader(String[] headLines, SXSSFSheet sheet, SXSSFWorkbook workbook) {
        for (int rowIndex = 0; rowIndex < headLines.length; rowIndex++) {
            String headLine = headLines[rowIndex];
            String[] headCols = headLine.split("\\#");
            SXSSFRow hssfRow = sheet.createRow(rowIndex);
            // 创建表头行并设置字体和行高
            hssfRow.setHeightInPoints(20);
            XSSFFont headerFont = (XSSFFont) workbook.createFont();
            headerFont.setFontName("Arial");
            headerFont.setFontHeightInPoints((short) 18);
            XSSFCellStyle headerCellStyle = (XSSFCellStyle) workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);

            for (int col = 0; col < headCols.length; col++) {
                String headCol = headCols[col];
                String[] contentCol = headCol.split("\\|");
                String[] colSpan = contentCol[1].split("\\,");
                int firstCol = Integer.parseInt(colSpan[0]);
                int lastCol = Integer.parseInt(colSpan[1]);
                if (lastCol > firstCol) {
                    sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, firstCol, lastCol));
                }
                SXSSFCell cell = hssfRow.createCell(firstCol);
                cell.setCellValue(contentCol[0]);
                cell.setCellStyle(headerCellStyle);
                //设置列宽
                sheet.setColumnWidth(col, 30 * 256);
            }
        }
    }


    /**
     * 设置头部格式，编码以及文件名称
     *
     * @author: saiuna
     * @Date: 2020/9/29  11:56
     */
    public static void setHeaderAndFileName(HttpServletResponse response, String fileName) {
        setHeaderAndFileNameByEasyExcel(response, fileName, false);
    }


    /**
     * 设置头部格式，编码以及文件名称
     *
     * @author: saiuna
     * @Date: 2020/9/29  11:56
     */
    public static void setHeaderAndFileName(HttpServletResponse response, String fileName,  boolean isAppendTme) {
        /** 头设置 */
        if (isAppendTme) {
            fileName = fileName + "_" + DateTimeUtil.getNowTimeYMD();
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        try {
            /** gb2312才能兼容所有浏览器 */
            response.setHeader("Content-Disposition", "attachment;filename="
                    + new String(fileName.getBytes("UTF-8"), "ISO8859-1") + ".xlsx");

//            response.setHeader("Content-Disposition", "attachment;filename=" +
//                    new String(fileName.getBytes("UTF-8"), "ISO8859-1") + ".xls");

        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        response.setCharacterEncoding("UTF-8");
    }
    
    /**
     * 设置头部格式，编码以及文件名称（采用EasyExcel）
     *
     * @author: wangyi
     * @Date: 2024/8/27  11:56
     */
    public static void setHeaderAndFileNameByEasyExcel(HttpServletResponse response, String fileName,  boolean isAppendTme) {
        /** 头设置 */
        if (isAppendTme) {
            fileName = fileName + "_" + DateTimeUtil.getNowTimeYMD();
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        try {
            /** gb2312才能兼容所有浏览器 */
            response.setHeader("Content-Disposition", "attachment;filename="
                    + new String(fileName.getBytes("UTF-8"), "ISO8859-1") + ".xlsx");
            
            //            response.setHeader("Content-Disposition", "attachment;filename=" +
            //                    new String(fileName.getBytes("UTF-8"), "ISO8859-1") + ".xls");
            
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        response.setCharacterEncoding("UTF-8");
    }

    /**
     * 设置 自定义excel 表头
     *
     * @author: saiuna
     * @Date: 2020/9/29  12:00
     */
    public static void setTableHeader(String[] headLines, XSSFSheet sheet, XSSFWorkbook workbook) {

//		String[] headLines = tableHeads.split("\\;");
        for (int rowIndex = 0; rowIndex < headLines.length; rowIndex++) {
            String headLine = headLines[rowIndex];
            String[] headCols = headLine.split("\\#");
            XSSFRow hssfRow = sheet.createRow(rowIndex);

            for (int col = 0; col < headCols.length; col++) {
                String headCol = headCols[col];
                String[] contentCol = headCol.split("\\|");
                String[] colSpan = contentCol[1].split("\\,");
                int firstCol = Integer.valueOf(colSpan[0]);
                int lastCol = Integer.valueOf(colSpan[1]);
                if (lastCol > firstCol) {
                    sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, firstCol, lastCol));
                }
                XSSFCell cell = hssfRow.createCell(firstCol);
                cell.setCellValue(contentCol[0]);
                if (rowIndex == 0) {
//						hssfRow.setHeight((short)500);//行高500/20=25
                    // 设置字体
                    XSSFFont font = workbook.createFont();
                    //字体高度
                    font.setFontHeightInPoints((short) 20);
                    //字体
                    font.setFontName("宋体");
                    //宽度
                    //font.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);

                    // 设置单元格类型
                    XSSFCellStyle cellStyle = workbook.createCellStyle();
                    cellStyle.setFont(font);
                    //水平布局：居中
                    cellStyle.setAlignment(HorizontalAlignment.CENTER);
                    cell.setCellStyle(cellStyle);
                } else {
                    // 设置字体
                    XSSFFont font = workbook.createFont();
                    font.setFontName("宋体");
                    // 设置单元格类型
                    XSSFCellStyle cellStyle = workbook.createCellStyle();
                    cellStyle.setFont(font);
                    cell.setCellStyle(cellStyle);
                }
            }
        }
    }
}
