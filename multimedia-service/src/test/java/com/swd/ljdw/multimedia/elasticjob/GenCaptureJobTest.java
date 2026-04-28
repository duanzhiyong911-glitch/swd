package com.swd.ljdw.multimedia.elasticjob;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.mapper.core.AttachmentBatchMapper;
import org.apache.commons.compress.utils.Lists;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class GenCaptureJobTest {

    private static final List<String> CAPTURE_ATTACHMENT_BATCH_ID = Lists.newArrayList();

    static {
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810101");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810102");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810201");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810202");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810301");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810302");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810401");
        CAPTURE_ATTACHMENT_BATCH_ID.add("fffc597e4521473c994575fdc2810402");
    }

    @Autowired
    private AttachmentBatchMapper attachmentBatchMapper;


    @Test
    void test() {
        attachmentBatchMapper.updateExperienceAccountCaptureCreateTime(DateTimeUtil.addDays(-3), CAPTURE_ATTACHMENT_BATCH_ID);
    }

}