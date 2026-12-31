package com.google.android.accessibility.talkback.remote;

import android.graphics.Rect;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import java.util.Collections;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class FocusedNodeJson {
  static final int DEFAULT_ANCESTOR_DEPTH = 1;
  private static final int MAX_TEXT_LENGTH = 300;
  private static final String PASSWORD_MASK = "*";
  private static final String FRAMEWORK_ID_PREFIX = "android:id/";

  private FocusedNodeJson() {}

  static void putInto(JSONObject json, AccessibilityNodeInfoCompat node, int ancestorDepth)
      throws JSONException {
    putText(json, "package", node.getPackageName());
    putText(json, "class", node.getClassName());
    putText(json, "resourceId", node.getViewIdResourceName());
    JSONArray ancestorIds = ancestorIdsOf(node, ancestorDepth);
    if (ancestorIds.length() > 0) {
      json.put("ancestorIds", ancestorIds);
    }
    putText(json, "text", visibleTextOf(node));
    putText(json, "contentDescription", node.getContentDescription());
    putText(json, "stateDescription", node.getStateDescription());
    putText(json, "roleDescription", node.getRoleDescription());
    putText(json, "hint", node.getHintText());
    json.put("bounds", boundsOf(node));
    json.put("clickable", node.isClickable());
    json.put("heading", node.isHeading());
    json.put("enabled", node.isEnabled());
    json.put("isPassword", node.isPassword());
    if (node.isCheckable()) {
      json.put("checked", node.getChecked());
    }
  }

  @Nullable
  private static CharSequence visibleTextOf(AccessibilityNodeInfoCompat node) {
    CharSequence text = node.getText();
    if (text != null && node.isPassword()) {
      return TextUtils.join("", Collections.nCopies(text.length(), PASSWORD_MASK));
    } else {
      return text;
    }
  }

  private static void putText(JSONObject json, String key, @Nullable CharSequence value)
      throws JSONException {
    if (!TextUtils.isEmpty(value)) {
      json.put(key, TextUtils.substring(value, 0, Math.min(value.length(), MAX_TEXT_LENGTH)));
    }
  }

  private static JSONArray ancestorIdsOf(AccessibilityNodeInfoCompat node, int depth) {
    JSONArray ids = new JSONArray();
    AccessibilityNodeInfoCompat ancestor = node.getParent();
    for (int searched = 0; ancestor != null && searched < depth; searched++) {
      String id = ancestor.getViewIdResourceName();
      if (!TextUtils.isEmpty(id) && !id.startsWith(FRAMEWORK_ID_PREFIX)) {
        ids.put(id);
      }
      ancestor = ancestor.getParent();
    }
    return ids;
  }

  private static JSONArray boundsOf(AccessibilityNodeInfoCompat node) {
    Rect bounds = new Rect();
    node.getBoundsInScreen(bounds);
    return new JSONArray().put(bounds.left).put(bounds.top).put(bounds.right).put(bounds.bottom);
  }
}
