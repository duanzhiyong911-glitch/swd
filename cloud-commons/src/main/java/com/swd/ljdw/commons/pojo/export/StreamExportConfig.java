package com.swd.ljdw.commons.pojo.export;

import com.swd.ljdw.commons.pojo.export.CursorWrapper;
import lombok.Data;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @Description 流式导出配置类
 * @Author AI Assistant
 * @Since 2024/1/1
 */
@Data
public class StreamExportConfig<T> {
    /**
     * 是否支持流式导出
     */
    private boolean streamSupport;
    
    /**
     * 游标数据供应器
     */
    private Supplier<CursorWrapper<T>> cursorSupplier;
    
    /**
     * 行数据转换器
     */
    private Function<List<T>, List<List<String>>> rowConverter;
    
    /**
     * 序列号生成器
     */
    private AtomicInteger serialNumber = new AtomicInteger(0);
} 