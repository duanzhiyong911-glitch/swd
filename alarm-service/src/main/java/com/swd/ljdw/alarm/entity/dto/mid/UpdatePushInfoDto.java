package com.swd.ljdw.alarm.entity.dto.mid;

import com.swd.ljdw.alarm.entity.dto.res.PushInfoVo;
import com.swd.ljdw.commons.pojo.User;
import lombok.Data;

@Data
public class UpdatePushInfoDto {
    private PushInfoVo pushInfoVo;
    private User user;
}
