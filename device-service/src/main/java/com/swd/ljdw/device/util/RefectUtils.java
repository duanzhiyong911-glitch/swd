package com.swd.ljdw.device.util;


import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

public class RefectUtils {

    /**
     * 根据属性名调用Get方法
     * @author: saiuna
     * @Date: 2020/9/17  13:42
     */
    public static <T> Integer dynamicGet(T value, String propertyName) {
        try {
            Field field = value.getClass().getDeclaredField(propertyName);
            field.setAccessible(true);
            return (Integer) field.get(value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 根据属性名 获取值
     * @author: saiuna
     * @Date: 2020/9/17  13:42
     */
    public static <T> String getValue(T value, String propertyName, String defaultValue) {
        try {
            Field field = value.getClass().getDeclaredField(propertyName);
            field.setAccessible(true);
            return String.valueOf(field.get(value));
        } catch (Exception e) {
        }
        return defaultValue;
    }

    /**
     * 根据属性名 获取值
     * @author: saiuna
     * @Date: 2020/9/17  13:42
     */
    public static <T> String getMethondValue(T value, String propertyName, String defaultValue) {

        try {
//            Field field = value.getClass().getDeclaredField(propertyName);
//            field.setAccessible(true);
            String methonName = "get" + propertyName.substring(0, 1).toUpperCase() + propertyName.substring(1);
            Method method = value.getClass().getMethod(methonName);
            method.setAccessible(true);
            Object invoke = method.invoke(value);
            if(Objects.isNull(invoke)){
                return defaultValue;
            }
            return String.valueOf(invoke);
        } catch (Exception e) {
        }
        return defaultValue;
    }


    public static void main(String[] args) {
//        User user = new User();
//        user.setUserType(222);
//        Integer integer = dynamicGet(user, "userType");
//        System.out.println(integer);
    }

}
