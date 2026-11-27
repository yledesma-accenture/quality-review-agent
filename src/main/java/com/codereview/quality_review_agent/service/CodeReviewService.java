package com.codereview.quality_review_agent.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CodeReviewService {

    public List<String> reviewCode(String code) {
        List<String> findings = new ArrayList<>();

        if (code.contains("System.out.println")) {
            findings.add("QUALITY: Evitar System.out.println. Considerar usar un logger. ");
        }

        if (code.contains("printStackTrace")) {
            findings.add("QUALITY: Evitar printStackTrace. Considerar usar un logger. ");
        }

        if (findings.isEmpty()) {
            findings.add("No se encontraron problemas de calidad en el código.");
        }

        return findings;
    }
}
