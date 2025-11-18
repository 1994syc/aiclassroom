package com.qingxue.admin.modules.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 双象教学平台->消息中心->验证码表数据持久层接口
 *
 * @author 北京执象科技
 * @since 2020-10-20
 */
@Mapper
public interface CheckcodeMapper {

    /**
     * 验证验证码是否有效
     *
     * @param receiver
     * @param checkcode
     * @return
     */
    Integer verifyCheckCode(@Param("receiver") String receiver,
                            @Param("checkcode") String checkcode);

}
