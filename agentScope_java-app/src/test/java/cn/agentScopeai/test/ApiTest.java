package cn.agentScopeai.test;

import cn.agentScopeai.api.dto.ChatEventVO;
import cn.agentScopeai.domain.agent.service.chatService;
import com.alibaba.fastjson.JSON;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import reactor.core.publisher.Flux;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class ApiTest {

    @Resource
    private chatService chatService;

    @Test
    public void test() {
        log.info("测试完成");
    }
    
    @Test
    public void test1() {
        Flux<ChatEventVO> resp = chatService.chat("你好","001",null);
        // 订阅并打印流式输出
        resp.doOnNext(chatEventVO -> 
                System.out.println(JSON.toJSONString(chatEventVO))
        ).blockLast();
    }

}
