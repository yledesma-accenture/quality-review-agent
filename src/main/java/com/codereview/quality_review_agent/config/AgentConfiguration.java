package com.codereview.quality_review_agent.config;

import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentInterface;
import org.a2aproject.sdk.spec.AgentSkill;
import org.a2aproject.sdk.spec.TransportProtocol;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AgentConfiguration {
    @Bean
    public AgentCard agentCard() {
        AgentSkill reviewSkill = AgentSkill.builder()
                .id("code_review")
                .name("Java Code Review")
                .description("Detecta problemas de calidad en código Java")
                .tags(List.of("java", "quality", "review"))
                .build();
        return AgentCard.builder()
                .name("Quality Review Agent")
                .description("Agente especializado en revisión de código Java")
                .version("2.0.0")
                .supportedInterfaces(List.of(
                        new AgentInterface(TransportProtocol.JSONRPC.asString(), "http://localhost:8081/a2a")))
                .capabilities(AgentCapabilities.builder().streaming(false).build())
                .defaultInputModes(List.of("text"))
                .defaultOutputModes(List.of("text"))
                .skills(List.of(reviewSkill))
                .build();
    }
}