package com.swd.ljdw.multimedia.constant;


import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Description 各型号指令匹配，带变量的指令只匹配前缀
 * @Author ZCone
 * @Since 2023/2/15 10:26
 */
public class OrderMatchConstant {

    /**
     * 获取开启智能/自动录音指令
     * @param machineType 设备型号
     * @param voiceQuality 录音品质：0.普通录音 1.高清录音
     * @return voiceOpenOrder
     */
    public static Map<Integer, String> getVoiceOpenOrder(Integer machineType, Integer voiceQuality) {
        Map<Integer, String> orderMap = new HashMap<>();
        if (voiceQuality.equals(VoiceConstant.GENERAL_QUALITY_VOICE)) {
            //普通智能录音
            for (SmartVoice smartVoice : SmartVoice.values()) {
                if (smartVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.SMART_VOICE_OPEN, smartVoice.getSmartVoiceOpen());
                }
            }
            //普通自动录音
            for (AutoVoice autoVoice : AutoVoice.values()) {
                if (autoVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.AUTO_VOICE_OPEN, autoVoice.getAutoVoiceOpen());
                }
            }
        } else {
            //高清智能录音
            for (HdSmartVoice hdSmartVoice : HdSmartVoice.values()) {
                if (hdSmartVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.SMART_VOICE_OPEN, hdSmartVoice.getHdSmartVoiceOpen());
                }
            }
            //高清自动录音
            for (HdAutoVoice hdAutoVoice : HdAutoVoice.values()) {
                if (hdAutoVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.AUTO_VOICE_OPEN, hdAutoVoice.getHdAutoVoiceOpen());
                }
            }
        }
        return orderMap;
    }

    /**
     * 获取关闭智能/自动录音指令
     * @param machineType 设备型号
     * @param voiceQuality 录音品质：0.普通录音 1.高清录音
     * @return voiceCloseOrder
     */
    public static Map<Integer, String> getVoiceCloseOrder(Integer machineType, Integer voiceQuality) {
        Map<Integer, String> orderMap = new HashMap<>();
        if (voiceQuality.equals(VoiceConstant.GENERAL_QUALITY_VOICE)) {
            //普通智能录音
            for (SmartVoice smartVoice : SmartVoice.values()) {
                if (smartVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.SMART_VOICE_CLOSE, smartVoice.getSmartVoiceClose());
                }
            }
            //普通自动录音
            for (AutoVoice autoVoice : AutoVoice.values()) {
                if (autoVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.AUTO_VOICE_CLOSE, autoVoice.getAutoVoiceClose());
                }
            }
        } else {
            //高清智能录音
            for (HdSmartVoice hdSmartVoice : HdSmartVoice.values()) {
                if (hdSmartVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.SMART_VOICE_CLOSE, hdSmartVoice.getHdSmartVoiceClose());
                }
            }
            //高清自动录音
            for (HdAutoVoice hdAutoVoice : HdAutoVoice.values()) {
                if (hdAutoVoice.getMachineType().equals(machineType)) {
                    orderMap.put(VoiceStatusConstant.AUTO_VOICE_CLOSE, hdAutoVoice.getHdAutoVoiceClose());
                }
            }
        }
        return orderMap;
    }

    /**
     * 获取锁/开车门指令
     * @param machineType 设备型号
     * @return lockDoorOrder
     */
    public static String getLockDoorOrder(Integer machineType, Integer isLockDoor) {
        String lockDoorCmd = null;
        for (LockDoor lockDoor : LockDoor.values()) {
            if (lockDoor.getMachineType().equals(machineType)) {
                if (Objects.equals(isLockDoor, 1)) {
                    lockDoorCmd = lockDoor.getLockDoorCmd();
                } else {
                    lockDoorCmd = lockDoor.getOpenDoorCmd();
                }
            }
        }
        return lockDoorCmd;
    }

    public enum SmartVoice {
        /** 智能录音  声控录音*/
        S11(40, "SNDREC,1#", "SNDREC,0#"),
        S709N(68, "SNDREC,1#", "SNDREC,0#"),
        S16L(96, "SODALM,ON,", "SODALM,OFF#"),
        S16LA(97, "SODALM,ON,", "SODALM,OFF#"),
        S16LB(98, "SODALM,ON,", "SODALM,OFF#"),
        S706L(104, "CXLY,ON,", "CXLY,OFF#"),
        S22(109, "RecordAudio,smart", "RecordAudio,close"),
        S716L(112, "CXLY,ON,", "CXLY,OFF#"),
        R56(120, "SNDREC,1#", "SNDREC,0#"),
        S718L(131, "VOX,123456,1,", "VOX,123456,0,"),
        S21L(137, "VOX,123456,1,", "VOX,123456,0,"),
        G510(140, "SZCS#VOICE_CTRL_EN=1", "SZCS#VOICE_CTRL_EN=0"),
        G610(141, "SZCS#VOICE_CTRL_EN=1", "SZCS#VOICE_CTRL_EN=0"),
        G412(142, "SODALM,ON#", "SODALM,OFF#"),
        S16LD(143, "SODALM,ON,", "SODALM,OFF#"),
        S16LX(144, "SODALM,ON,", "SODALM,OFF#"),
        S16LZ(145, "SODALM,ON,", "SODALM,OFF#"),
        S708L(146, "VOX,123456,1,", "VOX,123456,0,"),
        S16LQ(147, "SODALM,ON,", "SODALM,OFF#"),
        S16LP(148, "SODALM,ON,", "SODALM,OFF#"),
        G12(167, "SODALM,ON#", "SODALM,OFF#"),
        G480X(168, "SODALM,ON#", "SODALM,OFF#"),
        G480Z(169, "SODALM,ON#", "SODALM,OFF#"),
        G480D(170, "SODALM,ON#", "SODALM,OFF#"),
        G480Q(171, "SODALM,ON#", "SODALM,OFF#"),
        G480P(172, "SODALM,ON#", "SODALM,OFF#"),

        G612(182, "DB,1", "DB,0"),
        G431(183, "DB,1", "DB,0"),
        G481X(184, "DB,1", "DB,0"),
        G481Z(185, "DB,1", "DB,0"),
        G481D(186, "DB,1", "DB,0"),
        G432(187, "DB,1", "DB,0"),

        G710(188, "SODALM,ON", "SODALM,OFF#"),
        G440(189, "SODALM,ON", "SODALM,OFF#"),
        G430(190, "SODALM,ON", "SODALM,OFF#"),
        G611(191,"SODALM,ON","SODALM,OFF#"),
        G511(192,"SODALM,ON","SODALM,OFF#"),

        I1(195, "VOX,123456,1,", "VOX,123456,0,"),

        G612A(204,"SODALM,ON,0,3,2,120#","SODALM,OFF#"),

        S18L(210,"SODALM,ON,0,3,2,120#","SODALM,OFF#"),
        S18LX(211,"SODALM,ON,0,3,2,120#","SODALM,OFF#"),
        S18LZ(212,"SODALM,ON,0,3,2,120#","SODALM,OFF#"),
        S18LQ(213,"SODALM,ON,0,3,2,120#","SODALM,OFF#"),
        S18LP(214,"SODALM,ON,0,3,2,120#","SODALM,OFF#"),
        R56LF(219,"RECORD,2","RECORD,1,30#"),

        G416(226, "SODALM,ON,", "SODALM,OFF#"),
        G417(227, "SODALM,ON,", "SODALM,OFF#"),
        CH11(254,"AMIC,1","AMIC,0"),
        iH11(255,"AMIC,1","AMIC,0"),

        CD11(257, "SODALM,ON,", "SODALM,OFF#"),
        CD12(258, "SODALM,ON,", "SODALM,OFF#"),
        CD15(259, "SODALM,ON,", "SODALM,OFF#"),
        CD17(260, "SODALM,ON,", "SODALM,OFF#"),
        CD18(261, "SODALM,ON,", "SODALM,OFF#"),
        CD71(262,"SODALM,ON,0,3,2,120#","SODALM,OFF#"),
        PD11(263, "SODALM,ON", "SODALM,OFF#"),
        TR11(264, "RECORD,2", "RECORD,0"),
        ;

        /** 型号ID */
        private Integer machineType;
        /** 开启智能录音指令 */
        private String smartVoiceOpen;
        /** 关闭智能录音指令 */
        private String smartVoiceClose;

        SmartVoice(Integer machineType, String smartVoiceOpen, String smartVoiceClose) {
            this.machineType = machineType;
            this.smartVoiceOpen = smartVoiceOpen;
            this.smartVoiceClose = smartVoiceClose;
        }

        public Integer getMachineType() {
            return machineType;
        }

        public void setMachineType(Integer machineType) {
            this.machineType = machineType;
        }

        public String getSmartVoiceOpen() {
            return smartVoiceOpen;
        }

        public void setSmartVoiceOpen(String smartVoiceOpen) {
            this.smartVoiceOpen = smartVoiceOpen;
        }

        public String getSmartVoiceClose() {
            return smartVoiceClose;
        }

        public void setSmartVoiceClose(String smartVoiceClose) {
            this.smartVoiceClose = smartVoiceClose;
        }
    }

    public enum AutoVoice {
        /** 自动录音 持续录音*/
        S09(7, "<SPBSJ*P:BSJGPS*6M:1>", "<SPBSJ*P:BSJGPS*6M:0>"),
        S13(43, "<SPBSJ*P:BSJGPS*7J:1>", "<SPBSJ*P:BSJGPS*7J:0>"),
        S13B(86, "<SPBSJ*P:BSJGPS*7J:1>", "<SPBSJ*P:BSJGPS*7J:0>"),
        S16L(96, "CXLY,ON,", "CXLY,OFF#"),
        S16LA(97, "CXLY,ON,", "CXLY,OFF#"),
        S16LB(98, "CXLY,ON,", "CXLY,OFF#"),
        G510(140, "SZCS#REC_TIMING=19999", "SZCS#REC_TIMING=0"),
        G610(141, "SZCS#REC_TIMING=19999", "SZCS#REC_TIMING=0"),
        S16LD(143, "CXLY,ON,", "CXLY,OFF#"),
        S16LX(144, "CXLY,ON,", "CXLY,OFF#"),
        S16LZ(145, "CXLY,ON,", "CXLY,OFF#"),
        S16LQ(147, "CXLY,ON,", "CXLY,OFF#"),
        S16LP(148, "CXLY,ON,", "CXLY,OFF#"),
        G480X(168, "CXLY,ON#", "CXLY,OFF#"),
        G480Z(169, "CXLY,ON#", "CXLY,OFF#"),
        G480D(170, "CXLY,ON#", "CXLY,OFF#"),
        G480Q(171, "CXLY,ON#", "CXLY,OFF#"),
        G480P(172, "CXLY,ON#", "CXLY,OFF#"),
        G710(188, "CXLY,ON,", "CXLY,OFF#"),
        G440(189, "CXLY,ON,", "CXLY,OFF#"),
        G430(190, "CXLY,ON,", "CXLY,OFF#"),
        G611(191,"CXLY,ON,","CXLY,OFF#"),
        G511(192,"CXLY,ON,","CXLY,OFF#"),
        G612A(204, "CXLY,ON#", "CXLY,OFF#"),

        S18L(210, "CXLY,ON#", "CXLY,OFF#"),
        S18LX(211, "CXLY,ON#", "CXLY,OFF#"),
        S18LZ(212, "CXLY,ON#", "CXLY,OFF#"),
        S18LQ(213, "CXLY,ON#", "CXLY,OFF#"),
        S18LP(214, "CXLY,ON#", "CXLY,OFF#"),
        R56LF(219,"RECORD,3","RECORD,1,30#"),

        G416(226, "CXLY,ON,", "CXLY,OFF#"),
        G417(227, "CXLY,ON,", "CXLY,OFF#"),
        CH11(254,"RECTM,","AMIC,0"),
        CD11(257, "CXLY,ON,", "CXLY,OFF#"),
        CD12(258, "CXLY,ON,", "CXLY,OFF#"),
        CD15(259, "CXLY,ON,", "CXLY,OFF#"),
        CD17(260, "CXLY,ON,", "CXLY,OFF#"),
        CD18(261, "CXLY,ON,", "CXLY,OFF#"),
        CD71(262, "CXLY,ON#", "CXLY,OFF#"),
        PD11(263, "CXLY,ON,", "CXLY,OFF#"),
        TR11(264, "RECORD,3", "RECORD,0"),
        ;

        /** 型号ID */
        private Integer machineType;
        /** 开启自动录音指令 */
        private String autoVoiceOpen;
        /** 关闭自动录音指令 */
        private String autoVoiceClose;

        AutoVoice(Integer machineType, String autoVoiceOpen, String autoVoiceClose) {
            this.machineType = machineType;
            this.autoVoiceOpen = autoVoiceOpen;
            this.autoVoiceClose = autoVoiceClose;
        }

        public Integer getMachineType() {
            return machineType;
        }

        public void setMachineType(Integer machineType) {
            this.machineType = machineType;
        }

        public String getAutoVoiceOpen() {
            return autoVoiceOpen;
        }

        public void setAutoVoiceOpen(String autoVoiceOpen) {
            this.autoVoiceOpen = autoVoiceOpen;
        }

        public String getAutoVoiceClose() {
            return autoVoiceClose;
        }

        public void setAutoVoiceClose(String autoVoiceClose) {
            this.autoVoiceClose = autoVoiceClose;
        }
    }

    public enum HdSmartVoice {
        /** 高清智能录音 */
        S16LD(143, "GQSKLY,ON#", "GQSKLY,OFF#"),
        S16LX(144, "GQSKLY,ON#", "GQSKLY,OFF#"),
        S16LZ(145, "GQSKLY,ON#", "GQSKLY,OFF#"),
        ;

        /** 型号ID */
        private Integer machineType;
        /** 开启高清智能录音指令 */
        private String hdSmartVoiceOpen;
        /** 关闭高清智能录音指令 */
        private String hdSmartVoiceClose;

        HdSmartVoice(Integer machineType, String hdSmartVoiceOpen, String hdSmartVoiceClose) {
            this.machineType = machineType;
            this.hdSmartVoiceOpen = hdSmartVoiceOpen;
            this.hdSmartVoiceClose = hdSmartVoiceClose;
        }

        public Integer getMachineType() {
            return machineType;
        }

        public void setMachineType(Integer machineType) {
            this.machineType = machineType;
        }

        public String getHdSmartVoiceOpen() {
            return hdSmartVoiceOpen;
        }

        public void setHdSmartVoiceOpen(String hdSmartVoiceOpen) {
            this.hdSmartVoiceOpen = hdSmartVoiceOpen;
        }

        public String getHdSmartVoiceClose() {
            return hdSmartVoiceClose;
        }

        public void setHdSmartVoiceClose(String hdSmartVoiceClose) {
            this.hdSmartVoiceClose = hdSmartVoiceClose;
        }
    }

    public enum HdAutoVoice {
        /** 高清自动录音 */
        S16LD(143, "GQCXLY,ON,", "GQCXLY,OFF#"),
        S16LX(144, "GQCXLY,ON,", "GQCXLY,OFF#"),
        S16LZ(145, "GQCXLY,ON,", "GQCXLY,OFF#"),
        ;

        /** 型号ID */
        private Integer machineType;
        /** 开启高清自动录音指令 */
        private String hdAutoVoiceOpen;
        /** 关闭高清自动录音指令 */
        private String hdAutoVoiceClose;

        HdAutoVoice(Integer machineType, String hdAutoVoiceOpen, String hdAutoVoiceClose) {
            this.machineType = machineType;
            this.hdAutoVoiceOpen = hdAutoVoiceOpen;
            this.hdAutoVoiceClose = hdAutoVoiceClose;
        }

        public Integer getMachineType() {
            return machineType;
        }

        public void setMachineType(Integer machineType) {
            this.machineType = machineType;
        }

        public String getHdAutoVoiceOpen() {
            return hdAutoVoiceOpen;
        }

        public void setHdAutoVoiceOpen(String hdAutoVoiceOpen) {
            this.hdAutoVoiceOpen = hdAutoVoiceOpen;
        }

        public String getHdAutoVoiceClose() {
            return hdAutoVoiceClose;
        }

        public void setHdAutoVoiceClose(String hdAutoVoiceClose) {
            this.hdAutoVoiceClose = hdAutoVoiceClose;
        }
    }

    public enum LockDoor {
        /** 锁车门指令 */
        R12LE(118, "CTRDOOR,0#", "CTRDOOR,1#"),
        DWS4GM(176, "CTRDOOR,0#", "CTRDOOR,1#"),
        ;

        /** 型号ID */
        private Integer machineType;
        /** 锁车门指令 */
        private String lockDoorCmd;
        /** 开车门指令 */
        private String openDoorCmd;

        LockDoor(Integer machineType, String lockDoorCmd, String openDoorCmd) {
            this.machineType = machineType;
            this.lockDoorCmd = lockDoorCmd;
            this.openDoorCmd = openDoorCmd;
        }

        public Integer getMachineType() {
            return machineType;
        }

        public void setMachineType(Integer machineType) {
            this.machineType = machineType;
        }

        public String getLockDoorCmd() {
            return lockDoorCmd;
        }

        public void setLockDoorCmd(String lockDoorCmd) {
            this.lockDoorCmd = lockDoorCmd;
        }

        public String getOpenDoorCmd() {
            return openDoorCmd;
        }

        public void setOpenDoorCmd(String openDoorCmd) {
            this.openDoorCmd = openDoorCmd;
        }
    }
}
