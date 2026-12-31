package com.google.android.accessibility.talkback.remote;

import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import com.google.android.accessibility.utils.AccessibilityEventListener;
import com.google.android.accessibility.utils.Performance.EventId;

final class CommandEffectReporter implements AccessibilityEventListener {
  @Override
  public int getEventTypes() {
    return AccessibilityEvent.TYPE_VIEW_CLICKED
        | AccessibilityEvent.TYPE_VIEW_SCROLLED
        | AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    switch (event.getEventType()) {
      case AccessibilityEvent.TYPE_VIEW_CLICKED -> RemoteLog.clicked();
      case AccessibilityEvent.TYPE_VIEW_SCROLLED ->
          RemoteLog.scrolled(event.getFromIndex(), event.getToIndex(), event.getItemCount());
      default ->
          RemoteLog.windowChanged(event.getPackageName(), TextUtils.join(", ", event.getText()));
    }
  }
}
