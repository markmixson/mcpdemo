package markmixson.mcpdemo.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DummyKeyToolServiceTest {

  private DummyKeyToolService dummyKeyToolService;

  @BeforeEach
  void setup() {
    final var dummyKeyService = new DummyKeyService();
    this.dummyKeyToolService = new DummyKeyToolService(dummyKeyService);
  }

  @ParameterizedTest
  @ValueSource(strings = { "meh", "", "918374918374" })
  void testDummyKeyToolService(final String keyName) {
    assertThat(dummyKeyToolService.getKey(keyName))
        .contains("%s-%s".formatted(DummyKeyService.PREFIX, keyName));
  }

  @Test
  void testDummyKeyToolService_null() {
    assertThat(dummyKeyToolService.getKey(null))
        .contains("%s-".formatted(DummyKeyService.PREFIX));
  }
}
