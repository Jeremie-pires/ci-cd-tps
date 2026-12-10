package org.sebsy.cicd;

import java.util.Objects;

/**
 * A semantic version, as the course defines it: MAJOR.MINOR.PATCH.
 *
 * <p>This is the class the labs grow. It has no dependency and no I/O, so a unit test runs in
 * milliseconds and a coverage threshold means something.
 */
public record Version(int major, int minor, int patch) implements Comparable<Version> {

  public Version {
    if (major < 0 || minor < 0 || patch < 0) {
      throw new IllegalArgumentException("a version number is never negative: " + major + "." + minor + "." + patch);
    }
  }

  /**
   * Parses {@code 1.4.2}, or a git tag such as {@code v1.4.2}. Anything else is rejected rather than
   * guessed.
   */
  public static Version parse(String raw) {
    Objects.requireNonNull(raw, "raw");
    String stripped = raw.strip();
    String numbers = stripped.startsWith("v") ? stripped.substring(1) : stripped;
    String[] parts = numbers.split("\\.", -1);
    if (parts.length != 3) {
      throw new IllegalArgumentException("expected MAJOR.MINOR.PATCH, got: " + raw);
    }
    try {
      return new Version(
          Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("expected MAJOR.MINOR.PATCH, got: " + raw, e);
    }
  }

  /** The kind of change a release carries, as Conventional Commits name it. */
  public enum Change {
    /** A fix: only the patch moves. */
    PATCH,
    /** A feature: the minor moves and the patch goes back to zero. */
    MINOR,
    /** A breaking change: the major moves, minor and patch go back to zero. */
    MAJOR
  }

  /** The version that follows this one for the given kind of change. */
  public Version bump(Change change) {
    Objects.requireNonNull(change, "change");
    return switch (change) {
      case PATCH -> new Version(major, minor, patch + 1);
      case MINOR -> new Version(major, minor + 1, 0);
      case MAJOR -> new Version(major + 1, 0, 0);
    };
  }

  @Override
  public int compareTo(Version other) {
    int m = Integer.compare(major, other.major);
    if (m != 0) {
      return m;
    }
    int n = Integer.compare(minor, other.minor);
    return n != 0 ? n : Integer.compare(patch, other.patch);
  }

  @Override
  public String toString() {
    return major + "." + minor + "." + patch;
  }
}
