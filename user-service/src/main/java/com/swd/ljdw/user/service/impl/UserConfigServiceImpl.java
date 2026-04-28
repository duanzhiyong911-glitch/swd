package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.mapper.core.UserConfigDao;
import com.swd.ljdw.user.entity.pojo.UserConfig;
import com.swd.ljdw.user.entity.pojo.dto.SpeedColorUpdateDto;
import com.swd.ljdw.user.entity.pojo.vo.UserConfigVo;
import com.swd.ljdw.user.service.UserConfigService;
import com.swd.ljdw.user.service.UserService;
import com.swd.ljdw.base.core.util.Assert;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

@Service("userConfigService")
public class UserConfigServiceImpl implements UserConfigService {

    @Autowired
    private UserConfigDao userConfigDao;
    @Autowired
    private UserService userService;

    private final static Integer SPEED_COLOR_TYPE_DEFAULT = 0;
    private final static Integer SPEED_COLOR_TYPE_CUSTOM = 1;
    private final static String  SPEED_COLOR_VALUE = "100,120";

    @Override
    public UserConfigVo getByUser(TokenUser user) {
        UserConfigVo userConfigVo = new UserConfigVo();

        UserConfig db = doGetByUser(user);
        if(db != null){
            BeanUtils.copyProperties(db, userConfigVo);
            if(db.getSpeedColorShow() == null){
                setSpeedColorDefault(userConfigVo);
            }else {
                String speedColorValue = db.getSpeedColorValue();
                String[] split = speedColorValue.split(";");
                userConfigVo.setSpeedColorType(Integer.valueOf(split[0]));
                userConfigVo.setSpeedColorValue(split[1]);
            }
        }else {
            setSpeedColorDefault(userConfigVo);
        }
        return userConfigVo;
    }

    private UserConfig doGetByUser(TokenUser user) {
//        Pair<Integer, Long> fkIdPair = userService.getConfigFkId(user);
        return userConfigDao.getByFkId(user.getUserType(), user.getUserId());
    }

    @Override
    public void deleteByUserId(Long userId) {
        userConfigDao.deleteByUserId(userId);
    }

    @Override
    public void saveOrUpdate(TokenUser tokenUser, UserConfig userConfig) {
        Pair<Integer, Long> fkIdPair = userService.getConfigFkId(tokenUser);
        userConfig.setFkIdType(fkIdPair.getFirst());
        userConfig.setFkId(fkIdPair.getSecond());
        UserConfig exist = userConfigDao.getByFkId(userConfig.getFkIdType(), userConfig.getFkId());
        // 不存在插入
        if(exist == null){
            userConfigDao.insert(userConfig);
        }else {
            userConfigDao.update(userConfig);
        }
    }

    @Override
    public Integer getPopKeepStill(TokenUser user) {
        Pair<Integer, Long> fkIdPair = userService.getConfigFkId(user);
        return userConfigDao.getPopKeepStill(fkIdPair.getFirst(), fkIdPair.getSecond());
    }

    @Override
    public void updateSpeedColor(SpeedColorUpdateDto speedColorUpdateDto, TokenUser tokenUser){

        Integer speedColorShow = speedColorUpdateDto.getSpeedColorShow();
        Integer speedColorType= speedColorUpdateDto.getSpeedColorType();
        String speedColorValue = speedColorUpdateDto.getSpeedColorValue();

        Assert.notNull(speedColorShow, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(speedColorType, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(speedColorValue, DetailedErrorType.PARAM_IS_NULL);
        //  shiro
//        User user = (User) SecurityUtils.getSubject().getPrincipal();
        UserConfig userConfig = userConfigDao.getByFkId(tokenUser.getUserType(), tokenUser.getUserId());
        if(userConfig == null){
            userConfig = new UserConfig();
            userConfig.setFkId(tokenUser.getUserId());
            userConfig.setFkIdType(tokenUser.getUserType());
            userConfig.setSpeedColorShow(speedColorShow);
            userConfig.setSpeedColorValue(speedColorType + ";" + speedColorValue);
            userConfigDao.insert(userConfig);
            return;
        }

        userConfig.setSpeedColorShow(speedColorShow);
        userConfig.setSpeedColorValue(speedColorType + ";" + speedColorValue);
        userConfigDao.update(userConfig);

    }

    private void setSpeedColorDefault(UserConfigVo userConfigVo){
        userConfigVo.setSpeedColorShow(1);
        userConfigVo.setSpeedColorType(SPEED_COLOR_TYPE_DEFAULT);
        userConfigVo.setSpeedColorValue(SPEED_COLOR_VALUE);
    }

}
