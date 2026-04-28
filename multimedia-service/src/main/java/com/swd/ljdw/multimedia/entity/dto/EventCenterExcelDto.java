package com.swd.ljdw.multimedia.entity.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.swd.ljdw.multimedia.constant.AlarmTypeConverter;
import lombok.Data;

import java.util.Date;

/**
 * @author LJY
 */
@Data
public class EventCenterExcelDto {
    @ExcelProperty(value = "序号")
    private Integer serialNum;

    @ExcelProperty(value = "设备名称")
    @ColumnWidth(value = 20)
    private String machineName;

    @ExcelProperty(value = "事件名称",converter = AlarmTypeConverter.class)
    @ColumnWidth(value = 20)
    private Integer eventName;

    @ExcelProperty(value = "速度")
    private Integer speed;

    @ExcelProperty(value = "照片")
    private String pictureUrl;

    @ExcelProperty(value = "视频")
    private String videoUrl;

    @ExcelProperty(value = "位置")
    @ColumnWidth(value = 20)
    private String location;

    @ExcelProperty(value = "时间")
    @ColumnWidth(value = 20)
    private String dateTime;
}
