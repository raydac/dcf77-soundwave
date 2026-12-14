package com.igormaznitsa.soundtime;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class TimeUtils {
  /**
   * Correction to add to the system clock, in nanoseconds (from NTP, 0 for localhost).
   */
  private static volatile long clockOffsetNanos = 0L;

  private TimeUtils() {

  }

  public static void setClockOffsetNanos(final long offsetNanos) {
    clockOffsetNanos = offsetNanos;
  }

  public static long getClockOffsetNanos() {
    return clockOffsetNanos;
  }

  /**
   * Current time in the zone, corrected with the NTP offset.
   *
   * @param zoneId zone of the result
   * @return corrected current time
   */
  public static ZonedDateTime now(final ZoneId zoneId) {
    final long offset = clockOffsetNanos;
    final Clock clock = Clock.system(zoneId);
    return ZonedDateTime.now(offset == 0L ? clock : Clock.offset(clock, Duration.ofNanos(offset)));
  }

  public static ZonedDateTime ensureTimezone(final ZonedDateTime time, final ZoneId zoneId) {
    if (time.getZone().equals(zoneId)) {
      return time;
    }
    return time.withZoneSameInstant(zoneId);
  }

}
