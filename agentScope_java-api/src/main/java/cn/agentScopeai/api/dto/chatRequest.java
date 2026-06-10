package cn.agentScopeai.api.dto;


import lombok.Data;

@Data
public class chatRequest {

    private Integer agentId;

    private String message;

    private String sessionId;

}
