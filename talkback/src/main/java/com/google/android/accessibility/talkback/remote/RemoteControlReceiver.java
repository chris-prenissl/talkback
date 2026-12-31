package com.google.android.accessibility.talkback.remote;

import static com.google.android.accessibility.utils.Performance.EVENT_ID_UNTRACKED;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.google.android.accessibility.talkback.R;
import com.google.android.accessibility.talkback.gesture.GestureController;
import com.google.android.accessibility.utils.SharedPreferencesUtils;
import java.util.ArrayList;
import java.util.List;

final class RemoteControlReceiver extends BroadcastReceiver {
  static final String ACTION_COMMAND = "com.android.talkback.remote.COMMAND";
  static final String EXTRA_COMMAND = "command";
  private static final int RESULT_UNKNOWN_COMMAND = Activity.RESULT_FIRST_USER;

  private final Context serviceContext;
  private final GestureController gestureController;
  private final RemoteSpeechControl speechControl;
  private final RemoteFocusQuery focusQuery;
  private final RemoteScreenQuery screenQuery;

  RemoteControlReceiver(
      Context serviceContext,
      GestureController gestureController,
      RemoteSpeechControl speechControl,
      RemoteFocusQuery focusQuery,
      RemoteScreenQuery screenQuery) {
    this.serviceContext = serviceContext;
    this.gestureController = gestureController;
    this.speechControl = speechControl;
    this.focusQuery = focusQuery;
    this.screenQuery = screenQuery;
  }

  @Override
  public void onReceive(Context context, Intent intent) {
    String command = intent.getStringExtra(EXTRA_COMMAND);
    if (RemoteSpeechControl.handles(command)) {
      String data = speechControl.perform(command);
      if (!RemoteSpeechControl.isQuery(command)) {
        RemoteLog.commandFinished(command, true);
      }
      replyIfBroadcast(Activity.RESULT_OK, data);
      return;
    }
    if (RemoteFocusQuery.handles(command)) {
      int ancestorDepth =
          intent.getIntExtra(
              RemoteFocusQuery.EXTRA_ANCESTOR_DEPTH, FocusedNodeJson.DEFAULT_ANCESTOR_DEPTH);
      replyIfBroadcast(Activity.RESULT_OK, focusQuery.describeFocusedNode(ancestorDepth));
      return;
    }
    if (RemoteScreenQuery.handles(command)) {
      replyIfBroadcast(Activity.RESULT_OK, screenQuery.describeScreen());
      return;
    }
    String shortcut = RemoteCommands.shortcutFor(serviceContext, command);
    if (shortcut == null) {
      RemoteLog.commandRejected(command);
      replyIfBroadcast(RESULT_UNKNOWN_COMMAND, "unknown command, available: " + availableCommands());
      return;
    }
    if (RemoteCommands.startsContinuousReading(command)) {
      skipContinuousReadingDialog();
    }
    RemoteLog.commandStarted(command);
    boolean performed = gestureController.performAction(shortcut, EVENT_ID_UNTRACKED);
    RemoteLog.commandFinished(command, performed);
    replyIfBroadcast(Activity.RESULT_OK, "performed=" + performed);
  }

  private void skipContinuousReadingDialog() {
    SharedPreferencesUtils.putBooleanPref(
        SharedPreferencesUtils.getSharedPreferences(serviceContext),
        serviceContext.getResources(),
        R.string.pref_show_continuous_reading_mode_dialog,
        false);
  }

  private static List<String> availableCommands() {
    List<String> names = new ArrayList<>(RemoteCommands.names());
    names.addAll(RemoteSpeechControl.names());
    names.add(RemoteFocusQuery.NAME);
    names.add(RemoteScreenQuery.NAME);
    return names;
  }

  private void replyIfBroadcast(int code, String data) {
    if (isOrderedBroadcast()) {
      setResult(code, data, null);
    }
  }
}
