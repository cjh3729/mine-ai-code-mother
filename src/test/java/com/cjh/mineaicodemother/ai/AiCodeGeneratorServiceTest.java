package com.cjh.mineaicodemother.ai;

import com.cjh.mineaicodemother.ai.model.HtmlCodeResult;
import com.cjh.mineaicodemother.ai.model.MultiFileCodeResult;
import dev.langchain4j.data.message.UserMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class AiCodeGeneratorServiceTest {

    @Resource
    AiCodeGeneratorServiceFactory aiCodeGeneratorServiceFactory;

    @Test
    void generatorHTMLCode() {
        AiCodeGeneratorService aiCodeGeneratorService=aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(0L);
        HtmlCodeResult html = aiCodeGeneratorService.generateHtmlCode("做个cjh的博客,不超过20行");
        log.info("html:{}",html);
    }

    @Test
    void generatorMultiFileCode() {
        AiCodeGeneratorService aiCodeGeneratorService=aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(0L);

        MultiFileCodeResult s = aiCodeGeneratorService.generateMultiFileCode("做个cjh的留言板,不超过50行");
        log.info("html:{}",s);
    }

    @Test
    void testChatMemory() {
        AiCodeGeneratorService aiCodeGeneratorService=aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(0L);

        HtmlCodeResult result = aiCodeGeneratorService.generateHtmlCode("做个cjh的工具网站，总代码量不超过 20 行");
        Assertions.assertNotNull(result);
        result = aiCodeGeneratorService.generateHtmlCode( "不要生成网站，告诉我你刚刚做了什么？");
        Assertions.assertNotNull(result);
        result = aiCodeGeneratorService.generateHtmlCode( "做个cjh的工具网站，总代码量不超过 20 行");
        Assertions.assertNotNull(result);
        result = aiCodeGeneratorService.generateHtmlCode( "不要生成网站，告诉我你刚刚做了什么？");
        Assertions.assertNotNull(result);
    }

}