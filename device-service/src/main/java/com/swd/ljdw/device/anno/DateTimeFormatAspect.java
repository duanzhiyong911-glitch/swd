package com.swd.ljdw.device.anno;

import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.List;

/**
 * @Description DateTimeFormatAspect
 * @Author wangyi
 * @Date 2024-08-09
 */
@Aspect
@Component
public class DateTimeFormatAspect {
    
    // @AfterReturning(pointcut = "execution(* com.swd.ljdw.web.dao..*Mapper.*(..)) || execution(* com.swd.ljdw.web.dao..*Dao.*(..))", returning = "result")
    public void formatDateTimeFields(Object result) throws IllegalAccessException {
        if (result instanceof Iterable) {
            Iterable<?> resultList = (Iterable<?>) result;
            for (Object obj : resultList) {
                if (obj instanceof Iterable) {
                    formatDateTimeFields(obj);
                }
                formatFields(obj);
            }
        } else {
            formatFields(result);
        }
    }
    
    private void formatFields(Object object) throws IllegalAccessException {
        if (object == null) {
            return;
        }

        Class<?> clazz = object.getClass();
        Field[] fields = clazz.getDeclaredFields();
        
        for (Field field : fields) {
            field.setAccessible(true);
            if (field.getType() == List.class) {
                List<?> list = (List<?>) field.get(object);
                for (Object o : list) {
                    formatFields(o);
                }
            }
            if (field.isAnnotationPresent(DateTimeFormat.class)) {
                if (field.getType() != String.class) {
                    return;
                }
                
                String dateValue = (String) field.get(object);
                if (dateValue != null) {
                    dateValue = dateValue.substring(0, 19);
                    field.set(object, dateValue);
                }
            }
            field.setAccessible(false);
        }
    }
}
