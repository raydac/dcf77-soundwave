package com.igormaznitsa.gui;

import static java.util.Objects.requireNonNull;
import static javax.swing.BorderFactory.createBevelBorder;
import static javax.swing.BorderFactory.createCompoundBorder;
import static javax.swing.BorderFactory.createEmptyBorder;

import com.igormaznitsa.soundtime.DstDetection;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.ZonedDateTime;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;

public class TimePanel extends JPanel {

  private final JLabel labelCest;
  private final JLabel labelTimeDate;
  private final Supplier<TimeDateIndicationProvider> timeSupplier;
  private final Supplier<TimeOffsetProvider> timeOffsetProviderSupplier;
  private final Supplier<DstDetection> dstDetectionSupplier;
  private final Supplier<LongSupplier> deltaSupplier;
  private boolean showSecondsChange = true;
  private boolean showSecondsValue = false;

  public TimePanel(final Supplier<TimeDateIndicationProvider> timeSupplier,
                   final Supplier<TimeOffsetProvider> timeOffsetSupplier,
                   final Supplier<DstDetection> dstDetectionSupplier,
                   final Supplier<LongSupplier> deltaSupplier,
                   final boolean showSecondsValue) {
    super(new GridBagLayout());

    this.showSecondsValue = showSecondsValue;

    this.setBorder(
        createCompoundBorder(
            createBevelBorder(BevelBorder.LOWERED),
            createEmptyBorder(8, 8, 8, 8)
        )
    );

    this.deltaSupplier = requireNonNull(deltaSupplier);
    this.dstDetectionSupplier = requireNonNull(dstDetectionSupplier);

    this.timeOffsetProviderSupplier =
        timeOffsetSupplier == null ? () -> time -> time : timeOffsetSupplier;
    this.timeSupplier = requireNonNull(timeSupplier);

    GridBagConstraints gbc;

    this.labelTimeDate = new JLabel();
    this.labelCest = new JLabel();

    this.setBackground(new Color(0, 0, 66));

    this.labelTimeDate.setFont(GuiUtils.FONT_DIGITAL.deriveFont(Font.PLAIN, 50));
    this.labelTimeDate.setForeground(new Color(255, 165, 0));
    gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.fill = GridBagConstraints.BOTH;
    gbc.ipady = 16;
    gbc.anchor = GridBagConstraints.NORTHWEST;
    add(labelTimeDate, gbc);

    this.labelCest.setFont(GuiUtils.FONT_DIGITAL.deriveFont(Font.PLAIN, 18));
    this.labelCest.setForeground(new Color(0, 255, 255));
    this.labelCest.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
    this.labelCest.setText("CEST");
    this.labelCest.setVerticalAlignment(javax.swing.SwingConstants.TOP);
    gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.fill = GridBagConstraints.BOTH;
    gbc.ipady = 16;
    gbc.anchor = GridBagConstraints.NORTHWEST;
    gbc.insets = new java.awt.Insets(16, 0, 0, 0);
    this.add(this.labelCest, gbc);

    this.refreshTime();
  }

  public boolean isSecondsShown() {
    return this.showSecondsValue;
  }

  public void setShowSeconds(final boolean value) {
    this.showSecondsValue = value;
    this.repaint();
  }

  public boolean isShowSecondsChange() {
    return this.showSecondsChange;
  }

  public void setShowSecondsChange(final boolean flag) {
    this.showSecondsChange = flag;
  }

  public void refreshTime() {
    final Runnable runnable = () -> {
      final TimeDateIndicationProvider provider = this.timeSupplier.get();
      if (provider == null) {
        this.labelTimeDate.setText("00:00:00 0000-AAA-00");
        this.labelCest.setText("....");
        return;
      }
      final ZonedDateTime time =
          provider.getZonedTimeDateNow(this.dstDetectionSupplier.get());

      final int hours = time.getHour();
      final int minute = time.getMinute();
      final int year = time.getYear();
      final String month = time.getMonth().getDisplayName(TextStyle.SHORT, Locale.ROOT);
      final int date = time.getDayOfMonth();
      final int seconds = time.getSecond();

      final long delta = this.deltaSupplier.get().getAsLong();

      final String secIndicator;
      if (this.showSecondsChange) {
        secIndicator = seconds % 2 == 0 ? ":" : " ";
      } else {
        secIndicator = ":";
      }
      final String timeText;

      if (this.showSecondsValue) {
        timeText =
            String.format("%02d:%02d:%02d %04d-%s-%02d", hours, minute, seconds, year, month, date);
      } else {
        timeText =
            String.format("%02d%s%02d %04d-%s-%02d", hours, secIndicator, minute, year, month,
                date);
      }

      this.labelTimeDate.setText(timeText);

      final String cestText;
      if (delta == 0L) {
        cestText = this.makeAdditionalInfoLabelText();
      } else {
        cestText = String.format("DELTA %dms %s", delta, this.makeAdditionalInfoLabelText());
      }

      this.labelCest.setText(cestText);

      this.labelTimeDate.repaint();
      this.labelCest.repaint();
    };
    if (SwingUtilities.isEventDispatchThread()) {
      runnable.run();
    } else {
      SwingUtilities.invokeLater(runnable);
    }
  }

  private String makeAdditionalInfoLabelText() {
    final String offsetTimeText = this.timeOffsetProviderSupplier.get().getOffsetTimeText();
    final String protocolName = this.timeSupplier.get().getProtocolId();

    String zoneId =
        this.timeSupplier.get().getStandardSignalZoneId().getId().trim().toUpperCase(Locale.ROOT);
    if ("z".equalsIgnoreCase(zoneId)) {
      zoneId = "UTC";
    }

    return offsetTimeText + " " + protocolName + " (" + zoneId + ")";
  }

}
