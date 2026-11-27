package com.codereview.quality_review_agent.service;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodeReviewServiceTest {

    private final CodeReviewService codeReviewService = new CodeReviewService();

    @Test
    void shouldDetectSystemOutPrintln() {
        String code = "public class Test { public static void main(String[] args) { System.out.println(\"Hello\"); } }";
        List<String> findings = codeReviewService.reviewCode(code);

        assertEquals(1, findings.size());
        assertTrue(findings.contains("QUALITY: Evitar System.out.println. Considerar usar un logger. "));
    }

    @Test
    void shouldReturnsNoFindingForCleanCode() {
        String code = "public class Test { public int sum(int a, int b) { return a + b; } }";
        List<String> findings = codeReviewService.reviewCode(code);

        assertEquals(1, findings.size());
        assertTrue(findings.contains("No se encontraron problemas de calidad en el código."));
    }
}
