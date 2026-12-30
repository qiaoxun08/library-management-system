package com.library.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XssFilterTest {

    @Test
    void cleansNestedJsonStringsWithoutChangingJsonShape() {
        String cleaned = XssFilter.cleanJsonBody("{\"items\":[[\"<script>alert(1)</script>\"]],\"nested\":{\"value\":\"javascript:\"}}");
        assertFalse(cleaned.contains("<script"));
        assertTrue(cleaned.contains("items"));
        assertTrue(cleaned.contains("nested"));
    }

    @Test
    void removesActiveSyntaxBeforeHtmlEncoding() {
        String cleaned = XssFilter.cleanXss("<img src=x onerror=alert(1)>");
        assertFalse(cleaned.contains("onerror"));
        assertTrue(cleaned.contains("&lt;img"));
    }
}
