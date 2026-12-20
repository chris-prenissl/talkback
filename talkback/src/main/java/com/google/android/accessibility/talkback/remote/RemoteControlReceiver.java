package com.google.android.accessibility.talkback.remote;

import static com.google.android.accessibility.utils.Performance.EVENT_ID_UNTRACKED;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.google.android.accessibility.talkback.gesture.GestureController;
import java.util.ArrayList;
import java.util.List;

final class RemoteControlReceiver extends BroadcastReceiver {
  static final String ACTION_COMMAND = "com.android.talkback.remote.COMMAND";
  static final String EXTRA_COMMAND = "command";
  private static final int RESULT_UNKNOWN_COMMAND = Activity.RESULT_FIRST_USER;

  private final Context serviceContext;
  private final GestureController gestureController;
  private final RemoteSpeechControl speechControl;

  RemoteControlReceiver(
      Context serviceContext,
      GestureController gestureController,
      RemoteSpeechControl speechControl) {
    this.serviceContext = serviceContext;
    this.gestureController = gestureController;
    this.speechControl = speechControl;
  }

  @Override
  public void onReceive(Context context, Intent intent) {
    String command = intent.getStringExtra(EXTRA_COMMAND);
    if (RemoteSpeechControl.handles(command)) {
      String data = speechControl.perform(command);
      RemoteLog.commandPerformed(command);
      reply(Activity.RESULT_OK, data);
      return;
    }
    String shortcut = RemoteCommands.shortcutFor(serviceContext, command);
    if (shortcut == null) {
      RemoteLog.commandRejected(command);
      reply(RESULT_UNKNOWN_COMMAND, "unknown command, available: " + availableCommands());
      return;
    }
    gestureController.performAction(shortcut, EVENT_ID_UNTRACKED);
    RemoteLog.commandPerformed(command);
    reply(Activity.RESULT_OK, "ok");
  }

  private static List<String> availableCommands() {
    List<String> names = new ArrayList<>(RemoteCommands.names());
    names.addAll(RemoteSpeechControl.names());
    return names;
  }

  private void reply(int code, String data) {
    if (isOrderedBroadcast()) {
      setResult(code, data, null);
    }
  }
}
