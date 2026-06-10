package cn.agentScopeai.test;

import cn.agentScopeai.infrastructure.adapter.repository.DatabaseSession;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.model.OpenAIChatModel;
import cn.agentScopeai.infrastructure.adapter.repository.DatabaseSession;
import io.agentscope.core.session.JsonSession;
import io.agentscope.core.session.Session;
import io.agentscope.core.state.SessionKey;
import io.agentscope.core.state.SimpleSessionKey;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
@ActiveProfiles("dev")
public class ChatSessionTest {

    @Test
    public void test1() {
        InMemoryMemory memory = new InMemoryMemory();
        ReActAgent agent = ReActAgent.builder()
                .name("Jarvis")
                .memory(memory)
                .sysPrompt("你是一个名为 Jarvis 的助手")
                .model(OpenAIChatModel.builder()
                        .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                        .modelName("qwen3.6-35b-a3b")
                        .apiKey("sk-7c36391fbd0643d883e59bbc32f09b6d")
                        .build()
                )
                .build();
        // 设置会话
        String userId = "001";
        String sessionId = userId + "_" + "session_001";
        Path sessionPath = Path.of(System.getProperty("user.home"), ".agentscope", "sessions");
        Session session = new JsonSession(sessionPath);

        // 加载已有会话（如存在）
        if (agent.loadIfExists(session, sessionId)) {
            System.out.println("已加载会话: " + sessionId);
        } else {
            System.out.println("新建会话: " + sessionId);
        }

        // 使用 Agent
        Msg userMsg = Msg.builder()
                .role(MsgRole.USER)
                .content(TextBlock.builder().text("你是谁，你叫什么名字").build())
                .build();
        Msg response = agent.call(userMsg).block();
        Assert.assertNotNull(response);
        System.out.println("response: " + response.getTextContent());
        // 保存会话
        agent.saveTo(session, sessionId);
        System.out.println("会话已保存");
    }

    @Test
    public void test2() {
        /*InMemoryMemory memory = new InMemoryMemory();
        Session session = createSession();
        memory.loadFrom(session, SimpleSessionKey.of(sessionId));
        List<Msg> messages = memory.getMessages();
        return messages.stream()
                .map(msg -> new MessageVO(String.valueOf(msg.getRole()), msg.getTextContent()))
                .filter(vo -> vo.getContent() != null && !vo.getContent().isBlank())
                .toList();*/
        String userId = "001";
        String sessionId = userId + "_" + "session_001";
        Path sessionPath = Path.of(System.getProperty("user.home"), ".agentscope", "sessions");
        Session session = new JsonSession(sessionPath);
        InMemoryMemory memory = new InMemoryMemory();
        memory.loadFrom(session, SimpleSessionKey.of(sessionId));
        List<Msg> messages = memory.getMessages();
        messages.forEach(msg -> {
            System.out.println(msg.getTextContent());
        });
    }

    @Resource
    private DatabaseSession databaseSession;

    @Test
    public void testSaveDatabase() {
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
        Msg userMsg = Msg.builder()
                .role(MsgRole.USER)
                .content(TextBlock.builder().text("你好啊").build())
                .build();
        Msg response = agent.call(userMsg).block();
        Assert.assertNotNull(response);
        System.out.println("response: " + response.getTextContent());
        String userId = "002";
        String sessionId = userId + "_" + "session_002";
        agent.saveTo(databaseSession, SimpleSessionKey.of(sessionId));
        System.out.println("会话保存到数据库成功！");
    }

    @Test
    public void testLoadDatabase() {
        InMemoryMemory memory = new InMemoryMemory();
        String userId = "001";
        String sessionId = userId + "_" + "session_003";
        memory.loadFrom(databaseSession, SimpleSessionKey.of(sessionId));
        List<Msg> messages = memory.getMessages();
        messages.forEach(msg ->
                System.out.println(msg.getRole() + ": " + msg.getTextContent())
        );
    }

    @Test
    public void deleteSession() {
        String userId = "001";
        String sessionId = userId + "_" + "session_003";
        SessionKey sessionKey = SimpleSessionKey.of(sessionId);
        // 删除会话
        databaseSession.delete(sessionKey);
        System.out.println("会话已删除");
        // 验证会话已被删除
        boolean existsAfter = databaseSession.exists(sessionKey);
        System.out.println("删除后会话存在: " + existsAfter);
    }

    @Test
    public void listSessionKeys() {
        Set<SessionKey> sessionKeysAfter = databaseSession.listSessionKeys();
        System.out.println("删除后会话列表: ");
        sessionKeysAfter.forEach(key -> System.out.println("  - " + key));
    }
}
