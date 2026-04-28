package com.swd.ljdw.alarm.config;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Description DateToStringSerializer
 * @Author wangyi
 * @Date 2024-11-01
 */
public class DateToStringSerializer implements ObjectSerializer {
    
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public void write(JSONSerializer jsonSerializer, Object o, Object o1, Type type, int i) throws IOException {
        SerializeWriter out = jsonSerializer.getWriter();
        if (o == null) {
            out.writeNull();
            return;
        }
        Date date = (Date) o;
        String formatDate = dateFormat.format(date);
        out.write(formatDate);
    }
}
