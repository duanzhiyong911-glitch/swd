package com.swd.ljdw.commons.enums;


public enum UserSource {

    SAAS("saas"),
    CUSTOMIZE_USER("customizeUser"),
    ;

    private String userSource;

    UserSource(String userSource) {
        this.userSource = userSource;
    }


    public String getUserSource() {
        return userSource;
    }
}
