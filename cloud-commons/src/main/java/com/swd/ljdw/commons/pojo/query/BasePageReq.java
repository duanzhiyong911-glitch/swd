package com.swd.ljdw.commons.pojo.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 基础分页请求参数
 *
 * @author icxx
 * @version 1.0
 * @since 2023-08-02 17:15:04
 */
@Data
public class BasePageReq {

    /**数量*/
    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;

    /**页码*/
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;

    /**开始时间*/
    @ApiModelProperty(value = "开始时间", example = "2022-04-01")
    private String startDate;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间", example = "2022-04-30")
    private String endDate;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    /**
     * Get offset int.
     *
     * @return the int
     */
    public int getOffset(){
        return (pageIndex - 1) * pageSize;
    }

}
