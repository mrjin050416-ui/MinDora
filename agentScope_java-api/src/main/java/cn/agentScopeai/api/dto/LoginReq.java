package cn.agentScopeai.api.dto;

import lombok.Data;

@Data
public class LoginReq {

    private String userPhone;

    private String password;
}
