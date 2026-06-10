package cn.agentScopeai.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ResponseCode {

    SUCCESS("0000", "成功"),
    UN_ERROR("0001", "未知失败"),
    ILLEGAL_PARAMETER("0002", "非法参数"),
    LOGIN_FAILED("0003", "登录失败，手机号或密码错误"),
    USER_NOT_EXIST("0004", "用户不存在"),
    AUTH_FAILED("0005", "未登录或登录已过期"),
    USER_ALREADY_EXISTS("0006", "用户已存在"),
    ;

    private String code;
    private String info;

}
