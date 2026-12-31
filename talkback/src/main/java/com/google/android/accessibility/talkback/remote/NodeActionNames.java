package com.google.android.accessibility.talkback.remote;

import android.text.TextUtils;
import android.util.SparseArray;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import org.json.JSONArray;

final class NodeActionNames {
  private static final SparseArray<String> NAMES = new SparseArray<>();

  static {
    NAMES.put(AccessibilityActionCompat.ACTION_CLICK.getId(), "click");
    NAMES.put(AccessibilityActionCompat.ACTION_LONG_CLICK.getId(), "long_click");
    NAMES.put(AccessibilityActionCompat.ACTION_SCROLL_FORWARD.getId(), "scroll_forward");
    NAMES.put(AccessibilityActionCompat.ACTION_SCROLL_BACKWARD.getId(), "scroll_backward");
    NAMES.put(AccessibilityActionCompat.ACTION_EXPAND.getId(), "expand");
    NAMES.put(AccessibilityActionCompat.ACTION_COLLAPSE.getId(), "collapse");
    NAMES.put(AccessibilityActionCompat.ACTION_DISMISS.getId(), "dismiss");
    NAMES.put(AccessibilityActionCompat.ACTION_SET_TEXT.getId(), "set_text");
    NAMES.put(AccessibilityActionCompat.ACTION_SET_PROGRESS.getId(), "set_progress");
  }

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
