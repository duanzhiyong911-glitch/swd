package com.swd.ljdw.pay.util.wechat;

import java.io.InputStream;

public class MyConfig extends WXPayConfig {
    @Override
    String getAppID() {
        return "wx14997b6b40e9d1fc";
    }

    @Override
    String getMchID() {
        return null;
    }

    @Override
    String getKey() {
        return "87d54010634d8c849b6bc83a97054ff1";
    }

    @Override
    InputStream getCertStream() {
        return null;
    }

    @Override
    IWXPayDomain getWXPayDomain() {
        return null;
    }
}
