package com.swd.ljdw.function.pack.entity.pojo.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 好友信息
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-16 14:03:05
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class FriendInfoVO {

    @ApiModelProperty(value = "手机号码")
    private String linkPhone;

    @ApiModelProperty(value = "好友或者车辆的图片")
    private String imageURL;

    @ApiModelProperty(value = "昵称")
    private String nickName;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "校准经度")
    private Double lonc;

    @ApiModelProperty(value = "校准纬度")
    private Double latc;
}
