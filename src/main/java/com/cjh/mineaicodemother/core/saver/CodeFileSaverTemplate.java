package com.cjh.mineaicodemother.core.saver;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.cjh.mineaicodemother.constant.AppConstant;
import com.cjh.mineaicodemother.exception.ErrorCode;
import com.cjh.mineaicodemother.exception.ThrowUtils;
import com.cjh.mineaicodemother.model.enums.CodeGenTypeEnum;

import java.io.File;
import java.nio.charset.StandardCharsets;

/**
 * 抽象代码文件保存器-模板设计模式
 */

public abstract class CodeFileSaverTemplate<T> {

    // 文件保存根目录
    protected static final String FILE_SAVE_ROOT_DIR = AppConstant.CODE_OUTPUT_ROOT_DIR;

    public final File saveCode(T result,Long appId){
            validateInput(result);
        String baseDirPath = buildUniqueDir(appId);

        saveFiles(result, baseDirPath);

        return  new File(baseDirPath);
    }

    protected void validateInput(T result) {
        ThrowUtils.throwIf(result == null, ErrorCode.SYSTEM_ERROR,"结果对象不能为空");
    }

    /**
     * 写入单个文件
     */
    protected static void writeToFile(String dirPath, String filename, String content) {
        ThrowUtils.throwIf(content==null||content.isBlank(),ErrorCode.PARAMS_ERROR,"内容不能为空");
        String filePath = dirPath + File.separator + filename;
        FileUtil.writeString(content, filePath, StandardCharsets.UTF_8);
    }

    /**
     * 构建唯一目录路径：tmp/code_output/bizType_雪花ID
     */
    private String buildUniqueDir(Long appId) {
        ThrowUtils.throwIf(appId==null,ErrorCode.SYSTEM_ERROR,"appId不能为空");
        String codeType=getCodeType().getValue();
        String uniqueDirName = StrUtil.format("{}_{}",codeType, appId);
        String dirPath = FILE_SAVE_ROOT_DIR + File.separator + uniqueDirName;
        FileUtil.mkdir(dirPath);
        return dirPath;
    }

    protected   abstract  void saveFiles(T result,String baseDirPath);

    public abstract CodeGenTypeEnum getCodeType();

}
