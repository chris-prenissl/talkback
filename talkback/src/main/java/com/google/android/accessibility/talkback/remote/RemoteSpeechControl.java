package com.google.android.accessibility.talkback.remote;

import androidx.annotation.Nullable;
import com.google.android.accessibility.utils.output.SpeechControllerImpl;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class RemoteSpeechControl {
  private static final String MUTE = "mute_speech";
  private static final String UNMUTE = "unmute_speech";
  private static final String STATE = "speech_state";
  private static final List<String> NAMES =
      Collections.unmodifiableList(Arrays.asList(MUTE, UNMUTE, STATE));

  private final SpeechControllerImpl speechController;
  private boolean overlayEnabledBeforeMute;

  RemoteSpeechControl(SpeechControllerImpl speechController) {
    this.speechController = speechController;
  }

  static List<String> names() {
    return NAMES;
  }

  static boolean handles(@Nullable String command) {
    return command != null && NAMES.contains(command);
  }

  static boolean isQuery(String command) {
    return STATE.equals(command);
  }

  String perform(String command) {
    switch (command) {
      case MUTE:
        mute();
        return "ok";
      case UNMUTE:
        unmute();
        return "ok";
      default:
        return state();
    }
  }

  private void mute() {
    if (speechController.isSpeechAudioMuted()) {
      return;
    }
    overlayEnabledBeforeMute = speechController.isOverlayEnabled();
    speechController.setSpeechAudioMuted(true);
    speechController.setOverlayEnabled(true);
  }

  private void unmute() {
    if (!speechController.isSpeechAudioMuted()) {
      return;
    }
    speechController.setSpeechAudioMuted(false);
    speechController.setOverlayEnabled(overlayEnabledBeforeMute);
  }

  private String state() {
    return "muted=" + speechController.isSpeechAudioMuted();
  }
}
