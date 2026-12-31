package com.google.android.accessibility.talkback.remote;

import com.google.android.accessibility.utils.output.FeedbackItem;
import com.google.android.accessibility.utils.output.SpeechController;

final class SpokenTextReporter implements SpeechController.SpeechControllerListener {
  @Override
  public void onUtteranceQueued(FeedbackItem utterance) {}

  @Override
  public void onUtteranceStarted(FeedbackItem utterance) {
    RemoteLog.speech(
        utterance.getAggregateText(), utterance.hasFlag(FeedbackItem.FLAG_USAGE_HINT));
  }

  @Override
  public void onUtteranceCompleted(int utteranceIndex, int status) {}
}
