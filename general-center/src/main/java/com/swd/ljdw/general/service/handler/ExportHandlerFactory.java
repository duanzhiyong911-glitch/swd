package com.swd.ljdw.general.service.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.*;

/**
 * @Description 导出处理工厂
 * @Author ZCone
 * @Since 2023/7/4 14:54
 */
@Slf4j
@Component
public class ExportHandlerFactory {

    @Autowired
    private List<ExportHandler> exportHandlerList;

    /**
     * 导出处理器
     * 通过{@link ExportHandlerFactory#postConstruct()}初始化
     */
    private static Map<Integer, ExportHandler> exportHandlerMap;

    @PostConstruct
    private void postConstruct() {
        initExportHandlerMap();
    }

    private void initExportHandlerMap() {
        if (CollectionUtils.isEmpty(exportHandlerList)) {
            exportHandlerMap = Collections.emptyMap();
            return;
        }

        Map<Integer, ExportHandler> tempMap = new HashMap<>(exportHandlerList.size());
        for (ExportHandler exportHandler : exportHandlerList) {
            int exportType = exportHandler.handleExportType();
            ExportHandler usedExportHandler = tempMap.putIfAbsent(exportType, exportHandler);
            if (Objects.nonNull(usedExportHandler)) {
                log.info("导出任务类型{}处理器存在不同处理：已使用{}，未使用{}", exportType, usedExportHandler, exportHandler);
            }
        }
        exportHandlerMap = Collections.unmodifiableMap(tempMap);
    }

    public static ExportHandler getExportHandler(Integer exportType) {
        return exportHandlerMap.get(exportType);
    }

}
