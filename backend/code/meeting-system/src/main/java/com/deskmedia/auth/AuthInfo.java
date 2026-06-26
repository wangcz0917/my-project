package com.deskmedia.auth;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.util.Date;

/**
 * Created with IntelliJ IDEA.
 * Description: 授权信息
 *
 * @Author:chenjiacheng
 * @Date: 2018/5/10 9:18
 */

@Data
@Accessors(chain = true)
@EqualsAndHashCode(of = "userId")
public class AuthInfo implements Serializable {

    /**
     * 用户ID
     */
    private String userId;
    /**
     * 用户账户
     */
    private String userCode;
    /**
     * 用户昵称
     */
    private String nickName;
    /**
     * 当前操作会议ID
     */
    private String meetingId;
    /**
     * 当前操作会议名称
     */
    private String meetingName;

    /**
     * 当前操作会议室主键
     */
    private String roomId;

    /**
     * 当前操作会议室编号
     */
    private String roomNo;


    /**
     * 创建时间
     */
    private Date createDate;



}
