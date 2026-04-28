package com.swd.ljdw.function.pack.entity.pojo.phone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 通用推送消息
 * @author icxx
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PushCommonDTO {
    /** 用户类型 */
    private Integer userType;
    /** 用户id */
    private Long userId;
    /** 标题（翻译以后的） */
    private String title;
    /** 内容（翻译以后的） */
    private String content;
    /** 扩展字段 */
    private String extData;
    /** 备注 */
    private String remark;

}
