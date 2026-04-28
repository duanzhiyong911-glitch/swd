package com.swd.ljdw.location.entity.dto.comsumer;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author ch
 * @since 2024-07-19
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("remote_lbs_wifi_parse_log")
public class RemoteLbsWifiParseLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    @TableField("imei")
    private String imei;

    @TableField("request_id")
    private String requestId;

    @TableField("params")
    private String params;

    @TableField("remote_type")
    private Integer remoteType;

    @TableField("request_type")
    private Integer requestType;

    @TableField("status")
    private Integer status;

    @TableField(value = "request_time")
    private Date requestTime;

    @TableField("remark")
    private String remark;

    @TableField("lon")
    private String lon;

    @TableField("lat")
    private String lat;

}
