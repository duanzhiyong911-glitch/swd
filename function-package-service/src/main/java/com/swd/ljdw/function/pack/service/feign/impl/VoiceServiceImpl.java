package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.multimedia.RemoteVoiceService;
import com.swd.ljdw.function.pack.service.feign.VoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zcone
 */
@Service
public class VoiceServiceImpl implements VoiceService {

    @Autowired
    private RemoteVoiceService remoteVoiceService;

    @Override
    public void updateDeleted(Long carId, Integer deleted) {
        remoteVoiceService.updateDeleted(carId, deleted);
    }

}
