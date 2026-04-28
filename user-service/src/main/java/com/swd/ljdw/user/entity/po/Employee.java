package com.swd.ljdw.user.entity.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.commons.constant.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("t_employee")
public class Employee {
    private Long employeeId;
    private String userName;
    private String password;
    private Long entId;
    private String nickName;
    private String phone;
    private String email;
    private String linkMan;
    private String address;
    private String postcode;
    private String imageUrl;
    private String remark;
    private Integer status;
    private Integer timeZone;
    private Integer subAlarm;
    private String lang;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public void createNow() {
        setEmployeeId(SnowFlakeComponent.getInstance().nextId());
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC);
        setCreateTime(utcNow);
        setUpdateTime(utcNow);
        setStatus(Status.ENABLE.getCode());
        setRemark(StringUtils.EMPTY);
    }
}
