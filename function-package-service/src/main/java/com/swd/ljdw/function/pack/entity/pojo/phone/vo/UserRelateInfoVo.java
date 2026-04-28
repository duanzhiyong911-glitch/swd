package com.swd.ljdw.function.pack.entity.pojo.phone.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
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
public class UserRelateInfoVo {

    @ApiModelProperty(value = "到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    @ApiModelProperty(value = "已关联人数")
    private Long relatedCount;

    @ApiModelProperty(value = "共可关联人数")
    private Long totalRelatedCount;

}
