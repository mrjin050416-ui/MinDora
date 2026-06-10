package cn.agentScopeai.infrastructure.dao.po;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentPo {

    private Integer id;

    private String userId;

    private Integer agentId;

    private String agentName;

    private String agentUrl;

    private String agentApiKey;

    private String agentModel;

    private String agentDesc;

}
