package uz.classlock.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class FocusService extends AccessibilityService {

    private static final Set<String> BLOCKED_APPS =
            new HashSet<>(Arrays.asList(
                    "org.telegram.messenger",
                    "com.google.android.youtube",
                    "com.instagram.android",
                    "com.zhiliaoapp.musically"
            ));

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null || event.getPackageName() == null) {
            return;
        }

        if (event.getEventType() !=
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        if (!Session.running(this)) {
            return;
        }

        if (!Session.p(this).getBoolean("focus_test", false)) {
            return;
        }

        String packageName = event.getPackageName().toString();

        if (BLOCKED_APPS.contains(packageName)) {

            if (performGlobalAction(GLOBAL_ACTION_HOME)) {
                Toast.makeText(
                        this,
                        "Приложение недоступно во время теста",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    @Override
    public void onInterrupt() {
    }
}
