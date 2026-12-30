package com.google.android.accessibility.talkback.remote;

import android.accessibilityservice.AccessibilityService;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.utils.FocusFinder;
import org.json.JSONException;
import org.json.JSONObject;

final class RemoteFocusQuery {
  static final String NAME = "focused_node";
  static final String EXTRA_ANCESTOR_DEPTH = "ancestor_depth";

  private final AccessibilityService service;

  RemoteFocusQuery(AccessibilityService service) {
    this.service = service;
  }

  static boolean handles(@Nullable String command) {
    return NAME.equals(command);
  }

  String describeFocusedNode(int ancestorDepth) {
    AccessibilityNodeInfoCompat node = FocusFinder.getAccessibilityFocusNode(service, false);
    if (node == null) {
      return "";
    }
    try {
      JSONObject json = new JSONObject();
      FocusedNodeJson.putInto(json, node, ancestorDepth);
      return json.toString();
    } catch (JSONException e) {
      Log.e(RemoteLog.TAG, "Could not encode the focused node", e);
      return "";
    }
  }
}
