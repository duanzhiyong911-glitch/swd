package com.swd.ljdw.device.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarSearchReq extends CommonBaseReq {
    @ApiModelProperty(value = "以 imei 或 设备名称 搜索")
    private String search;
    @ApiModelProperty(value = "父级id")
    private Long parentId;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean sub;

    @ApiModelProperty(value = "null:全部,1:在线,2:离线,3:未激活")
    private Integer online;
    
    public void setSearch(String search) {
        this.search = search;
    }
    
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
    
    public void setSub(Boolean sub) {
        this.sub = sub;
    }
    
    public void setOnline(Integer online) {
        this.online = online;
    }
}
