package cn.agentScopeai.infrastructure.dao.po;

import lombok.Data;

import java.util.Date;

@Data
public class UserPo {

    private Integer id;

    private String userId;

    private String userUrl;

    private String userPhone;

    private String userName;

    private String password;

    private Date createTime;

    private Date updateTime;

}
