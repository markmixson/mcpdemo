package markmixson.mcpdemo.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import markmixson.mcpdemo.controller.LocalAiController;

/**
 * A service that functions as an internal tool (e.g. accessed through {@link LocalAiController})
 */
@Service
@RequiredArgsConstructor
@Getter
public class DummyKeyToolService {

  private final DummyKeyService dummyKeyService;

  @Tool(name = "dummyKeyToolService", description = DummyKeyService.DESC)
  public String getKey(
      @ToolParam(description = DummyKeyService.T_P_DESC, required = true) final String keyName) {
    return getDummyKeyService().getKey(keyName);
  }
}
