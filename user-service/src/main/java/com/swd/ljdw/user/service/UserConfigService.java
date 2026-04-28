package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.UserConfig;
import com.swd.ljdw.user.entity.pojo.dto.SpeedColorUpdateDto;
import com.swd.ljdw.user.entity.pojo.vo.UserConfigVo;
import org.springframework.data.util.Pair;

public interface UserConfigService {
    UserConfigVo getByUser(TokenUser user);

    void deleteByUserId(Long userId);

    void saveOrUpdate(TokenUser tokenUser, UserConfig userConfig);

    Integer getPopKeepStill(TokenUser user);

    void updateSpeedColor(SpeedColorUpdateDto speedColorUpdateDto, TokenUser tokenUser);
}
