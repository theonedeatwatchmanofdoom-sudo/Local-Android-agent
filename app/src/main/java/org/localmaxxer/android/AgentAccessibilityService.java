package org.localmaxxer.android;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

/** Opt-in bridge placeholder: observes foreground app changes only.
 * No taps, purchases, messages or game inputs are sent automatically. */
public class AgentAccessibilityService extends AccessibilityService {
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event != null && event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            CharSequence pkg = event.getPackageName();
            if (pkg != null) android.util.Log.d("LocalMaxxer", "Foreground app: " + pkg);
        }
    }
    @Override public void onInterrupt() { }
}
