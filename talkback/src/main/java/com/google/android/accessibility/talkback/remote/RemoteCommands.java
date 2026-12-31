package com.google.android.accessibility.talkback.remote;

import android.content.Context;
import androidx.annotation.Nullable;
import com.google.android.accessibility.talkback.R;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

final class RemoteCommands {
  private static final String READ_FROM_TOP = "read_from_top";
  private static final String READ_FROM_CURRENT = "read_from_current";
  private static final Map<String, Integer> SHORTCUT_RESOURCE_BY_COMMAND = new LinkedHashMap<>();

  static {
    SHORTCUT_RESOURCE_BY_COMMAND.put("next", R.string.shortcut_value_next);
    SHORTCUT_RESOURCE_BY_COMMAND.put("previous", R.string.shortcut_value_previous);
    SHORTCUT_RESOURCE_BY_COMMAND.put("activate", R.string.shortcut_value_perform_click_action);
    SHORTCUT_RESOURCE_BY_COMMAND.put(
        "long_activate", R.string.shortcut_value_perform_long_click_action);
    SHORTCUT_RESOURCE_BY_COMMAND.put("back", R.string.shortcut_value_back);
    SHORTCUT_RESOURCE_BY_COMMAND.put("home", R.string.shortcut_value_home);
    SHORTCUT_RESOURCE_BY_COMMAND.put("overview", R.string.shortcut_value_overview);
    SHORTCUT_RESOURCE_BY_COMMAND.put("notifications", R.string.shortcut_value_notifications);
    SHORTCUT_RESOURCE_BY_COMMAND.put("quick_settings", R.string.shortcut_value_quick_settings);
    SHORTCUT_RESOURCE_BY_COMMAND.put("scroll_up", R.string.shortcut_value_scroll_up);
    SHORTCUT_RESOURCE_BY_COMMAND.put("scroll_down", R.string.shortcut_value_scroll_down);
    SHORTCUT_RESOURCE_BY_COMMAND.put("scroll_left", R.string.shortcut_value_scroll_left);
    SHORTCUT_RESOURCE_BY_COMMAND.put("scroll_right", R.string.shortcut_value_scroll_right);
    SHORTCUT_RESOURCE_BY_COMMAND.put("page_forward", R.string.shortcut_value_scroll_forward);
    SHORTCUT_RESOURCE_BY_COMMAND.put("page_back", R.string.shortcut_value_scroll_back);
    SHORTCUT_RESOURCE_BY_COMMAND.put("first_in_screen", R.string.shortcut_value_first_in_screen);
    SHORTCUT_RESOURCE_BY_COMMAND.put("last_in_screen", R.string.shortcut_value_last_in_screen);
    SHORTCUT_RESOURCE_BY_COMMAND.put("next_container", R.string.shortcut_value_next_container);
    SHORTCUT_RESOURCE_BY_COMMAND.put("previous_container", R.string.shortcut_value_prev_container);
    SHORTCUT_RESOURCE_BY_COMMAND.put("next_window", R.string.shortcut_value_next_window);
    SHORTCUT_RESOURCE_BY_COMMAND.put("previous_window", R.string.shortcut_value_previous_window);
    SHORTCUT_RESOURCE_BY_COMMAND.put("next_granularity", R.string.shortcut_value_next_granularity);
    SHORTCUT_RESOURCE_BY_COMMAND.put(
        "previous_granularity", R.string.shortcut_value_previous_granularity);
    SHORTCUT_RESOURCE_BY_COMMAND.put(READ_FROM_TOP, R.string.shortcut_value_read_from_top);
    SHORTCUT_RESOURCE_BY_COMMAND.put(
        READ_FROM_CURRENT, R.string.shortcut_value_read_from_current);
  }

  private RemoteCommands() {}

  static @Nullable String shortcutFor(Context context, @Nullable String command) {
    Integer resource = command == null ? null : SHORTCUT_RESOURCE_BY_COMMAND.get(command);
    return resource == null ? null : context.getString(resource);
  }

  static boolean startsContinuousReading(String command) {
    return READ_FROM_TOP.equals(command) || READ_FROM_CURRENT.equals(command);
  }

  static Set<String> names() {
    return Collections.unmodifiableSet(SHORTCUT_RESOURCE_BY_COMMAND.keySet());
  }
}
