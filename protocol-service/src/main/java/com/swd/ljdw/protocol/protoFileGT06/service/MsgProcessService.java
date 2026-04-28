package com.swd.ljdw.protocol.protoFileGT06.service;

import com.swd.ljdw.protocol.protoFileGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.*;
import com.swd.ljdw.protocol.protoFileGT06.entity.request.TerminalReplyMsg;


public interface MsgProcessService {
    /**
     * 处理包
     */
    void processPackageData(PackageData pkg);

    /**
     * 处理登录信息
     */
    void processLoginMsg(LoginMsg msg) throws Exception;

    /**
     * 处理录音信息
     */
    void processVoiceMsg(VoiceMsg msg) throws Exception;

    void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;
}
