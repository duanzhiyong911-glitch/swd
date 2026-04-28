package com.swd.ljdw.protocol.protoLK.service;

import com.swd.ljdw.protocol.protoLK.entity.PackageData;
import com.swd.ljdw.protocol.protoLK.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoLK.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoLK.entity.request.TerminalReplyMsg;

public interface MsgProcessService {
    void processPackageData(PackageData pkg);

    void processLocationMsg(LocationMsg msg) throws Exception;

    void processHeartBeatMsg(StatusMsg msg) throws Exception;

    void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;
}
