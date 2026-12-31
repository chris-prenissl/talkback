package com.google.android.accessibility.talkback.remote;

import android.graphics.Rect;
import android.text.TextUtils;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils;
import com.google.android.accessibility.utils.Filter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class FocusedNodeJson {
  static final int DEFAULT_ANCESTOR_DEPTH = 1;
  private static final int MAX_TEXT_LENGTH = 300;
  private static final int MAX_LABEL_DEPTH = 20;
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
    putText(json, "label", labelFromDescendants(node));
    putText(json, "liveRegion", liveRegionOf(node));
    putIfTrue(json, "selected", node.isSelected());
    putIfTrue(json, "accessibilityFocused", node.isAccessibilityFocused());
    putIfTrue(json, "clickableAncestor", hasClickableAncestor(node));
    JSONArray actions = NodeActionNames.of(node);
    if (actions.length() > 0) {
      json.put("actions", actions);
    }
  }

  private static void putIfTrue(JSONObject json, String key, boolean value) throws JSONException {
    if (value) {
      json.put(key, true);
    }
  }

  private static boolean hasClickableAncestor(AccessibilityNodeInfoCompat node) {
    return !AccessibilityNodeInfoUtils.isClickable(node)
        && AccessibilityNodeInfoUtils.getMatchingAncestor(
                node, Filter.node(AccessibilityNodeInfoUtils::isClickable))
            != null;
  }

  @Nullable
  private static String liveRegionOf(AccessibilityNodeInfoCompat node) {
    return switch (node.getLiveRegion()) {
      case View.ACCESSIBILITY_LIVE_REGION_POLITE -> "polite";
      case View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE -> "assertive";
      default -> null;
    };
  }

  @Nullable
  private static CharSequence labelFromDescendants(AccessibilityNodeInfoCompat node) {
    if (ownLabelOf(node) != null) {
      return null;
    }
    List<CharSequence> labels = new ArrayList<>();
    collectLabels(node, labels, 0);
    return TextUtils.join(", ", labels);
  }

  private static void collectLabels(
      AccessibilityNodeInfoCompat node, List<CharSequence> labels, int depth) {
    if (depth >= MAX_LABEL_DEPTH) {
      return;
    }
    for (int index = 0; index < node.getChildCount(); index++) {
      AccessibilityNodeInfoCompat child = node.getChild(index);
      if (child == null
          || !AccessibilityNodeInfoUtils.isVisible(child)
          || AccessibilityNodeInfoUtils.shouldFocusNode(child)) {
        continue;
      }
      CharSequence label = ownLabelOf(child);
      if (label == null) {
        collectLabels(child, labels, depth + 1);
      } else {
        labels.add(label);
      }
    }
  }

  @Nullable
  private static CharSequence ownLabelOf(AccessibilityNodeInfoCompat node) {
    CharSequence description = node.getContentDescription();
    CharSequence label = TextUtils.isEmpty(description) ? visibleTextOf(node) : description;
    return TextUtils.isEmpty(label) ? null : label;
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
