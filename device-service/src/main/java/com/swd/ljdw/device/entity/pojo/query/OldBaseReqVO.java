package com.swd.ljdw.device.entity.pojo.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 旧基础参数
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 15:52:30
 */
@ApiModel(value="OldBaseReqVO", description="基础查询VO")
public class OldBaseReqVO {

    /**
     * 数量
     */
    @ApiModelProperty(value = "行数",required = true)
    private Integer pageSize = 20;

    /**
     * 页码
     */
    @ApiModelProperty(value = "页码",required = true)
    private Integer pageIndex = 1;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    /**
     * 偏移量
     */
    @ApiModelProperty(value = "偏移量")
    private Integer offset;

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(Integer pageIndex) {
        this.pageIndex = pageIndex;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public int getOffset() {
        return pageSize * (pageIndex - 1);
    }

    @Override
    public String toString() {
        return "OldQueryVO{" +
                "pageSize=" + pageSize +
                ", pageIndex=" + pageIndex +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                ", offset=" + offset +
                '}';
    }
}
