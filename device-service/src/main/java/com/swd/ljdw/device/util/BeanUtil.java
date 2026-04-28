package com.swd.ljdw.device.util;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.util.*;

public class BeanUtil {

    public static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();
 
        Set<String> emptyNames = new HashSet<String>();
        for (java.beans.PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null)
                emptyNames.add(pd.getName());
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }

    /**
     * 拷贝非空对象属性值
     * @param source 源对象
     * @param target 目标对象
     * @author: saiuna
     * @Date: 2020/10/19  11:42
     */
    public static void copyPropertiesIgnoreNull(Object source, Object target) {
        cn.hutool.core.bean.BeanUtil.copyProperties(source, target, getNullPropertyNames(source));
//        BeanUtils.copyProperties(source, target, getNullPropertyNames(source));
    }


    /**
     * 对象复制
     */
    public static <T> T copyToEntity(Object source, Class<T> clazz) {
        if (source == null) {
            return null;
        }
        T obj = null;
        try {
            obj = clazz.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
//        BeanUtils.copyProperties(source, obj);
        cn.hutool.core.bean.BeanUtil.copyProperties(source, obj);
        return obj;
    }

    /**
     * 对象复制，忽略null
     */
    public static <T> T copyToEntityIgnoreNull(Object source, Class<T> clazz) {
        if (source == null) {
            return null;
        }
        T obj = null;
        try {
            obj = clazz.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        cn.hutool.core.bean.BeanUtil.copyProperties(source, obj, getNullPropertyNames(source));
//        BeanUtils.copyProperties(source, obj, getNullPropertyNames(source));
        return obj;
    }


    /**
     * 忽略大小写转换bean类型
     *
     * @param obj 转换的源对象
     * @param clz 目标对象
     * @return 转换后的对象
     */
    public static <T> T transferObjectIgnoreCase(Object obj, Class<T> clz) {
        T result = null;
        try {
            if (obj != null && !"".equals(obj)) {
                result = (T) clz.newInstance();
                //获取目标类的属性集合
                Map<String, Field> destPropertyMap = new HashMap<>();
                for (Field curField : clz.getDeclaredFields()) {
                    destPropertyMap.put(curField.getName().toLowerCase(), curField);
                }
                //拷贝属性
                for (Field curField : obj.getClass().getDeclaredFields()) {
                    Field targetField = destPropertyMap.get(curField.getName().toLowerCase());
                    if (targetField != null) {
                        targetField.setAccessible(true);
                        curField.setAccessible(true);
                        targetField.set(result, curField.get(obj));
                    }
                }
            }
        } catch (Exception e1) {
            return null;
        }
        return result;
    }

    /**
     * 集合复制
     */
    public static <T> List<T> copyToList(List source, Class<T> clazz) {
        List<T> target = new ArrayList<>();
        if (!CollectionUtils.isEmpty(source)){
            for (Object c: source) {
                T obj = copyToEntity(c, clazz);
                target.add(obj);
            }
        }
        return target;
    }

    /**
     * 集合复制，忽略null
     */
    public static <T> List<T> copyToListIgnoreNull(List source, Class<T> clazz) {
        List<T> target = new ArrayList<>();
        if (!CollectionUtils.isEmpty(source)){
            for (Object c: source) {
                T obj = copyToEntityIgnoreNull(c, clazz);
                target.add(obj);
            }
        }
        return target;
    }
}
