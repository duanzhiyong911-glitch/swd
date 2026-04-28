package com.swd.ljdw.pay.entity.dto;


import lombok.Data;
import lombok.ToString;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@ToString
@Data
public class StripeNoticeVo {

    private String sigHeader;

    private String  payload;
    private Map<String, String[]> parameterMap;


}
