package com.swd.ljdw.device.entity.pojo.carTask;

import java.util.List;


public class QueryCardsDto {
    /**
     * IccIds
     */
    private List<String> cardNosOrIccIds;
    /**
     * 用户名
     */
    private String userName;

    public List<String> getCardNosOrIccIds() {
        return cardNosOrIccIds;
    }

    public void setCardNosOrIccIds(List<String> cardNosOrIccIds) {
        this.cardNosOrIccIds = cardNosOrIccIds;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public QueryCardsDto() {
    }

    public QueryCardsDto(List<String> cardNosOrIccIds, String userName) {
        this.cardNosOrIccIds = cardNosOrIccIds;
        this.userName = userName;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("QueryCardsDto{");
        sb.append("cardNosOrIccIds=").append(cardNosOrIccIds);
        sb.append(", userName='").append(userName).append('\'');
        sb.append('}');
        return sb.toString();
    }
}