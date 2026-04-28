package com.swd.ljdw.user.entity.pojo;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * tFeedbackLog
 * @author 
 */
@Data
@ToString
public class FeedbackLog implements Serializable {
    private Integer id;

    private Integer feedbackId;

    /**
     * 操作人
     */
    private Long fkId;

    private Integer fkIdType;


    /** 状态 0：未处理；1：处理中 , 2 已处理*/
    private Integer state;

    /**
     * 操作时间
     */
    private String createTime;

    /**
     * 回复编号
     */
    private Integer replyId;

    /**
     * 用户账号
     */
    private String userName;

    /**
     * 回复内容 -- 业务数据
     */
    private FeedbackReply reply;

    private static final long serialVersionUID = 1L;

}