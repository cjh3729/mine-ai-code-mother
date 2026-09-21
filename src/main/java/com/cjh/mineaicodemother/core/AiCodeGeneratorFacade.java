package com.cjh.mineaicodemother.core;

import cn.hutool.json.JSONUtil;
import com.cjh.mineaicodemother.ai.AiCodeGeneratorService;
import com.cjh.mineaicodemother.ai.AiCodeGeneratorServiceFactory;
import com.cjh.mineaicodemother.ai.model.HtmlCodeResult;
import com.cjh.mineaicodemother.ai.model.MultiFileCodeResult;
import com.cjh.mineaicodemother.ai.model.message.AiResponseMessage;
import com.cjh.mineaicodemother.ai.model.message.ToolExecutedMessage;
import com.cjh.mineaicodemother.ai.model.message.ToolRequestMessage;
import com.cjh.mineaicodemother.constant.AppConstant;
import com.cjh.mineaicodemother.core.builder.VueProjectBuilder;
import com.cjh.mineaicodemother.core.parser.CodeParserExecutor;
import com.cjh.mineaicodemother.core.saver.CodeFileSaverExecutor;
import com.cjh.mineaicodemother.exception.BusinessException;
import com.cjh.mineaicodemother.exception.ErrorCode;
import com.cjh.mineaicodemother.model.enums.CodeGenTypeEnum;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.tool.ToolExecution;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;

/**
 * AI 代码生成外观类，组合生成和保存功能
 */
@Service
@Slf4j
public class AiCodeGeneratorFacade {


    @Resource
    private AiCodeGeneratorServiceFactory aiCodeGeneratorServiceFactory;


    @Resource
    private VueProjectBuilder vueProjectBuilder;


    /**
     * 统一入口：根据类型生成并保存代码
     *
     * @param userMessage     用户提示词
     * @param codeGenTypeEnum 生成类型
     * @param  appId 应用ID
     * @return 保存的目录
     */
    public File generateAndSaveCode(String userMessage, CodeGenTypeEnum codeGenTypeEnum,Long appId) {
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成类型为空");
        }
        return  generateAndSaveFileCode(userMessage,codeGenTypeEnum,appId);
    }


    private File generateAndSaveFileCode(String userMessage,CodeGenTypeEnum codeGenTypeEnum,Long appId) {


        // 根据 appId 获取对应的 AI 服务实例
        AiCodeGeneratorService aiCodeGeneratorService = aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(appId,codeGenTypeEnum);

        return switch (codeGenTypeEnum){
            case HTML -> {
              HtmlCodeResult htmlCodeResult=aiCodeGeneratorService.generateHtmlCode(userMessage);
              yield  CodeFileSaverExecutor.executeSaver(htmlCodeResult,codeGenTypeEnum,appId);
            }
            case MULTI_FILE -> {
                MultiFileCodeResult multiFileCodeResult=aiCodeGeneratorService.generateMultiFileCode(userMessage);
                yield  CodeFileSaverExecutor.executeSaver(multiFileCodeResult,codeGenTypeEnum,appId);
            }

            default -> {
                  String errorMessage = "不支持的生成类型：" + codeGenTypeEnum.getValue();
                  throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };

    }


    /**
     * 统一入口：根据类型生成并保存代码
     *
     * @param userMessage     用户提示词
     * @param codeGenTypeEnum 生成类型
     * @param  appId 应用ID
     * @return 保存的目录
     */
    public Flux<String> generateAndSaveCodeStream(String userMessage, CodeGenTypeEnum codeGenTypeEnum,Long appId) {


        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成类型为空");
        }
        // 根据 appId 获取对应的 AI 服务实例
        AiCodeGeneratorService aiCodeGeneratorService = aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(appId,codeGenTypeEnum);

        return switch (codeGenTypeEnum) {
            case HTML -> processCodeStream(userMessage,aiCodeGeneratorService.generateHtmlCodeStream(userMessage),CodeGenTypeEnum.HTML,appId);
            case MULTI_FILE -> processCodeStream(userMessage,aiCodeGeneratorService.generateMultiFileCodeStream(userMessage),CodeGenTypeEnum.MULTI_FILE,appId);
            case VUE_PROJECT ->{
                TokenStream tokenStream=aiCodeGeneratorService.generateVueProjectCodeStream(appId,userMessage);
               yield  processTokenStream(tokenStream,appId);

            }
            default -> {
                String errorMessage = "不支持的生成类型：" + codeGenTypeEnum.getValue();
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };
    }

    /**
     * 将 TokenStream 转换为 Flux<String>，并传递工具调用信息
     *
     * @param tokenStream TokenStream 对象
     * @return Flux<String> 流式响应
     */
    private Flux<String> processTokenStream(TokenStream tokenStream,Long appId) {
        return Flux.create(sink -> {
            tokenStream.onPartialResponse((String partialResponse) -> {
                        AiResponseMessage aiResponseMessage = new AiResponseMessage(partialResponse);
                        sink.next(JSONUtil.toJsonStr(aiResponseMessage));
                    })
                    .beforeToolExecution(beforeToolExecution -> {
                        ToolExecutionRequest request = beforeToolExecution.request();
                        ToolRequestMessage toolRequestMessage = new ToolRequestMessage(request);
                        sink.next(JSONUtil.toJsonStr(toolRequestMessage));
                    })
                    .onToolExecuted((ToolExecution toolExecution) -> {
                        ToolExecutedMessage toolExecutedMessage = new ToolExecutedMessage(toolExecution);
                        sink.next(JSONUtil.toJsonStr(toolExecutedMessage));
                    })
                    .onCompleteResponse((ChatResponse response) -> {
                        // 执行 Vue 项目构建（同步执行，确保预览时项目已就绪）
                        String projectPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + "vue_project_" + appId;
                        vueProjectBuilder.buildProject(projectPath);
                        sink.complete();
                    })

                    .onError((Throwable error) -> {
                        error.printStackTrace();
                        sink.error(error);
                    })
                    .start();
        });
    }



    private Flux<String> processCodeStream(String userMessage,Flux<String> codeSteam,CodeGenTypeEnum codeGenTypeEnum,Long appId) {


        StringBuilder stringBuilder=new StringBuilder();

        return codeSteam.doOnNext(chunk -> {
            stringBuilder.append(chunk);
        }).doOnComplete(() -> {
            try {
                String s = stringBuilder.toString();
                File saveDir = CodeFileSaverExecutor.executeSaver(CodeParserExecutor.executeParser(codeGenTypeEnum,s),codeGenTypeEnum,appId);
                log.info("保存成功,目录为:{}", saveDir);
            } catch (Exception e) {
                log.error("保存失败:{}", e.getMessage());
            }

        });
    }



//    /**
//     * 生成 HTML 模式的代码并保存
//     *
//     * @param userMessage 用户提示词
//     * @return 保存的目录
//     */
//    private File generateAndSaveHtmlCode(String userMessage) {
//        HtmlCodeResult result = aiCodeGeneratorService.generateHtmlCode(userMessage);
//        return CodeFileSaver.saveHtmlCodeResult(result);
//    }
//
//    /**
//     * 生成多文件模式的代码并保存
//     *
//     * @param userMessage 用户提示词
//     * @return 保存的目录
//     */
//    private File generateAndSaveMultiFileCode(String userMessage) {
//        MultiFileCodeResult result = aiCodeGeneratorService.generateMultiFileCode(userMessage);
//        return CodeFileSaver.saveMultiFileCodeResult(result);
//    }
//



//    /**
//     * 流式生成 HTML 模式的代码并保存
//     *
//     * @param userMessage 用户提示词
//     * @return 保存的目录
//     */
//    private Flux<String> generateAndSaveHtmlCodeStream(String userMessage) {
//        Flux<String> result = aiCodeGeneratorService.generateHtmlCodeStream(userMessage);
//        StringBuilder stringBuilder=new StringBuilder();
//        return result.doOnNext(chunk -> {
//            stringBuilder.append(chunk);
//        }).doOnComplete(() -> {
//            try {
//                String html = stringBuilder.toString();
//                HtmlCodeResult htmlCodeResult = CodeParser.parseHtmlCode(html);
//                File saveDir = CodeFileSaver.saveHtmlCodeResult(htmlCodeResult);
//                log.info("保存成功,目录为:{}", saveDir);
//            } catch (Exception e) {
//                log.error("保存失败:{}", e.getMessage());
//            }
//
//        });
//    }
//
//    /**
//     * 流式生成多文件模式的代码并保存
//     *
//     * @param userMessage 用户提示词
//     * @return 保存的目录
//     */
//    private Flux<String> generateAndSaveMultiFileCodeStream(String userMessage) {
//        Flux<String> result = aiCodeGeneratorService.generateMultiFileCodeStream(userMessage);
//        StringBuilder stringBuilder=new StringBuilder();
//        return result.doOnNext(chunk -> {
//            stringBuilder.append(chunk);
//        }).doOnComplete(() -> {
//            try {
//                String s = stringBuilder.toString();
//                MultiFileCodeResult multiFileCodeResult = CodeParser.parseMultiFileCode(s);
//                File saveDir = CodeFileSaver.saveMultiFileCodeResult(multiFileCodeResult);
//                log.info("保存成功,目录为:{}", saveDir);
//            } catch (Exception e) {
//                log.error("保存失败:{}", e.getMessage());
//            }
//
//        });
//    }
}
