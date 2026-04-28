package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.po.PhonePosition;
import com.swd.ljdw.device.entity.po.ToClientUser;

/**
 * @author yanzu
 * @description 上传位置信息
 * @create 2023-06-26 14:24
 **/
public interface UploadPositionService {
    /**
     * 上传位置信息
     * @param position
     * @param toClientUser
     */
    void uploadPosition(PhonePosition position, ToClientUser toClientUser);

}
