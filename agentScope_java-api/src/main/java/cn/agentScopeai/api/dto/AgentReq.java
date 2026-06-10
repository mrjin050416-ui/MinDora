package cn.agentScopeai.api.dto;


import lombok.Data;

@Data
public class AgentReq {

    private String userId;

    private String agentName;

    private String agentUrl;

    private String agentApiKey;

    private String agentModel;

    private String agentDesc;

}
