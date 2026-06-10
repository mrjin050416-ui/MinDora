package cn.agentScopeai.domain.agent.service.impl;

import cn.agentScopeai.api.dto.ChatEventVO;
import cn.agentScopeai.api.dto.SessionKeyVO;
import cn.agentScopeai.domain.agent.adapter.repository.chatRepository;
import cn.agentScopeai.domain.agent.model.entity.AgentList;
import cn.agentScopeai.domain.agent.model.entity.ListSessions;
import cn.agentScopeai.domain.agent.service.chatService;
import cn.agentScopeai.types.common.UserContext;
import cn.agentScopeai.types.enums.ChatEventTypeEnum;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.Event;
import io.agentscope.core.agent.StreamOptions;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.model.OpenAIChatModel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
public class chatServiceImpl implements chatService {

    @Resource
    private chatRepository chatRepository;


    @Override
    public Flux<ChatEventVO> chat(String message, String sessionId, AgentList agentList) {
        String userId = UserContext.getUserId();
        String agentUrl = agentList.getAgentUrl();
        String agentModel = agentList.getAgentModel();
        String agentApiKey = agentList.getAgentApiKey();
        ReActAgent agent = ReActAgent.builder()
                .name("Mindora")
                .sysPrompt("你是一个名为 Mindora 的助手")
                .model(OpenAIChatModel.builder()
                        .baseUrl(agentUrl)
                        .modelName(agentModel)
                        .apiKey(agentApiKey)
                        .build()
                )
                .build();


        // 先加载历史会话
        chatRepository.loadMessage(agent, sessionId, userId);

        Flux<Event> events = agent.stream(
                Msg.builder().role(MsgRole.USER).textContent(message).build(),
                StreamOptions.defaults()
        );

        AtomicBoolean hasReply = new AtomicBoolean(false);
        return events.mapNotNull(event -> {
            String content = event.getMessage().getTextContent();
            String eventType = String.valueOf(event.getType());
            if ("REASONING".equals(eventType) && !event.isLast() && !content.trim().isEmpty()) {
                hasReply.set(true);
                return ChatEventVO.builder()
                        .eventData(content)
                        .eventType(ChatEventTypeEnum.DATA.getValue())
                        .build();
            } else if (event.isLast()) {
                return ChatEventVO.builder()
                        .eventType(ChatEventTypeEnum.STOP.getValue())
                        .build();
            }
            return null;
        }).doFinally(signalType -> {
            if (hasReply.get()) {
                chatRepository.saveMessage(agent, sessionId, userId);
            }
        }); 
    }

    @Override
    public List<SessionKeyVO> listSessionKeys() {
        return chatRepository.listSessionKeys(UserContext.getUserId());
    }

    @Override
    public List<ListSessions> listMessageBySessionId(String sessionId) {
        return chatRepository.listMessageBySessionId(sessionId, UserContext.getUserId());
    }

    @Override
    public void deleteSession(String sessionId,String userId) {
        chatRepository.deleteSession(sessionId,userId);
    }

}
