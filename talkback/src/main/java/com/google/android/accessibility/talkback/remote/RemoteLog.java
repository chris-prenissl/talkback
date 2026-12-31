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
    emit("started", "name", command);
  }

  static void commandPerformed(String command) {
    emit("command", "name", command);
  }

  static void commandPerformed(String command, boolean performed) {
    try {
      log(event("command").put("name", command).put("performed", performed));
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event command", e);
    }
  }

  static void commandRejected(@Nullable String command) {
    emit("rejected", "name", String.valueOf(command));
  }

  static void speech(@Nullable CharSequence text, boolean isHint) {
    try {
      JSONObject json = event("speech").put("text", String.valueOf(text));
      if (isHint) {
        json.put("hint", true);
      }
      log(json);
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event speech", e);
    }
  }

  static void focus(AccessibilityNodeInfoCompat node) {
    try {
      JSONObject json = event("focus");
      FocusedNodeJson.putInto(json, node, FocusedNodeJson.DEFAULT_ANCESTOR_DEPTH);
      log(json);
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event focus", e);
    }
  }

  private static void emit(String event, String key, String value) {
    try {
      log(event(event).put(key, value));
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event " + event, e);
    }
  }

  private static JSONObject event(String name) throws JSONException {
    return new JSONObject().put("event", name);
  }

  private static void log(JSONObject json) {
    Log.i(TAG, json.toString());
  }
}
