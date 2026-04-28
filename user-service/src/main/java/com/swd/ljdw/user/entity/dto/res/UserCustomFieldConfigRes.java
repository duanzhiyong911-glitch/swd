package com.swd.ljdw.user.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/12/10
 */
@Data
@ApiModel (value = "用户自定义字段配置")
@NoArgsConstructor
@AllArgsConstructor
public class UserCustomFieldConfigRes {

    @ApiModelProperty (value = "标识id")
    private Long id;

    @ApiModelProperty (value = "模块类型，1：监控列表，2：监控地图,3:工具浮窗")
    private Integer moduleType;

    @ApiModelProperty (value = "标题字段")
    private Integer title;

    @ApiModelProperty (value = "副标题字段")
    private Integer subTitle;

    @ApiModelProperty (value = "底部内容字段")
    private Integer bottomContent;

    @ApiModelProperty (value = "传感器字段列表,用;拼接,字段前后代表展示顺序")
    private String sensor;

    @ApiModelProperty (value = "配置字段列表,用;拼接")
    private String openSensor;
}
