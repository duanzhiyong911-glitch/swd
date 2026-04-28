package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.po.ExpirePool;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface ExpirePoolDao {

    List<ExpirePool> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(ExpirePool expirePool);

    ExpirePool selectById(@Param("carId") Long carId);

    Integer getExpireCarsCount(Long userId);

    /**
     * 列表查询
     * @param params 请求参数
     * @return List<CarBaseResDto>
     */
    List<CarBaseResDto> selectExpireCars(Map<String, Object> params);

    void deleteById(@Param("carId") Long carId);

    void removeByIds(@Param("array") List<Long> carIds);

    void insertBatch(List<ExpirePool> expirePools);

    void updateBatch(List<ExpirePool> expirePools);

    List<ExpirePool> selectByIds(List<Long> carIds);

    void delByImeiList(@Param("imeiList") List<String> imeiList);

    void delByImeiStr(@Param("imeiStr") String imeiStr);

    List<ExpirePool> pageListByEntAndUpdateTime(@Param("entId") Long entId, @Param("parentLink") String parentLink,
                                                @Param("updateTime") String updateTime, @Param("offset") int offset,
                                                @Param("pageSize") int pageSize, @Param("carExpireDays") Set<Integer> carExpireDays);

    /**
     * 判断是否存在处于通知天数的
     */
    Boolean existsInCarExpireDays(@Param("entId") Long entId, @Param("parentLink") String parentLink,
                                  @Param("updateTime") String updateTime, @Param("carExpireDays") Set<Integer> carExpireDays);

    void addOrUpdateBatch(@Param("expirePools") List<ExpirePool> expirePools);
}
