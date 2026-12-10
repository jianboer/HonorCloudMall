package com.honorcloudmall.search.dto;

import java.util.List;
import java.util.Map;

public record AgentRunResponse(
    String agentName,
    String reply,
    List<AgentToolStepDto> steps,
    List<Map<String, Object>> availableTools) {}