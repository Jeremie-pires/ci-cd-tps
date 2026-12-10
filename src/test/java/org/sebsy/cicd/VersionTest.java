package org.sebsy.cicd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Arrange / Act / Assert, one behaviour per test — the shape the labs extend. */
class VersionTest {

  @Test
  @DisplayName("parse reads MAJOR.MINOR.PATCH")
  void parse_reads_the_three_numbers() {
    Version version = Version.parse("1.4.2");

    assertEquals(1, version.major());
    assertEquals(4, version.minor());
    assertEquals(2, version.patch());
  }

  @Test
  @DisplayName("a feature resets the patch")
  void next_minor_resets_the_patch() {
    Version next = Version.parse("1.4.2").bump(Version.Change.MINOR);

    assertEquals("1.5.0", next.toString());
  }

  @Test
  @DisplayName("a breaking change resets the minor and the patch")
  void next_major_resets_minor_and_patch() {
    Version next = Version.parse("1.4.2").bump(Version.Change.MAJOR);

    assertEquals("2.0.0", next.toString());
  }

  @Test
  @DisplayName("versions compare number by number, not as text")
  void compare_is_numeric() {
    assertTrue(Version.parse("1.10.0").compareTo(Version.parse("1.9.0")) > 0);
  }

  @Test
  @DisplayName("0.0.0 is a valid version")
  void parse_accepts_all_zeros() {
    Version version = Version.parse("0.0.0");

    assertEquals("0.0.0", version.toString());
  }

  @Test
  @DisplayName("the major wins over larger minor and patch")
  void compare_major_first() {
    assertTrue(Version.parse("2.0.0").compareTo(Version.parse("1.99.99")) > 0);
  }

  @Test
  @DisplayName("a malformed version is rejected, never guessed")
  void parse_rejects_garbage() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("1.4"));
  }

  @Test
  @DisplayName("a fix moves only the patch")
  void next_patch_moves_only_the_patch() {
    Version next = Version.parse("1.4.2").bump(Version.Change.PATCH);

    assertEquals("1.4.3", next.toString());
  }

  @Test
  @DisplayName("a non-numeric part is rejected")
  void parse_rejects_non_numeric() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("1.x.2"));
  }

  @Test
  @DisplayName("a negative number is rejected")
  void constructor_rejects_negative() {
    assertThrows(IllegalArgumentException.class, () -> new Version(1, -1, 0));
  }

  @Test
  @DisplayName("a git tag with a leading v is parsed")
  void parse_accepts_a_tag() {
    Version version = Version.parse("v0.1.1");

    assertEquals("0.1.1", version.toString());
  }

  @Test
  @DisplayName("only a single leading v is accepted")
  void parse_rejects_double_prefix() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("vv0.1.1"));
  }

  @Test
  @DisplayName("a bump needs a kind of change")
  void bump_rejects_null() {
    assertThrows(NullPointerException.class, () -> Version.parse("1.4.2").bump(null));
  }

  @Test
  @DisplayName("a trailing dot is rejected")
  void parse_rejects_trailing_dot() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("1.2.3."));
  }
}
