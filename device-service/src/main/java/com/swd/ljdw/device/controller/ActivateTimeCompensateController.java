package com.swd.ljdw.device.controller;

import com.swd.ljdw.device.handler.ActivateTimeCompensateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/activateTime")
public class ActivateTimeCompensateController {

    private final ActivateTimeCompensateHandler activateTimeCompensateHandler;


    @RequestMapping("/activeTimeCompensate")
    public String activeTimeCompensate() {
        activateTimeCompensateHandler.activeTimeCompensate();
        return "sucess";
    }

}
