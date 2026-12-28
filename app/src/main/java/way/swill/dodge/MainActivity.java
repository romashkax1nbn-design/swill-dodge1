package way.swill.dodge;

import android.app.Activity; import android.content.*; import android.media.projection.*;
import android.os.Bundle; import android.provider.Settings; import android.widget.*;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(40, 80, 40, 40);

        Button perm = new Button(this);
        perm.setText("1. Включить Accessibility (DodgeService)");
        perm.setOnClickListener(v -> startActivity(
            new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button cap = new Button(this);
        cap.setText("2. Разрешить захват экрана");
        cap.setOnClickListener(v -> {
            MediaProjectionManager mgr =
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
            startActivityForResult(mgr.createScreenCaptureIntent(), 100);
        });

        ll.addView(perm); ll.addView(cap);
        setContentView(ll);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 100 && res == RESULT_OK) {
            Intent i = new Intent(this, ScreenCaptureService.class)
                .putExtra("code", res).putExtra("data", data);
            startForegroundService(i);
            Toast.makeText(this, "Захват запущен", Toast.LENGTH_SHORT).show();
        }
    }
}
