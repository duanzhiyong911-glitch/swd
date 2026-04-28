package com.swd.ljdw.user.entity.pojo;

public class PlaceDTO {

    /**
     * excel 序号
     */
    private Integer id;

    private String name;

    /** 图标类型 */
    private Integer iconType;

    /** 经度 */
    private Double longitude;

    /** 纬度 */
    private Double latitude;

    /**分组名称 */
    private String groupName;
    /** 备注 */
    private String remark;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getIconType() {
        return iconType;
    }

    public void setIconType(Integer iconType) {
        this.iconType = iconType;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }


    @Override
    public String toString() {
        return "PlaceDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", iconType=" + iconType +
                ", longitude=" + longitude +
                ", latitude=" + latitude +
                ", groupName='" + groupName + '\'' +
                ", remark='" + remark + '\'' +
                '}';
    }
}
