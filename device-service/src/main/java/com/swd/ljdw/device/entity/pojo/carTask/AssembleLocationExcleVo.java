package com.swd.ljdw.device.entity.pojo.carTask;

import lombok.Data;

import java.util.List;

@Data
public class AssembleLocationExcleVo {
    /**
     * 基础字段对应键
     */
    private List<Long> baseParamIds;
    /**
     * 基础字段翻译
     */
    private List<String> translateBaseInfoParams;
    /**
     * 基础字段名称
     */
    private List<String> baseFieldNames;
    /**
     * 翻译前表头
     */
    private List<String> extendTitleSet;
    /**
     * 国际化翻译后表头
     */
    private List<String> translateExtendTitleSet;
}
