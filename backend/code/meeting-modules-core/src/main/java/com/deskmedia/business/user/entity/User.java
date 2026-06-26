package com.deskmedia.business.user.entity;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.annotation.Note;
import com.deskmedia.base.BaseTenantEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldNameConstants;

import java.util.*;

@Data
@FieldNameConstants
@TableName("tbl_user")
@EqualsAndHashCode(of = "pkid", callSuper = true)
public class User extends BaseTenantEntity {

    /**
     * 默认超级管理员id
     */
    public static final String DEFAULT_SUPER_ADMIN_ID = "00000000000000000000000000000001";

    /**
     * 默认系统管理员id
     */
    public static final String DEFAULT_XT_ADMIN_ID = "00000000000000000000000000000002";

    /**
     * 默认授权管理员id
     */
    public static final String DEFAULT_SQ_ADMIN_ID = "00000000000000000000000000000003";

    /**
     * 默认审计管理员id
     */
    public static final String DEFAULT_SJ_ADMIN_ID = "00000000000000000000000000000004";


    /**
     * 管理员id集合
     */
    public static final List<String> ADMIN_IDS = Arrays.asList(User.DEFAULT_SUPER_ADMIN_ID, User.DEFAULT_XT_ADMIN_ID, User.DEFAULT_SQ_ADMIN_ID, User.DEFAULT_SJ_ADMIN_ID);


    /**
     * 用户名称最大长度
     */
    public static final int USER_NAME_MAX_LENGTH = 15;

    /**
     * 用户登录名最大长度
     */
    public static final int USER_CODE_MAX_LENGTH = 15;

    /**
     * 用户密码最小长度
     */
    public static final int USER_CODE_MIN_LENGTH = 6;

    /**
     * 用户排序号格式化
     */
    public static final String USER_TOTAL_SORT_FORMAT = "%04d";

    /**
     * 默认用户排序号
     */
    public static final int DEFAULT_USER_SORT = 9999;

    /**
     * 默认排序号（包含职位、部门、用户排序号）
     */
    public static final String DEFAULT_SORT = Position.DEFAULT_POSITION_SORT + "" + Department.DEFAULT_DEPARTMENT_SORT + "" + User.DEFAULT_USER_SORT;

    /**
     * 外部系统key
     */
    @JSONField(name = "guid")
    @TableField("external_key")
    private String externalKey;

    /**
     * 用户账户
     */
    @TableField("user_code")
    @Note("用户账户")
    private String userCode;

    /**
     * 用户密码
     */
    @TableField("user_pwd")
    @Note("用户密码")
    private String userPwd;

    /**
     * 用户名称
     */
    @TableField("user_name")
    @Note("用户名称")
    private String userName;

    /**
     * 用户名缩写
     */
    @TableField("user_initials")
    @Note("用户名缩写")
    private String userInitials;

    /**
     * 用户昵称
     */
    @TableField("nickname")
    @Note("用户昵称")
    private String nickname;

    /**
     * 用户类型：超级管理员=1,系统管理员=2,普通人员=4,工作人员=8,文秘人员=16
     */
    @TableField("user_type")
    @Note("用户类型")
    private Integer userType;

    /**
     * 用户性别：未知=0,男=1,女=2
     */
    @TableField("user_sex")
    @Note("用户性别")
    private Integer userSex;

    /**
     * 职务
     */
    @TableField("user_rank")
    @Note("职务")
    private String userRank;

    /**
     * 办公地点
     */
    @TableField("office_location")
    @Note("办公地点")
    private String officeLocation;

    /**
     * 用户卡号
     */
    @TableField("user_card_number")
    @Note("用户卡号")
    private String userCardNumber;

    /**
     * 隶属公司
     */
    @TableField("company")
    @Note("隶属公司")
    private String company;

    /**
     * 用户邮箱
     */
    @TableField("email")
    @Note("用户邮箱")
    private String email;

    /**
     * 手机号码
     */
    @TableField("phone")
    @Note("手机号码")
    private String phone;

    /**
     * 头像地址
     */
    @TableField("avatar_path")
    private String avatarPath;

    /**
     * 小头像地址
     */
    @TableField("small_avatar_path")
    private String smallAvatarPath;

    /**
     * 用户状态：正常=1,禁用=2,已删除=3,临时 = 8
     */
    @TableField("user_status")
    private Integer userStatus;

    /**
     * 联系信息
     */
    @TableField("contact_info")
    @Note("联系信息")
    private String contactInfo;

    /**
     * 排序, 12位数字（前4位是职位排序号，中间4位是部门排序号，后4位是用户排序号）
     */
    @TableField("sort")
    private String sort;



    /**
     * 人员密级
     */
    @TableField("encrypt_level")
    @Note("人员密级")
    private Integer encryptLevel;

    /**
     * 用户名称拼音
     */
    @TableField("user_name_pinyin")
    @ApiModelProperty(value = "用户名称拼音", required = true)
    @Note("用户名称拼音")
    private String userNamePinyin;

    /**
     * 用户来源(1.手动添加 2.钉钉人员同步)
     */
    @TableField("source_type")
    @ApiModelProperty(value = "用户来源(1.手动添加 2.钉钉人员同步)")
    private Integer sourceType;

    /**
     * 借还人员卡片id
     */
    @TableField("borrow_return_card_id")
    private String borrowReturnCardId;

    /**
     * 用户登录错误被锁定时间
     */
    @TableField("out_time")
    private Date outTime;

    /**
     * 用户登录超时时间
     */
    @TableField("pwd_out_time")
    private Date pwdOutTime;

    /**
     * 密码修改时间
     */
    @TableField("pwd_edit_date")
    private Date pwdEditDate;

    /**
     * 绑定IP
     */
    @Note("绑定IP")
    @TableField("address_ip")
    private String addressIp;

    /**
     * 绑定IP
     */
    @Note("绑定MAC")
    @TableField("address_mac")
    private String addressMac;

    /**
     * 授权内容
     */
    @TableField("authorized_Content")
    private String authorizedContent;

    /**
     * 授权意见
     */
    @TableField("authorized_remark")
    private String authorizedRemark;


    /**
     * 拓展字段
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 拓展字段
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 拓展字段
     */
    @TableField("ext3")
    private String ext3;


    @TableField(exist = false)
    private String dpts;
    @TableField(exist = false)
    private String dptsText;


    @TableField(exist = false)
    private String grouprank;
    @TableField(exist = false)
    private String grouprankText;

    /***
     * 用户所属部门id
     */
    @TableField(exist = false)
    private String departmentId;

    @ApiModelProperty(value = " 角色id")
    @TableField(exist = false)
    private Set<String> roleIds;


    @TableField(exist = false)
    private String token;

    /**
     * 部门信息
     */
    @ApiModelProperty(value = " 部门信息", hidden = true)
    @TableField(exist = false)
    private List<Department> departmentList;
    /**
     * 职位信息
     */
    @ApiModelProperty(value = " 职务信息", hidden = true)
    @TableField(exist = false)
    private List<Position> positionList;

    /**
     * 短信验证码
     **/
    @TableField(exist = false)
    private String smsVerifyCode;

    /**
     * 邮箱验证码
     **/
    @TableField(exist = false)
    private String emailVerifyCode;

    /**
     * 角色名称集合字符串
     */
    @TableField(exist = false)
    private String roleNameStr;

    /**
     * 是否是不允许操作人员权限的标识
     */
    @TableField(exist = false)
    private Boolean isPermission;

    /**
     * 人员上传的人脸图片base64数据
     */
    @TableField(exist = false)
    private String images;

    /**
     * 访问的ip地址
     */
    @TableField(exist = false)
    private String uploadUrl;

    /**
     * 人员总序号
     */
    @TableField(exist = false)
    private Long userTotalSort;

    /***
     * 借还人员卡片卡号
     */
    @TableField(exist = false)
    private String brUserCardNo;

    /**
     * 用户详细信息
     */
    @TableField(exist = false)
    private UserDetail userDetail;

    /***
     * 人脸识别照数量
     */
    @TableField(exist = false)
    private Integer faceDiscernCount;

    @TableField(exist = false)
    private String deptNames;

    @TableField(exist = false)
    private String encryptLevelText;

    /**
     * 用户排序号
     */
    @TableField(exist = false)
    private Integer userSort;


    public User() {
    }

    public User(String pkid) {
        this.pkid = pkid;
    }

    public User(String pkid, String borrowReturnCardId) {
        this.pkid = pkid;
        this.borrowReturnCardId = borrowReturnCardId;
    }

    public static Integer getRealUserSort(String sort){
        if(StrUtil.isBlank(sort) || sort.length() != 12){
            return User.DEFAULT_USER_SORT;
        }
        return Optional.ofNullable(sort).filter(StrUtil::isNotBlank).map(e -> e.substring(8)).map(Integer::valueOf).orElse(User.DEFAULT_USER_SORT);
    }



}