package com.swd.ljdw.general.feign.forest.helpCenter.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 标题总览响应（树形结构）
 *
 * @author xJh
 * @since 2026/1/15
 */
@ApiModel(description = "标题总览响应（树形结构）")
@Data
public class TitleOverviewResp {

    @ApiModelProperty(value = "业务对象（文章或标题信息）")
    private BizObjDto bizObj;

    @ApiModelProperty(value = "子节点列表（递归结构）")
    private List<TitleOverviewResp> children;

    @ApiModel(description = "业务对象信息")
    @Data
    public static class BizObjDto {
        @ApiModelProperty(value = "标题名称（当节点是标题时有值）", example = "设备管理")
        private String title;
        
        @ApiModelProperty(value = "文章标题（当节点是文章时有值）", example = "如何添加设备")
        private String articleTitle;
        
        @ApiModelProperty(value = "文章ID（当节点是文章时有值）", example = "10001")
        private Integer articleId;
    }
}
