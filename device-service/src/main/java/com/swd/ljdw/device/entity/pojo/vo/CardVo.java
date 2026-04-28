package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;

public class CardVo {

    @ApiModelProperty(value = "卡类型（1：普通导入点；2：终身导入点；3：年卡；4：终身卡）", example = "1")
    private Integer cardType;

    @ApiModelProperty(value = "数量", example = "10")
    private Integer cardCount;


    public Integer getCardType() {
        return cardType;
    }

    public void setCardType(Integer cardType) {
        this.cardType = cardType;
    }

    public Integer getCardCount() {
        return cardCount;
    }

    public void setCardCount(Integer cardCount) {
        this.cardCount = cardCount;
    }
}
