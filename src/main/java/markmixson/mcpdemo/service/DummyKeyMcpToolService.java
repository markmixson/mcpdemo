package markmixson.mcpdemo.service;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * A service that functions an external tool accessed via MCP configuration on
 * an LLM server.
 */
@Service
@Getter
@RequiredArgsConstructor
public class DummyKeyMcpToolService {

  private final DummyKeyService dummyKeyService;

  @McpTool(name = "dummyKeyMcpService", description = DummyKeyService.DESC)
  public String getKey(
      @McpToolParam(description = DummyKeyService.T_P_DESC, required = true) final String keyName) {
    return getDummyKeyService().getKey(keyName);
  }
}
