package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.AppPush;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Mapper
public interface AppPushMapper {

    /**
     *  根据clientId查询
     * @param clientId
     * @return
     */
    AppPush getByClientId(String clientId);

    /**
     * 更新
     * @param appPush
     */
    void update(AppPush appPush);

    /**
     * 删除
     * @param params
     */
    void del(Map<String,Object> params);

    /**
     * 通过id和type删除
     * @param id
     * @param type
     * @return
     */
    int delByIdAndType(@Param("id") Long id,
                       @Param("type") Integer type);

    void replaceInto(AppPush appPush);

    /**
     * 根据主键id更新appPush
     * @param appPush 待更新的appPush对象
     */
    void updateById (AppPush appPush);

    /**
     * 插入appPush
     * @param appPush 待插入的appPush对象
     */
    void insert (AppPush appPush);

    /**
     * 根据clientId、fkId和fkIdType查询appPush
     * @param clientId 客户端id
     * @param fkId 关联id
     * @param fkIdType 关联id类型
     * @return appPush对象
     */
    List<AppPush> getAppPush (@Param("clientId") String clientId,
                        @Param("fkId") Long fkId,
                        @Param("fkIdType") Integer fkIdType);
    List<AppPush> getBatchByStartId(@Param("id") Long id);

    List<AppPush> getByFkIdDtos(@Param("fkIdDtos") List<RemoteFkIdResDto> fkIdDtos);
}
