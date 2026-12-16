package com.igormaznitsa.gui;

import java.util.prefs.Preferences;

public final class DCF77AppPreferences {
  public static final DCF77AppPreferences INSTANCE = new DCF77AppPreferences();

  private final Preferences preferences;

  public enum Property {
    SHOW_SECONDS_VALUE("dcf77.showSecondsValue"),
    DELTA_MS("dcf77.deltaMs");

    private final String systemPropertyName;

    Property(final String name) {
      this.systemPropertyName = name;
    }

    public String getSystemPropertyName() {
      return this.systemPropertyName;
    }
  }

  private DCF77AppPreferences() {
    this.preferences = Preferences.userNodeForPackage(DCF77AppPreferences.class);
  }

  public long getLong(final Property property, final long defaultValue, final boolean allowSystemProperty) {
    if (allowSystemProperty) {
      final String systemValue = System.getProperty(property.getSystemPropertyName());
      if (systemValue != null) {
        try {
          return Long.parseLong(systemValue.trim());
        } catch (Exception ex) {
          ex.printStackTrace();
        }
      }
    }

    synchronized (this.preferences) {
      return this.preferences.getLong(property.name(), defaultValue);
    }
  }

  public boolean getBoolean(final Property property, final boolean defaultValue, final boolean allowSystemProperty) {
    if (allowSystemProperty) {
      final String systemValue = System.getProperty(property.getSystemPropertyName());
      if (systemValue != null) {
        try {
          return Boolean.parseBoolean(systemValue.trim());
        } catch (Exception ex) {
          ex.printStackTrace();
        }
      }
    }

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
