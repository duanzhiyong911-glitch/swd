package com.swd.ljdw.pay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payCenterNode")
public class PayCenterNodeControll {

    @GetMapping(value = "/checkNode")
    public String checkNode(){
        return "success";
    }
}
