package com.swd.ljdw.protocol.protoST906.service;

import com.swd.ljdw.protocol.protoST906.entity.PackageData;
import com.swd.ljdw.protocol.protoST906.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoST906.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoST906.entity.request.TerminalReplyMsg;

public interface MsgProcessService {
    void processPackageData(PackageData pkg);

    void processLocationMsg(LocationMsg msg) throws Exception;

    void processHeartBeatMsg(StatusMsg msg) throws Exception;

    void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;
}
