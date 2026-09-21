package com.cjh.mineaicodemother.core.saver;

import cn.hutool.core.util.StrUtil;
import com.cjh.mineaicodemother.ai.model.HtmlCodeResult;
import com.cjh.mineaicodemother.exception.ErrorCode;
import com.cjh.mineaicodemother.exception.ThrowUtils;
import com.cjh.mineaicodemother.model.enums.CodeGenTypeEnum;

public class HtmlCodeFileSaverTemplate extends CodeFileSaverTemplate<HtmlCodeResult> {
    @Override
    protected void saveFiles(HtmlCodeResult result, String baseDirPath) {

            writeToFile(baseDirPath, "index.html", result.getHtmlCode());
    }

    @Override
    public CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.HTML;
    }

    @Override
    protected void validateInput(HtmlCodeResult result) {
        super.validateInput(result);
        ThrowUtils.throwIf(StrUtil.isBlank(result.getHtmlCode()), ErrorCode.SYSTEM_ERROR, "Html文件不能为空");
    }
}
