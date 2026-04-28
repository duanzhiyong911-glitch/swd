package com.swd.ljdw.multimedia.config;

import com.swd.ljdw.api.feign.general.RemoteMinioServiceFeign;
import com.swd.ljdw.commons.result.JsonResult;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2023/3/14
 */
@Data
@Component
public class MinioConfig implements SmartLifecycle {
    @Value("${mino.buckName}")
    private String buckName;

    @Value("${mino.path}")
    private String path;

    @Autowired
    private RemoteMinioServiceFeign remoteMinioServiceFeign;

    @Override
    public void start() {
//        JsonResult<Boolean> res = remoteMinioServiceFeign.bucketExists(buckName);
//        Boolean flag = Objects.nonNull(res) && Objects.nonNull(res.getData())?res.getData():false;
//        if(!flag){
//            remoteMinioServiceFeign.createBuck(buckName);
//        }
    }

    @Override
    public void stop() {

    }

    @Override
    public boolean isRunning() {
        return false;
    }
}
