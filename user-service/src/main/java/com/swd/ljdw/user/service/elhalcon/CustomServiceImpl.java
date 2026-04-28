package com.swd.ljdw.user.service.elhalcon;

import cn.hutool.core.date.DateTime;
import com.swd.ljdw.user.mapper.core.InviteDao;
import com.swd.ljdw.user.entity.pojo.Invitation;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.util.StringUtil;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * @author admin
 */
@Slf4j
@Service
public class CustomServiceImpl implements CustomService {
    @Autowired
    private InviteDao inviteDao;

    @Override
    @Synchronized
    public String getInvitationCode(User user) {
        String invitationCode = inviteDao.getInvitationCode(user.getUserId());
        if (StringUtil.isEmpty(invitationCode)) {
            boolean successFlag = false;
            while (!successFlag) {
                //随机生成8位邀请码
                Random random = new Random();
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < 8; i++) {
                    result.append(random.nextInt(10));
                }
                invitationCode = result.toString();
                Invitation invitation = new Invitation();
                invitation.setUserId(user.getUserId());
                invitation.setUserType(user.getUserType());
                invitation.setInvitationCode(invitationCode);
                // todo 转成utc时间
                invitation.setCreateTime(DateTime.now());
                invitation.setUpdateTime(DateTime.now());
                int insert = inviteDao.insert(invitation);
                if (insert > 0) {
                    successFlag = true;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    log.error("线程睡眠异常：" + e.getMessage());
                    Thread.currentThread().interrupt();
                }
            }
        }
        return invitationCode;
    }

    @Override
    public Long getUserId(String invitationCode) {
        return inviteDao.getUserId(invitationCode);
    }
}
