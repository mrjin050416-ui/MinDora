package cn.agentScopeai.domain.agent.service;

import cn.agentScopeai.api.dto.ChatEventVO;
import cn.agentScopeai.api.dto.SessionKeyVO;
import cn.agentScopeai.domain.agent.model.entity.AgentList;
import cn.agentScopeai.domain.agent.model.entity.ListSessions;
import reactor.core.publisher.Flux;
import java.util.List;


public interface chatService {

    Flux<ChatEventVO> chat(String message, String sessionId , AgentList agentList );

    List<SessionKeyVO> listSessionKeys();

    List<ListSessions> listMessageBySessionId(String sessionId);

    void deleteSession(String sessionId,String userId);

}
