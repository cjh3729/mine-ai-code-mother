package com.cjh.mineaicodemother.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScreenshotUtilsTest {


    @Test
    void saveWebPageScreenshot() {
        WebScreenshotUtils.saveWebPageScreenshot("https://www.codefather.cn");

    }
}