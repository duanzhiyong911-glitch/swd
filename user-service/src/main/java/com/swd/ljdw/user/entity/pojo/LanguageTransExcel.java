package com.swd.ljdw.user.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 语言翻译解析Excel
 * @Author ZCone
 * @Since 2022/10/27 14:04
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LanguageTransExcel {

    /**
     * 序列号
     */
    private Integer xh;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 英文
     */
    private String en;

    /**
     * 翻译文本
     */
    private String text;

    /**
     * 修正备注
     */
    private String comment;

    public LanguageTransExcel(Integer xh) {
        this.xh = xh;
    }
}
