package com.google.android.accessibility.talkback.remote;

import android.Manifest;
import android.content.Context;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import androidx.core.content.ContextCompat;
import com.google.android.accessibility.talkback.TalkBackService;
import com.google.android.accessibility.talkback.gesture.GestureController;
import com.google.android.accessibility.utils.output.SpeechControllerImpl;

public final class RemoteControl {
  private final TalkBackService service;
  private final SpeechControllerImpl speechController;
  private final RemoteControlReceiver receiver;
  private final FocusedNodeReporter focusedNodeReporter;
  private final CommandEffectReporter commandEffectReporter;

  public RemoteControl(
      TalkBackService service,
      GestureController gestureController,
      SpeechControllerImpl speechController) {
    this.service = service;
    this.speechController = speechController;
    this.focusedNodeReporter = new FocusedNodeReporter();
    this.commandEffectReporter = new CommandEffectReporter();
    this.receiver =
        new RemoteControlReceiver(
            service,
            gestureController,
            new RemoteSpeechControl(speechController),
            new RemoteFocusQuery(service),
            new RemoteScreenQuery(service));
  }

  public static boolean isAllowedIn(Context context) {
    return (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
  }

  public void start() {
    ContextCompat.registerReceiver(
        service,
        receiver,
        new IntentFilter(RemoteControlReceiver.ACTION_COMMAND),
        Manifest.permission.DUMP,
        null,
        ContextCompat.RECEIVER_EXPORTED);
    speechController.setSpeechListener(new SpokenTextReporter());
    service.addEventListener(focusedNodeReporter);
    service.addEventListener(commandEffectReporter);
  }

  public void stop() {
    service.unregisterReceiver(receiver);
    speechController.setSpeechListener(null);
    service.postRemoveEventListener(focusedNodeReporter);
    service.postRemoveEventListener(commandEffectReporter);
  }
}
