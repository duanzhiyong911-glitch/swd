package com.swd.ljdw.commons.util;

import cn.hutool.core.io.FileUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.metadata.ReadSheet;
import org.springframework.http.HttpHeaders;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName : EasyExcelUtils
 * @Description : easyexcel 批导工具类
 * @Author : huangzhaokun
 */
public class EasyExcelUtils {

    public static <T> List<T> readExcel(MultipartFile file, Class<T> clazz) throws IOException {
        List<T> dataList = new ArrayList<>();

        // 获取上传文件的输入流
        InputStream inputStream = file.getInputStream();

        // EasyExcel读取Excel文件
        EasyExcel.read(inputStream, clazz, new AnalysisEventListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                // 每次读取一行数据时调用，将数据添加到List中
                dataList.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                // 读取完成后的操作，可以在这里进行一些后续处理
            }
        }).sheet().doRead();
        // 关闭输入流
        inputStream.close();
        return dataList;
    }



    public static void isHeader(MultipartFile file, Class clazz) throws IOException {
        // 获取上传文件的输入流
        InputStream inputStream = file.getInputStream();
        ReadSheet readSheet = EasyExcel.readSheet().head(clazz).build();
        ExcelReader excelReader = EasyExcel.read(inputStream).build();
        excelReader.read(readSheet);
        excelReader.finish();
    }

    public static <T> List<T> writeExcel(String fileName,String sheetName, List<T> dataList, Class<T> clazz) throws IOException {
        FileUtil.touch(fileName);
        EasyExcel.write(fileName, clazz).sheet(sheetName).doWrite(dataList);
        return null;
    }

    public static void prepareExcelResponse(HttpServletResponse response) throws UnsupportedEncodingException {
        prepareExcelResponse(response, "export_" + LocalDateTime.now().format(DateTimeUtil.FULL_DATE_TIME_FORMATTER));
    }

    public static void prepareExcelResponse(HttpServletResponse response, String fileName) throws UnsupportedEncodingException {
        fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + fileName + ".xlsx");
    }
}
