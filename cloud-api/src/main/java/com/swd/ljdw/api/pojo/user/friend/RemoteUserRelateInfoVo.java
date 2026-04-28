package com.swd.ljdw.api.pojo.user.friend;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yanzu
 * @description 关联服务有效期、可关联人数、已关联人数
 * @create 2023-08-08 15:29
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteUserRelateInfoVo {

    @ApiModelProperty(value = "到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    @ApiModelProperty(value = "已关联人数")
    private Long relatedCount;

    @ApiModelProperty(value = "共可关联人数")
    private Long totalRelatedCount;

}
