package com.marketstream.model;

import com.marketstream.util.UIConstants;
import java.awt.Color;

/**
 * High-level application status values for dashboard display.
 */
public enum AppStatus {
  IDLE("Idle", UIConstants.DARK_GREY, UIConstants.WHITE),
  FEED_ACTIVE("Feed Active", UIConstants.STATUS_GREEN, UIConstants.BLACK),
  CALCULATING("Calculating", UIConstants.MEDIUM_GREY, UIConstants.WHITE),
  WARNING("Warning", UIConstants.LIGHT_GREY, UIConstants.BLACK),
  ERROR("Error", UIConstants.BLACK, UIConstants.WHITE),
  STOPPED("Stopped", UIConstants.CHARCOAL, UIConstants.WHITE),
  SHUTTING_DOWN("Shutting Down", UIConstants.DARK_GREY, UIConstants.WHITE);

  private final String displayText;
  private final Color backgroundColor;
  private final Color foregroundColor;

  AppStatus(
    final String displayText,
    final Color backgroundColor,
    final Color foregroundColor
  ) {
    this.displayText = displayText;
    this.backgroundColor = backgroundColor;
    this.foregroundColor = foregroundColor;
  }

  public String getDisplayText() {
    return displayText;
  }

  public Color getBackgroundColor() {
    return backgroundColor;
  }

  public Color getForegroundColor() {
    return foregroundColor;
  }
}
