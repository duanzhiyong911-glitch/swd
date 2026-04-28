package com.swd.ljdw.protocol.protoTeltonika.entity;

import lombok.Data;

import java.util.List;

@Data
public class TeltonikaPositionEvent {

    public TeltonikaPositionEvent(){}

    public TeltonikaPositionEvent(List<TeltonikaPosition> t){
        this.teltonikaPositions = t;
    }

    private List<TeltonikaPosition> teltonikaPositions;
}
