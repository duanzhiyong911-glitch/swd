package com.swd.ljdw.general.feign.forest.helpCenter.result;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.http.HttpStatus;

/**
 * 帮助中心统一响应结果包装类
 *
 * @author xJh
 * @since 2026/1/15
 */
@ApiModel(description = "帮助中心统一响应结果")
@Data
public class HelpCenterResult<T> {

    @ApiModelProperty(value = "结果码，200表示成功", example = "200")
    private Integer resultCode;

    //帮助中心这里的total是放在data里的
//    @ApiModelProperty(value = "数量", example = "200")
//    private Integer total;

    @ApiModelProperty(value = "结果消息", example = "success")
    private String resultMsg;

    @ApiModelProperty(value = "响应数据")
    private T data;

    /**
     * 判断请求是否成功
     *
     * @return true表示成功，false表示失败
     */
    public boolean isSuccess() {
        return 0==resultCode;
    }
}
