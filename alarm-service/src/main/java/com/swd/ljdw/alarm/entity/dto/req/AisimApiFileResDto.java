package com.swd.ljdw.alarm.entity.dto.req;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class AisimApiFileResDto {

    @ExcelProperty(value = "用户账号", index = 0)
    private String userName;

    @ExcelProperty(value = "appid", index = 1)
    private String appId;

    @ExcelProperty(value = "apikey", index = 2)
    private String apiKey;

}
