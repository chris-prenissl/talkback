package com.google.android.accessibility.talkback.remote;

import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import org.json.JSONException;
import org.json.JSONObject;

final class RemoteLog {
  static final String TAG = "TalkbackRemote";

  private RemoteLog() {}

  static void commandPerformed(String command) {
    emit("command", "name", command);
  }

  static void commandRejected(@Nullable String command) {
    emit("rejected", "name", String.valueOf(command));
  }

  static void speech(@Nullable CharSequence text) {
    emit("speech", "text", String.valueOf(text));
  }

  static void focus(AccessibilityNodeInfoCompat node) {
    try {
      JSONObject json = new JSONObject().put("event", "focus");
      FocusedNodeJson.putInto(json, node, FocusedNodeJson.DEFAULT_ANCESTOR_DEPTH);
      Log.i(TAG, json.toString());
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event focus", e);
    }
  }

  private static void emit(String event, String key, String value) {
    try {
      Log.i(TAG, new JSONObject().put("event", event).put(key, value).toString());
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event " + event, e);
    }
  }
}
