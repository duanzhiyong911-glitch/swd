package com.swd.ljdw.api.pojo.location.position;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientExpirePositionDto {

    @ApiModelProperty(name = "主键id")
    private Long id;

    @ApiModelProperty(name = "绑定id")
    private Long userRelateId;

    @ApiModelProperty(name = "服务过期后最后经度")
    private Double expireLastLon;

    @ApiModelProperty(name = "服务过期后最后纬度")
    private Double expireLastLat;

    @ApiModelProperty(name = "是否删除（0.否 1.是）")
    private Integer deleted;

    @ApiModelProperty(name = "创建时间")
    private String createTime;

    @ApiModelProperty(name = "修改时间")
    private String updateTime;

}
