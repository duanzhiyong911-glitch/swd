package com.swd.ljdw.general.entity.pojo.handler;

import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.util.List;

@Data
@Alias("HandlerAlarmStaExportDto") // 使用不同的别名避免冲突
public class AlarmStaExportDto {

    private List<List<String>> result;

    private int count;

}
