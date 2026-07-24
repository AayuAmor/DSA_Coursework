package com.marketstream.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

/**
 * Centralized visual constants for the MarketStream Swing interface.
 */
public final class UIConstants {

  public static final String APPLICATION_TITLE =
    "MarketStream - Real-Time Financial Market Dashboard";
  public static final int QUEUE_CAPACITY = 100;
  public static final int MAX_QUOTE_TABLE_ROWS = 500;
  public static final int MIN_FEED_DELAY_MS = 100;
  public static final int MAX_FEED_DELAY_MS = 3000;
  public static final int DEFAULT_FEED_DELAY_MS = 800;
  public static final int MAX_HISTORICAL_QUOTES_PER_SYMBOL = 5_000;
  public static final int MIN_INDICATOR_PERIOD = 2;
  public static final int MAX_INDICATOR_PERIOD = 200;
  public static final int MIN_INDICATOR_WORKERS = 1;
  public static final int MAX_INDICATOR_WORKERS = 8;
  public static final int DEFAULT_INDICATOR_WORKERS = 4;
  public static final int MAX_CHART_POINTS = 60;
  public static final int CHART_HORIZONTAL_GRID_LINES = 5;

  public static final Color BLACK = Color.decode("#111111");
  public static final Color CHARCOAL = Color.decode("#1C1C1C");
  public static final Color DARK_GREY = Color.decode("#303030");
  public static final Color MEDIUM_GREY = Color.decode("#6F6F6F");
  public static final Color LIGHT_GREY = Color.decode("#D8D8D8");
  public static final Color PALE_GREY = Color.decode("#EEEEEE");
  public static final Color OFF_WHITE = Color.decode("#FAFAFA");
  public static final Color WHITE = Color.decode("#FFFFFF");

  public static final Color PRICE_BLUE = Color.decode("#2F6BFF");
  public static final Color SMA_ORANGE = Color.decode("#FF9F1C");
  public static final Color EMA_GREEN = Color.decode("#32B768");
  public static final Color LATEST_RED = Color.decode("#E5484D");
  public static final Color STATUS_GREEN = Color.decode("#32B768");

  public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 26);
  public static final Font SUBTITLE_FONT = new Font(
    "SansSerif",
    Font.PLAIN,
    13
  );
  public static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 13);
  public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
  public static final Font BODY_BOLD_FONT = new Font(
    "SansSerif",
    Font.BOLD,
    13
  );
  public static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);
  public static final Font METRIC_FONT = new Font("SansSerif", Font.BOLD, 18);

  public static final Dimension INITIAL_WINDOW_SIZE = new Dimension(1500, 900);
  public static final Dimension MINIMUM_WINDOW_SIZE = new Dimension(1150, 720);
  public static final Dimension CONTROL_FIELD_SIZE = new Dimension(90, 32);

  public static final int HEADER_HEIGHT = 80;
  public static final int STATUS_BAR_HEIGHT = 36;
  public static final int GAP_SMALL = 8;
  public static final int GAP_MEDIUM = 12;
  public static final int GAP_LARGE = 18;
  public static final int CARD_PADDING = 16;

  public static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(LIGHT_GREY),
    BorderFactory.createEmptyBorder(
      CARD_PADDING,
      CARD_PADDING,
      CARD_PADDING,
      CARD_PADDING
    )
  );

  private UIConstants() {}
}
