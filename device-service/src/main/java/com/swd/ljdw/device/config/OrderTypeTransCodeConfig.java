package com.swd.ljdw.device.config;

import com.swd.ljdw.device.constant.OrderType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cglib.core.ReflectUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

/**
 * @author LSY
 * @since 2023/11/27
 */
@Data
@Component
@ConfigurationProperties(prefix = "order.trans-code.order-type")
public class OrderTypeTransCodeConfig {
    private String query;
    private String set;
    private String more;
    private String voice;

    private Map<Integer, String> cacheMap;

    @PostConstruct
    public void initCache() throws InvocationTargetException, IllegalAccessException {
        Map<Integer, String> temp = new HashMap<>();
        PropertyDescriptor[] beanProperties = ReflectUtils.getBeanProperties(OrderTypeTransCodeConfig.class);
        for (PropertyDescriptor beanProperty : beanProperties) {
            if (!beanProperty.getPropertyType().isAssignableFrom(String.class)) {
                continue;
            }
            String name = beanProperty.getName();
            OrderType orderType = OrderType.valueOf(name.toUpperCase(Locale.ROOT));
            temp.put(orderType.getValue(), (String) beanProperty.getReadMethod().invoke(this));
        }
        cacheMap = Collections.unmodifiableMap(temp);
    }

    public String getTransCode(Integer orderType) {
        OrderType type = OrderType.getByOrderType(orderType);
        if (Objects.isNull(type)) {
            return null;
        }
        return cacheMap.get(type.getValue());
    }
}
