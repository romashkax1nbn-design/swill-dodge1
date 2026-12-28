package way.swill.dodge;

import android.accessibilityservice.*; import android.graphics.*;
import android.os.*; import android.view.accessibility.AccessibilityEvent;

public class DodgeService extends AccessibilityService {
    static final int STICK_CX = 220, STICK_CY = 1750, DODGE_DIST = 130;
    static final long LOOP_MS = 80;

    private Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;

    private final Runnable loop = new Runnable() {
        @Override public void run() {
            if (!running) return;
            Bitmap img = ScreenCaptureService.LAST_FRAME.get();
            if (img != null) process(img);
            handler.postDelayed(this, LOOP_MS);
        }
    };

    void process(Bitmap img) {
        int w = img.getWidth(), h = img.getHeight();
        int px = w / 2, py = (int)(h * 0.65);

        int bestX = -1, bestY = -1, bestD = Integer.MAX_VALUE;
        for (int y = 0; y < h; y += 2) {
            for (int x = 0; x < w; x += 2) {
                int c = img.getPixel(x, y);
                int r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, b = c & 0xFF;
                if (r > 170 && g < 90 && b < 90) {
                    int d = (x - px) * (x - px) + (y - py) * (y - py);
                    if (d < bestD) { bestD = d; bestX = x; bestY = y; }
                }
            }
        }
        if (bestX < 0) return;

        double dx = px - bestX, dy = py - bestY;
        double len = Math.hypot(dx, dy); if (len < 1) len = 1;
        float ex = (float)(STICK_CX + (dx / len) * DODGE_DIST);
        float ey = (float)(STICK_CY + (dy / len) * DODGE_DIST);

        Path p = new Path();
        p.moveTo(STICK_CX, STICK_CY);
        p.lineTo(ex, ey);
        GestureDescription.StrokeDescription stroke =
            new GestureDescription.StrokeDescription(p, 0, 60);
        GestureDescription gd = new GestureDescription.Builder().addStroke(stroke).build();
        dispatchGesture(gd, null, null);
    }

    @Override public void onServiceConnected() { running = true; handler.post(loop); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { running = false; super.onDestroy(); }
}
