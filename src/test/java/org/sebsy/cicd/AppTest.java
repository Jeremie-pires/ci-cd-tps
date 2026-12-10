package org.sebsy.cicd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AppTest {

  @Test
  @DisplayName("no PORT means the default port")
  void port_defaults_to_8080() {
    assertEquals(8080, App.port(null));
  }

  @Test
  @DisplayName("PORT is read with surrounding spaces")
  void port_reads_stripped_value() {
    assertEquals(9090, App.port(" 9090 "));
  }

  @Test
  @DisplayName("a port above 65535 is rejected")
  void port_rejects_out_of_range() {
    assertThrows(IllegalArgumentException.class, () -> App.port("70000"));
  }

  @Test
  @DisplayName("port 0 is rejected")
  void port_rejects_zero() {
    assertThrows(IllegalArgumentException.class, () -> App.port("0"));
  }

  @Test
  @DisplayName("a non-numeric PORT is rejected with a clear message")
  void port_rejects_non_numeric() {
    IllegalArgumentException e =
        assertThrows(IllegalArgumentException.class, () -> App.port("http"));

    assertEquals("PORT must be a number, got: http", e.getMessage());
  }
}
