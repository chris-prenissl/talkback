package com.google.android.accessibility.talkback.remote;

import android.text.TextUtils;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import com.google.common.collect.ImmutableMap;
import org.json.JSONArray;

final class NodeActionNames {
  private static final ImmutableMap<Integer, String> NAMES =
      ImmutableMap.of(
          AccessibilityActionCompat.ACTION_CLICK.getId(), "click",
          AccessibilityActionCompat.ACTION_LONG_CLICK.getId(), "long_click",
          AccessibilityActionCompat.ACTION_SCROLL_FORWARD.getId(), "scroll_forward",
          AccessibilityActionCompat.ACTION_SCROLL_BACKWARD.getId(), "scroll_backward",
          AccessibilityActionCompat.ACTION_EXPAND.getId(), "expand",
          AccessibilityActionCompat.ACTION_COLLAPSE.getId(), "collapse",
          AccessibilityActionCompat.ACTION_DISMISS.getId(), "dismiss",
          AccessibilityActionCompat.ACTION_SET_TEXT.getId(), "set_text",
          AccessibilityActionCompat.ACTION_SET_PROGRESS.getId(), "set_progress");

  private NodeActionNames() {}

  static JSONArray of(AccessibilityNodeInfoCompat node) {
    JSONArray names = new JSONArray();
    for (AccessibilityActionCompat action : node.getActionList()) {
      String name = NAMES.get(action.getId());
      CharSequence label = action.getLabel();
      if (name != null && !TextUtils.isEmpty(label)) {
        names.put(name + ": " + label);
      } else if (name != null) {
        names.put(name);
      } else if (!TextUtils.isEmpty(label)) {
        names.put(label.toString());
      }
    }
    return names;
  }
}
