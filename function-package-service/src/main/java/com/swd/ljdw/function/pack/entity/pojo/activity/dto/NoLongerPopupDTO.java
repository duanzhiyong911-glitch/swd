package com.swd.ljdw.function.pack.entity.pojo.activity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 活动弹窗不再弹出入参
 * @create 2023-10-17 11:10
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NoLongerPopupDTO {

    @ApiModelProperty("弹窗id")
    private Integer popupId;
}
