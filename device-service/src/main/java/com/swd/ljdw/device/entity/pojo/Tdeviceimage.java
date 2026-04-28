package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * (Tdeviceimage)实体类
 *
 * @author makejava
 * @since 2023-12-21 11:50:27
 */
@Data
public class Tdeviceimage implements Serializable {
    private static final long serialVersionUID = 453218862407868115L;
    /**
     * 雪花Id
     */
    private Long id;
    /**
     * 车辆Id
     */
    private Long deviceId;
    /**
     * 图片表Id
     */
    private String imageId;
    /**
     * 图片类型,1:车辆图片
     */
    private Integer imageType;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 是否删除，0.否 1.是
     */
    private Integer deleted;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public Integer getImageType() {
        return imageType;
    }

    public void setImageType(Integer imageType) {
        this.imageType = imageType;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}

