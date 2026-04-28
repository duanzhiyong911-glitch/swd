package com.swd.ljdw.location.convertor;

import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.location.entity.po.Position;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface BluetoothPositionConvertor {
    BluetoothPositionConvertor INSTANCE = Mappers.getMapper(BluetoothPositionConvertor.class);
    
    Position toPosition(BluetoothPosition bluetoothPosition);
    
    List<Position> toPositionList(List<BluetoothPosition> bluetoothPositions);
}