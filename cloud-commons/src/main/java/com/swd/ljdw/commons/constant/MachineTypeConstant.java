package com.swd.ljdw.commons.constant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MachineTypeConstant extends MachineTypeID {

    public static final Integer CAR_TYPE_PET = 1;
    public static final Integer CAR_TYPE_CAR = 2;
    public static final Integer CAR_TYPE_PERSON = 3;
    public static final Integer CAR_TYPE_OTHER = 4;
    public static final Integer MACHINE_TYPE_OTHER = 0;
    public static final Integer MACHINE_TYPE_VIDEO = 1;
    public static final List<Integer> CAR_TYPES = new ArrayList(Arrays.asList());
    public static final List<Integer> PET_TYPES = new ArrayList(Arrays.asList(P1, S26L));
    public static final List<Integer> PERSON_TYPES = new ArrayList(Arrays.asList());
    public static final List<Integer> ANIMAL_TYPES = new ArrayList(Arrays.asList(S28L));

    public static final List<Integer> SATELLITE_TYPES = new ArrayList(Arrays.asList(W20L));

    public MachineTypeConstant() {
    }
}
