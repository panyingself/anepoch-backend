package com.keeay.anepoch.backend.service.dao.verification;

import com.keeay.anepoch.backend.commons.model.VerificationCode;
import com.keeay.anepoch.backend.service.dao.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface VerificationCodeMapper extends BaseMapper<VerificationCode> {

    /** 取一条未过期的验证码 */
    VerificationCode findActive(@Param("bizType") String bizType,
                                @Param("target") String target,
                                @Param("now") Date now);

    /** 按 biz+target 删除（验证成功后清理） */
    int deleteByBizAndTarget(@Param("bizType") String bizType,
                             @Param("target") String target);
}
