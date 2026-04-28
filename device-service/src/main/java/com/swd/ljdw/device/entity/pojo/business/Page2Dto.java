package com.swd.ljdw.device.entity.pojo.business;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 基础请求参数
 * 现在有两套，后续都使用PageDto
 */
@Data
@NoArgsConstructor
public class Page2Dto {

    /**数量*/
    private Integer rowCount = 20;

    /**页码*/
    private Integer pageNO = 1;

    /**开始时间*/
    private String startTime;

    /**结束时间*/
    private String endTime;

    private Integer offset;

    public Page2Dto(Integer rowCount, Integer pageNO) {
        this.rowCount = rowCount;
        this.pageNO = pageNO;
    }


    public Integer getOffset() {
        return (pageNO - 1) * rowCount;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }
}
