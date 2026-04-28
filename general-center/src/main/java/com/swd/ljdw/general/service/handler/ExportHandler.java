package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;

import java.util.List;

/**
 * @Description 导出处理类
 * @Author ZCone
 * @Since 2023/7/3 13:34
 */
public interface ExportHandler {

    int handleExportType();

    ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList);

    ExportHandler DEFAULT = new DefaultExportHandler();

    class DefaultExportHandler implements ExportHandler {

        private DefaultExportHandler(){}

        @Override
        public int handleExportType() {
            return ExportTaskConstant.ExportType.DEFAULT;
        }

        @Override
        public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
            return new ExportHandleResult();
        }

    }

}
