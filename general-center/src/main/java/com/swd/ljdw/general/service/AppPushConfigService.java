package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.pojo.AppPushConfig;
import com.swd.ljdw.general.entity.pojo.AppPushConfigDto;

import java.util.List;

/**
 * @author Mayn
 */
public interface AppPushConfigService {


    /**
     * 根据推送类型获取应用推送配置列表。
     *
     * @param pushType 推送类型，用于指定要获取的推送配置的类型。参考AppPushType枚举
     * @return 返回一个包含应用推送配置的列表，列表中的每个元素都是一个AppPushConfig对象。
     * 如果没有找到符合条件的推送配置，则返回一个空列表。
     */
    List<AppPushConfig> getAppPushConfigByType(Integer pushType);

    /**
     * 根据客户端类型和推送类型查询一个推送配置。
     *
     * @param clientType 客户端类型，用于指定是哪种客户端的推送配置。
     * @param pushType   推送类型，用于指定是哪种推送方式的配置。参考AppPushType枚举
     * @return 返回一个AppPushConfig对象，该对象包含了指定客户端类型和推送类型的推送配置信息。
     * 如果没有找到符合条件的推送配置，则返回null。
     */
    AppPushConfig selectOnePushConfigByType(String clientType, Integer pushType);

    /**
     * 根据推送类型获取应用推送客户端列表。
     *
     * @param pushType 推送类型，用于指定要获取的推送客户端的类型。参考AppPushType枚举
     * @return 一个包含推送客户端ID的整数列表。如果找不到匹配的推送客户端，则返回一个空列表。
     * //t 返回类型为 List<Integer>，表示推送客户端的ID列表。
     * //r 该方法不抛出任何异常。
     * //n 该方法是一个公共方法，可以被其他类调用。
     */
    List<String> getAppPushClientTypeByPushTypeNotIncludedDefault(Integer pushType);

    AppPushConfig getAppPushTopic (Integer clientType,Integer pushType);

    /**
     * 创建应用推送配置。
     * <p>
     * 该方法用于创建一个新的应用推送配置。接收一个AppPushConfigVo类型的参数，该参数包含了需要创建的推送配置的详细信息。
     *
     * @param config AppPushConfigVo类型，包含要创建的推送配置的具体信息。
     */
    void createAppPushConfigs(AppPushConfigDto config);
}
