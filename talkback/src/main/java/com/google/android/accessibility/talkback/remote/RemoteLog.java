package com.google.android.accessibility.talkback.remote;

import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import org.json.JSONException;
import org.json.JSONObject;

final class RemoteLog {
  static final String TAG = "TalkbackRemote";

  private RemoteLog() {}

  static void commandStarted(String command) {
    emit("started", json -> json.put("name", command));
  }

  static void commandFinished(String command, boolean performed) {
    emit("command", json -> json.put("name", command).put("performed", performed));
  }

  static void commandRejected(@Nullable String command) {
    emit("rejected", json -> json.put("name", String.valueOf(command)));
  }

  static void speech(@Nullable CharSequence text, boolean isHint) {
    emit(
        "speech",
        json -> {
          json.put("text", String.valueOf(text));
          if (isHint) {
            json.put("hint", true);
          }
        });
  }

  static void clicked() {
    emit("clicked", json -> {});
  }

  static void scrolled(int fromIndex, int toIndex, int itemCount) {
    boolean hasValidRange = itemCount > 0 && fromIndex >= 0 && toIndex >= fromIndex;
    emit(
        "scrolled",
        json -> {
          if (hasValidRange) {
            json.put("from", fromIndex).put("to", toIndex).put("count", itemCount);
          }
        });
  }

  static void windowChanged(@Nullable CharSequence packageName, CharSequence title) {
    emit("window", json -> json.put("package", packageName).put("title", title.toString()));
  }

  static void focus(AccessibilityNodeInfoCompat node) {
    emit(
        "focus",
        json -> FocusedNodeJson.putInto(json, node, FocusedNodeJson.DEFAULT_ANCESTOR_DEPTH));
  }

  private static void emit(String event, EventFields fields) {
    try {
      JSONObject json = new JSONObject().put("event", event);
      fields.putInto(json);
      Log.i(TAG, json.toString());
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event " + event, e);
    }
  }

  @FunctionalInterface
  private interface EventFields {
    void putInto(JSONObject json) throws JSONException;
  }
}
