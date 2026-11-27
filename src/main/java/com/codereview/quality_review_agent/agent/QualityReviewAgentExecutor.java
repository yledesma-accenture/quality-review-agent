package com.codereview.quality_review_agent.agent;

import com.codereview.quality_review_agent.service.CodeReviewService;
import lombok.extern.slf4j.Slf4j;
import org.a2aproject.sdk.server.agentexecution.AgentExecutor;
import org.a2aproject.sdk.server.agentexecution.RequestContext;
import org.a2aproject.sdk.server.tasks.AgentEmitter;
import org.a2aproject.sdk.spec.A2AError;
import org.a2aproject.sdk.spec.TextPart;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class QualityReviewAgentExecutor implements AgentExecutor {
    private final CodeReviewService codeReviewService;

    public QualityReviewAgentExecutor(CodeReviewService codeReviewService) {
        this.codeReviewService = codeReviewService;
    }

    @Override
    public void execute(RequestContext context, AgentEmitter emitter) throws A2AError {
        if (context.getTask() == null) {
            emitter.submit();
        }
        emitter.startWork();
        try {
            String code = context.getUserInput("\n");
            String result = code.isBlank()
                    ? "No se recibió código para revisar."
                    : String.join("\n", codeReviewService.reviewCode(code));
            emitter.addArtifact(List.of(new TextPart(result)));
            emitter.complete();
        } catch (Exception e) {
            log.error("Error durante la revisión de código: ", e);
            emitter.fail();
        }
    }

    @Override
    public void cancel(RequestContext context, AgentEmitter emitter) throws A2AError {
        emitter.cancel();
    }
}