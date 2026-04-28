package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.general.entity.pojo.AddressVO;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 地址转换工厂类
 */
public class AddressConvertFactory {

    /**
     * 地址转换
     * @param list
     * @param getLonFunction
     * @param getLatFunction
     * @return
     * @param <T>
     */
    public static <T> List<AddressVO> covertToAddressVOs(List<T> list, Function<T, Double> getLonFunction, Function<T, Double> getLatFunction) {
        return list.stream()
                .filter(item -> getLonFunction.apply(item) != null && getLatFunction.apply(item) != null)
                .map(item -> new AddressVO(getLonFunction.apply(item), getLatFunction.apply(item)))
                .collect(Collectors.toList());
    }

    /**
     * 获取地址,约定key为(lon + "," + lat)
     * @param map
     * @return
     */
    public static <T> String getAddressFromMap(Map<String, String> map, T detail, Function<T, Double> getLonFunction, Function<T, Double> getLatFunction) {
        return map.get(getLonFunction.apply(detail) + "," + getLatFunction.apply(detail));
    }
}
