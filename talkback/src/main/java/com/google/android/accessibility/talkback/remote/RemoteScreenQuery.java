package com.google.android.accessibility.talkback.remote;

import android.accessibilityservice.AccessibilityService;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils;
import com.google.android.accessibility.utils.AccessibilityServiceCompatUtils;
import com.google.android.accessibility.utils.Filter;
import com.google.android.accessibility.utils.traversal.OrderedTraversalStrategy;
import com.google.android.accessibility.utils.traversal.TraversalStrategy;
import com.google.android.accessibility.utils.traversal.TraversalStrategyUtils;
import java.util.LinkedHashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class RemoteScreenQuery {
  static final String NAME = "screen_nodes";
  private static final int MAX_NODES = 300;

  private final AccessibilityService service;

  RemoteScreenQuery(AccessibilityService service) {
    this.service = service;
  }

  static boolean handles(@Nullable String command) {
    return NAME.equals(command);
  }

  String describeScreen() {
    AccessibilityNodeInfoCompat root =
        AccessibilityServiceCompatUtils.getRootInActiveWindow(service);
    if (root == null) {
      return "";
    }
    try {
      return new JSONObject()
          .put("density", service.getResources().getDisplayMetrics().density)
          .put("bounds", FocusedNodeJson.boundsOf(root))
          .put("canScrollForward", canScrollForward(root))
          .put("nodes", nodesOf(root))
          .toString();
    } catch (JSONException e) {
      Log.e(RemoteLog.TAG, "Could not encode the screen", e);
      return "";
    }
  }

  private static boolean canScrollForward(AccessibilityNodeInfoCompat root) {
    Filter<AccessibilityNodeInfoCompat> scrollsForward =
        Filter.node(
            node ->
                AccessibilityNodeInfoUtils.isVisible(node)
                    && AccessibilityNodeInfoUtils.supportsAction(
                        node, AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD));
    return AccessibilityNodeInfoUtils.searchFromBfs(root, scrollsForward) != null;
  }

  private static JSONArray nodesOf(AccessibilityNodeInfoCompat root) throws JSONException {
    JSONArray nodes = new JSONArray();
    for (AccessibilityNodeInfoCompat node : nodesInTraversalOrder(root)) {
      JSONObject json = new JSONObject();
      FocusedNodeJson.putInto(json, node, FocusedNodeJson.DEFAULT_ANCESTOR_DEPTH);
      nodes.put(json);
    }
    return nodes;
  }

  private static Set<AccessibilityNodeInfoCompat> nodesInTraversalOrder(
      AccessibilityNodeInfoCompat root) {
    TraversalStrategy traversal = new OrderedTraversalStrategy(root);
    Filter<AccessibilityNodeInfoCompat> focusable =
        Filter.node(
            node ->
                AccessibilityNodeInfoUtils.shouldFocusNode(
                    node, traversal.getSpeakingNodesCache()));
    Set<AccessibilityNodeInfoCompat> nodes = new LinkedHashSet<>();
    AccessibilityNodeInfoCompat node =
        TraversalStrategyUtils.findFirstFocusInNodeTree(
            traversal, root, TraversalStrategy.SEARCH_FOCUS_FORWARD, focusable);
    while (node != null && nodes.size() < MAX_NODES && nodes.add(node)) {
      node =
          TraversalStrategyUtils.searchFocus(
              traversal, node, TraversalStrategy.SEARCH_FOCUS_FORWARD, focusable);
    }
    return nodes;
  }
}
