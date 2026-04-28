package com.swd.ljdw.protocol.protoTeltonika.service;


import com.swd.ljdw.protocol.protoC26.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoTeltonika.entity.PackageData;

public interface MsgProcessService {
    /**
     * 处理包
     */
    void processPackageData(PackageData pkg);

//    /**
//     * 处理登录信息
//     */
//    void processLoginMsg(LoginMsg msg) throws Exception;
//
//    /**
//     * 处理位置信息
//     */
//    void processLocationMsg(LocationMsg msg)throws Exception;
//    /**
//     * 处理心跳信息
//     */
//    void processHeartBeatMsg(StatusMsg msg) throws Exception;
//
//    void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception;
}
