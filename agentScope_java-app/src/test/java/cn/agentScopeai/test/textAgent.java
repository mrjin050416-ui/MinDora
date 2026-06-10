package cn.agentScopeai.test;

import cn.agentScopeai.api.dto.ChatEventVO;
import cn.agentScopeai.types.enums.ChatEventTypeEnum;
import com.alibaba.fastjson.JSON;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.Event;
import io.agentscope.core.agent.StreamOptions;
import io.agentscope.core.event.AgentEventType;
import io.agentscope.core.event.TextBlockDeltaEvent;
import io.agentscope.core.event.ToolCallStartEvent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.message.UserMessage;
import io.agentscope.core.model.OpenAIChatModel;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import reactor.core.publisher.Flux;


@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class textAgent {


    @Test
    public void test() {
        ReActAgent jarvis = ReActAgent.builder()
                .name("Jarvis")
                .sysPrompt("你是一个名为 Jarvis 的助手")
                .model(OpenAIChatModel.builder()
                        .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                        .modelName("qwen3.6-35b-a3b")
                        .apiKey("sk-7c36391fbd0643d883e59bbc32f09b6d")
                        .build()
                )
                .build();
        // 发送消息
        Msg msg = Msg.builder()
                .textContent("你好！Jarvis，现在几点了？")
                .build();
        Msg response = jarvis.call(msg).block();
        Assert.assertNotNull(response);
        System.out.println(response.getTextContent());
    }

    @Test
    public void chat() {
        ReActAgent agent = ReActAgent.builder()
                .name("Jarvis")
                .sysPrompt("你是一个名为 Jarvis 的助手")
                .model(OpenAIChatModel.builder()
                        .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                        .modelName("qwen3.6-35b-a3b")
                        .apiKey("sk-7c36391fbd0643d883e59bbc32f09b6d")
                        .build()
                )
                .build();
        /*Flux<Event> events = agent.stream(
                List.of(Msg.builder().role(MsgRole.USER).textContent("你好").build()),
                StreamOptions.defaults());*/
        Flux<Event> events = agent.stream(
                Msg.builder().role(MsgRole.USER).textContent("你是哪家公司的").build(),
                StreamOptions.defaults());

        // 订阅并打印每个事件 - ChatEventVO 格式
        events.doOnNext(event -> {
            ChatEventVO chatEventVO = null;
            String content = event.getMessage() != null ? event.getMessage().getTextContent() : null;
            // 如果有内容，作为数据事件（1001）
            if (content != null && !content.isEmpty()) {
                chatEventVO = ChatEventVO.builder()
                        .eventData(content)
                        .eventType(ChatEventTypeEnum.DATA.getValue())
                        .build();
            }
            // 如果是最后一个事件，发送停止事件（1002）
            if (event.isLast()) {
                chatEventVO = ChatEventVO.builder()
                        .eventType(ChatEventTypeEnum.STOP.getValue())
                        .build();
            }
            if (chatEventVO != null) {
                System.out.println(JSON.toJSONString(chatEventVO));
            }
        }).blockLast();
    }


}
