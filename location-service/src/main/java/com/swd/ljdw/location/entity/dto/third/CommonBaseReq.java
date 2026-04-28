package com.swd.ljdw.location.entity.dto.third;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 基础请求参数， 以此为准，统一基础请求参数
 * @author: saiuna
 * @Date: 2021/1/21  15:10
 */
public class CommonBaseReq implements Serializable {

    private static final long serialVersionUID = -3744497432845171539L;
    /**数量*/
    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;

    /**页码*/
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;

    /**开始时间*/
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "偏移量")
    private Integer offset;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "语言")
    private String lang;

    @ApiModelProperty(value = "查询文本")
    private String commonSearch;



    public CommonBaseReq() {
    }

    public CommonBaseReq(String startTime, String endTime, Long userId, Integer userType) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.userType = userType;
        this.userId = userId;
    }

    public CommonBaseReq(Integer pageSize, Integer pageIndex) {
        this.pageSize = pageSize;
        this.pageIndex = pageIndex;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        if (pageSize != null && pageSize > 0) {
            this.pageSize = pageSize;
        }
    }

    public Integer getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(Integer pageIndex) {
        if (pageIndex != null && pageIndex > 0) {
            this.pageIndex = pageIndex;
        }
    }

    public int getOffset(){
        return (pageIndex - 1) * pageSize;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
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

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String getCommonSearch() {
        return commonSearch;
    }

    public void setCommonSearch(String commonSearch) {
        this.commonSearch = commonSearch;
    }
}
