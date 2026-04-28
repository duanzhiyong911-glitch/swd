package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 已购买套餐头像和数量
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -06-16 15:11:16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PackageUserIconAndCount {

    @ApiModelProperty("用户头像列表")
    private List<String> imageList;

    @ApiModelProperty("购买人数")
    private Long count;

}
