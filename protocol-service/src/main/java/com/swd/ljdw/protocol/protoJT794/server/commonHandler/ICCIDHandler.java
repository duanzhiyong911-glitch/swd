package com.swd.ljdw.protocol.protoJT794.server.commonHandler;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.protoJT794.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT794.entity.request.LocationMsg;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @author xJh
 * @since  2026/1/8
 * 0XF1 ICCID 解析器
 **/
@Component
public class ICCIDHandler extends MsgDecoderBase implements AttachHandler{

    private static final Set<Integer> SUPPORTED_TYPES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    MachineTypeEnum.MH40.getMachineTypeId(),
                    MachineTypeEnum.MH100.getMachineTypeId()
            ))
    );

    @Override
    public boolean support(Integer machineTypeId) {
        return SUPPORTED_TYPES.contains(machineTypeId);
    }

    @Override
    public void handle(LocationMsg ret, Map<Integer, AttachInfo> attachMap, Integer machineTypeId) {

        AttachInfo iccidInfo = attachMap.get(PacketConstant.ATTACH_ID_ICCID_F1);
        if (Objects.nonNull(iccidInfo)) {
            ret.setIccid(new String(iccidInfo.getInfoData(), StandardCharsets.UTF_8));
        }
    }
}
