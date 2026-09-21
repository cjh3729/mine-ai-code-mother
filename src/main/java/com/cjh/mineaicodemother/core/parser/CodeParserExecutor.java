package com.cjh.mineaicodemother.core.parser;

import com.cjh.mineaicodemother.ai.model.MultiFileCodeResult;
import com.cjh.mineaicodemother.exception.BusinessException;
import com.cjh.mineaicodemother.exception.ErrorCode;
import com.cjh.mineaicodemother.model.enums.CodeGenTypeEnum;

public class CodeParserExecutor {
    private  static  final HtmlCodeParser htmlCodeParser=new HtmlCodeParser();
    private  static  final MultiFileCodeParser multiFileCodeParser=new MultiFileCodeParser();
    /**
     * 执行代码解析
     * @param codeGenTypeEnum
     * @param content
     * @return
     */
    public  static Object  executeParser(CodeGenTypeEnum codeGenTypeEnum,String content){
        return switch (codeGenTypeEnum){
            case HTML -> htmlCodeParser.parseCode(content);
            case MULTI_FILE -> multiFileCodeParser.parseCode(content);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR,"不支持的代码生成格式");
        };
    }
}
