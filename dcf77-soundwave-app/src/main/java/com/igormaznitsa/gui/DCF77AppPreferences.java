package com.igormaznitsa.gui;

import java.util.prefs.Preferences;

public final class DCF77AppPreferences {
  public static final DCF77AppPreferences INSTANCE = new DCF77AppPreferences();

  private final Preferences preferences;

  public enum Property {
    SHOW_SECONDS_VALUE,
    DELTA_MS;
  }

  private DCF77AppPreferences() {
    this.preferences = Preferences.userNodeForPackage(DCF77AppPreferences.class);
  }

  public long getLong(final Property property, final long defaultValue) {
    synchronized (this.preferences) {
      return this.preferences.getLong(property.name(), defaultValue);
    }
  }

  public boolean getBoolean(final Property property, final boolean defaultValue) {
    synchronized (this.preferences) {
      return this.preferences.getBoolean(property.name(), defaultValue);
    }
  }

  public void setBoolean(final Property property, final boolean value) {
    synchronized (this.preferences) {
      this.preferences.putBoolean(property.name(), value);
      this.flush();
    }
  }

  public void setLong(final Property property, final long value) {
    synchronized (this.preferences) {
      this.preferences.putLong(property.name(), value);
      this.flush();
    }
  }

  private void flush() {
    try {
      this.preferences.flush();
    } catch (Exception ex) {
      ex.printStackTrace();
    }
  }
}
