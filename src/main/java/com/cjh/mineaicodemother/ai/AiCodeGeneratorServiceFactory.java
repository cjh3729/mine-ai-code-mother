package com.cjh.mineaicodemother.ai;

import com.cjh.mineaicodemother.ai.guardall.PromptSafetyInputGuardrail;
import com.cjh.mineaicodemother.ai.guardall.RetryOutputGuardrail;
import com.cjh.mineaicodemother.exception.BusinessException;
import com.cjh.mineaicodemother.exception.ErrorCode;
import com.cjh.mineaicodemother.ai.tools.ToolManager;
import com.cjh.mineaicodemother.langgraph4j.util.SpringContextUtil;
import com.cjh.mineaicodemother.model.enums.CodeGenTypeEnum;
import com.cjh.mineaicodemother.service.ChatHistoryService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@Slf4j
public class AiCodeGeneratorServiceFactory {
    /**
     * 创建ai服务
     * @param streamingChatModel
     * @return
     */
    @Resource
    private RedisChatMemoryStore redisChatMemoryStore;
    @Resource(name="openAiChatModel")
    private ChatModel chatModel;

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private ToolManager toolManager;

    /**
     * AI 服务实例缓存
     * 缓存策略：
     * - 最大缓存 1000 个实例
     * - 写入后 30 分钟过期
     * - 访问后 10 分钟过期
     */
    private final Cache<String, AiCodeGeneratorService> serviceCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(Duration.ofMinutes(30))
            .expireAfterAccess(Duration.ofMinutes(10))
            .removalListener((key, value, cause) -> {
                log.debug("AI 服务实例被移除，cacheKey: {}, 原因: {}", key, cause);
            })
            .build();

    /**
     * 根据 appId 获取服务（带缓存）,兼容老逻辑
     */
    public AiCodeGeneratorService getAiCodeGeneratorService(long appId) {
        return getAiCodeGeneratorService(appId, CodeGenTypeEnum.HTML);
    }


    /**
     * 根据 appId 获取服务（带缓存）
     */
    public AiCodeGeneratorService getAiCodeGeneratorService(long appId, CodeGenTypeEnum codeGenType) {
        String cacheKey=buildCacheKey(appId, codeGenType);
        return serviceCache.get(cacheKey, k -> createAiCodeGeneratorService(appId, codeGenType));
    }

    /**
     * 创建新的 AI 服务实例
     */
    private AiCodeGeneratorService createAiCodeGeneratorService(long appId, CodeGenTypeEnum codeGenType) {
        // 根据 appId 构建独立的对话记忆
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory
                .builder()
                .id(appId)
                .chatMemoryStore(redisChatMemoryStore)
                .maxMessages(20)
                .build();
        // 从数据库加载历史对话到记忆中
        chatHistoryService.loadChatHistoryToMemory(appId, chatMemory, 20);
        // 根据代码生成类型选择不同的模型配置
        return switch (codeGenType) {
            // Vue 项目生成使用推理模型
            case VUE_PROJECT -> {
                StreamingChatModel reasoningStreamingChatModel = SpringContextUtil.getBean("reasoningStreamingChatModelPrototype", StreamingChatModel.class);
                yield  AiServices.builder(AiCodeGeneratorService.class)
                    .streamingChatModel(reasoningStreamingChatModel)
                    //框架问题不能直接传如果使用了memoryId的话就必须传Provider
                    .chatMemoryProvider(memoryId -> chatMemory)
                    .tools(
                            toolManager.getAllTools()
                    )
                    .hallucinatedToolNameStrategy(toolExecutionRequest -> ToolExecutionResultMessage.from(
                            toolExecutionRequest, "Error: there is no tool called " + toolExecutionRequest.name()
                    ))
                        //防止ai陷入循环一直调用工具,也可以使用退出工具
                        .maxSequentialToolsInvocations(20)
                        .inputGuardrails(new PromptSafetyInputGuardrail())
                        //为了流式输出不适用输出护轨
//                        .outputGuardrails(new RetryOutputGuardrail())
                    .build();
                }
            // HTML 和多文件生成使用默认模型
            case HTML, MULTI_FILE ->{
                    StreamingChatModel openAiStreamingChatModel = SpringContextUtil.getBean("streamingChatModelPrototype", StreamingChatModel.class);
                    yield AiServices.builder(AiCodeGeneratorService.class)
                    .chatModel(chatModel)
                    .streamingChatModel(openAiStreamingChatModel)
                    .chatMemory(chatMemory)
                            .inputGuardrails(new PromptSafetyInputGuardrail())
                            .maxSequentialToolsInvocations(20)
//                            .outputGuardrails(new RetryOutputGuardrail())
                    .build();
            }
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR,
                    "不支持的代码生成类型: " + codeGenType.getValue());
        };
    }

    private  String buildCacheKey(Long appId,CodeGenTypeEnum codeGenTypeEnum){
        return  appId+"_"+codeGenTypeEnum.getValue();
    }


}
