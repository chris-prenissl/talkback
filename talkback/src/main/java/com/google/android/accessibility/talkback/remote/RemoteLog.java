package com.google.android.accessibility.talkback.remote;

import android.util.Log;
import androidx.annotation.Nullable;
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

  private static void emit(String event, String key, String value) {
    try {
      Log.i(TAG, new JSONObject().put("event", event).put(key, value).toString());
    } catch (JSONException e) {
      Log.e(TAG, "Could not encode event " + event, e);
    }
  }
}
