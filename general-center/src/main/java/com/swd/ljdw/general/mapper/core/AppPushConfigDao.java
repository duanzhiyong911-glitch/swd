package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.pojo.AppPushConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Mayn
 */
public interface AppPushConfigDao {

    int insert(@Param("config") AppPushConfig config);

    AppPushConfig selectByType(@Param("clientType") String clientType, @Param("pushType") Integer pushType);

    void updateById(@Param("config") AppPushConfig config);

    /**
     * 根据客户端类型和推送类型获取应用推送配置列表。
     *
     * @param pushType 推送类型，用于指定是哪种推送方式的配置。
     * @return 返回一个包含应用推送配置的列表，列表中的每个元素都是一个AppPushConfig对象。
     * 如果没有找到符合条件的配置，则返回一个空列表。
     */
    List<AppPushConfig> getAppPushConfigByType(@Param("pushType") Integer pushType);

    /**
     * 根据客户端类型和推送类型查询一个推送配置。
     *
     * @param clientType 客户端类型，用于指定是哪种客户端的推送配置。
     * @param pushType   推送类型，用于指定是哪种推送方式的配置。
     * @return 返回一个符合指定客户端类型和推送类型的推送配置对象。
     * 如果没有找到符合条件的配置，则返回null。
     */
    AppPushConfig selectOnePushConfigByType(@Param("clientType") String clientType, @Param("pushType") Integer pushType);

    /**
     * 根据推送类型获取应用推送客户端列表。
     *
     * @param pushType 推送类型，用于指定查询的推送类型。
     * @return 返回一个包含推送客户端ID的整数列表。如果找不到符合条件的客户端，则返回一个空列表。
     */
    List<String> getAppPushClientTypeByPushTypeNotIncludedDefault(@Param("pushType") Integer pushType);
    /**
     * 根据客户端类型获取应用推送主题配置
     *
     * @param clientType 客户端类型ID，用于指定查询哪个客户端的主题配置
     * @return 返回对应客户端类型的AppPushTopic对象，包含主题信息
     *         如果找不到匹配的配置，则返回null
     */
    AppPushConfig getAppPushTopic (@Param ("clientType") Integer clientType, @Param ("pushType") Integer pushType);
}
