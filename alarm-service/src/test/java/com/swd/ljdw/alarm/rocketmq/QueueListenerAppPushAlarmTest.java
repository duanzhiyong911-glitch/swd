package com.swd.ljdw.alarm.rocketmq;

import com.swd.ljdw.alarm.AlarmApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = AlarmApplication.class)
class QueueListenerAppPushAlarmTest {
    @Autowired
    private QueueListenerPunchAlarm queueListenerPunchAlarm;

    @Autowired
    private QueueListenerAlarm queueListenerAlarm;

    @Test
    void onMessage() {
//        queueListenerAppPushAlarm.onMessage("[{\"alarmId\":\"1815987892288225282#2024-09-13 09:15:33#5\",\"alarmTime\":\"2024-09-13 09:15:33\",\"alarmType\":5,\"carId\":1822824502287925248,\"dir\":332,\"fkId\":1815987892288225282,\"fkIdType\":3,\"imei\":\"520111111111591\",\"lat\":23.145878,\"lon\":113.433795,\"machineName\":\"AaS16L-111591\",\"pointTime\":\"2024-09-13 09:15:33\",\"pointType\":1,\"remark\":\"60\",\"speed\":63},{\"alarmId\":\"1820337959522533376#2024-09-13 09:15:33#5\",\"alarmTime\":\"2024-09-13 09:15:33\",\"alarmType\":5,\"carId\":1822824502287925248,\"dir\":332,\"fkId\":1820337959522533376,\"fkIdType\":3,\"imei\":\"520111111111591\",\"lat\":23.145878,\"lon\":113.433795,\"machineName\":\"AaS16L-111591\",\"pointTime\":\"2024-09-13 09:15:33\",\"pointType\":1,\"remark\":\"60\",\"speed\":63},{\"alarmId\":\"1822824502287925248#2024-09-13 09:15:33#5\",\"alarmTime\":\"2024-09-13 09:15:33\",\"alarmType\":5,\"carId\":1822824502287925248,\"dir\":332,\"fkId\":1822824502287925248,\"fkIdType\":4,\"imei\":\"520111111111591\",\"lat\":23.145878,\"lon\":113.433795,\"machineName\":\"AaS16L-111591\",\"pointTime\":\"2024-09-13 09:15:33\",\"pointType\":1,\"remark\":\"60\",\"speed\":63}]");
    }


    @Test
    void alarmTest () {

        String json = "{\"alarm\":\":114,1000425\",\"altitude\":0,\"dir\":254,\"exData\":\"auxSwitch=1;humidity=30;idleAlarm=1;ob=88;ob1=0;ov=79;ov1=0;res=229;resex=148;s=1;v=16608\",\"exDataMap\":{\"res\":\"229\",\"ob\":\"88\",\"s\":\"1\",\"idleAlarm\":\"1\",\"resex\":\"148\",\"v\":\"16608\",\"ov\":\"79\",\"humidity\":\"30\",\"auxSwitch\":\"1\",\"ov1\":\"0\",\"ob1\":\"0\"},\"filterValidAlarm\":\":114\",\"imei\":\"521000000122302\",\"isStop\":false,\"lat\":23.211949,\"lon\":113.377724,\"longTime\":1746671790000,\"oldDataFlag\":false,\"pointDt\":\"1746671790000\",\"pointType\":1,\"remark\":\"dt=2025-05-08 02:36:30;\",\"signalMile\":77,\"speed\":1,\"statFlag\":\"1\",\"status\":\"5\",\"stopTime\":0,\"terStatusFlag\":false} ";
        queueListenerAlarm.onMessage(json);
        //        queueListenerAlarm.onMessage("{\"alarm\":\"89\",\"altitude\":0,\"dir\":0,\"exData\":\"StorageFailureLocation=0,;memoryStatus=4;s=1\",\"exDataMap\":{\"s\":\"1\",\"StorageFailureLocation\":\"0,\",\"memoryStatus\":\"4\"},\"filterValidAlarm\":\"\",\"imei\":\"863015610005340\",\"isStop\":false,\"lat\":23.168672,\"lon\":113.434114,\"longTime\":1726211543000,\"oldDataFlag\":false,\"pointDt\":\"1726211543000\",\"pointType\":1,\"remark\":\"dt=2024-09-13 07:12:14;\",\"signalMile\":0,\"speed\":0,\"statFlag\":\"1\",\"status\":\"5:8\",\"stopTime\":0,\"terStatusFlag\":false}");
    }

    @Test
    void punchAlarmTest(){
        queueListenerPunchAlarm.onMessage("{\n" +
                "  \"createTime\":\"2025-03-10 18:20:44\",\n" +
                "  \"imei\":\"861713006574103\",\n" +
                "  \"lat\":23.172412,\n" +
                "  \"lon\":113.445936,\n" +
                "  \"punchTime\":\"2025-03-10 10:20:47\",\n" +
                "  \"recordId\":1899042733708804096,\n" +
                "  \"state\":0,\n" +
                "  \"type\":2,\n" +
                "  \"updateTime\":\"2025-03-10 18:20:44\"\n" +
                "}");
    }
}