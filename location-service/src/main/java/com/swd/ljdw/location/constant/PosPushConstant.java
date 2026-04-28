package com.swd.ljdw.location.constant;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PosPushConstant {

    public static final String PUSH_TYPE_ACC_ON = "0";
    public static final String PUSH_TYPE_ACC_OFF = "1";
    public static final String PUSH_TYPE_POS = "2";


    public static String domain = "dci.taiwanbus.tw";
    public static int port = 20001;

    public static void init(String inDomain,int inPort){
        domain=inDomain;
        port=inPort;

    }
}
