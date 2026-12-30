package com.google.android.accessibility.talkback.remote;

import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.utils.AccessibilityEventListener;
import com.google.android.accessibility.utils.Performance.EventId;

final class FocusedNodeReporter implements AccessibilityEventListener {
  @Override
  public int getEventTypes() {
    return AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    AccessibilityNodeInfo source = event.getSource();
    if (source != null) {
      RemoteLog.focus(AccessibilityNodeInfoCompat.wrap(source));
    }
  }
}
