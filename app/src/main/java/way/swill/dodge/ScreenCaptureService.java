package way.swill.dodge;

import android.app.*; import android.content.*; import android.graphics.*;
import android.hardware.display.*; import android.media.*; import android.media.projection.*;
import android.os.*; import androidx.annotation.Nullable;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicReference;

public class ScreenCaptureService extends Service {
    public static final AtomicReference<Bitmap> LAST_FRAME = new AtomicReference<>(null);

    private MediaProjection projection;
    private ImageReader reader;
    private VirtualDisplay vd;

    @Override public int onStartCommand(Intent i, int f, int id) {
        int resultCode = i.getIntExtra("code", 0);
        Intent data = i.getParcelableExtra("data");
        MediaProjectionManager mgr = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        projection = mgr.getMediaProjection(resultCode, data);

        DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = dm.widthPixels, h = dm.heightPixels;

        reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2);
        reader.setOnImageAvailableListener(r -> {
            try (Image img = r.acquireLatestImage()) {
                if (img == null) return;
                Image.Plane plane = img.getPlanes()[0];
                ByteBuffer buf = plane.getBuffer();
                int pw = img.getWidth(), ph = img.getHeight();
                Bitmap bmp = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888);
                bmp.copyPixelsFromBuffer(buf);
                LAST_FRAME.set(bmp);
            } catch (Exception ignored) {}
        }, null);

        vd = projection.createVirtualDisplay("swill", w, h, dm.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader.getSurface(), null, null);

        Notification n = new Notification.Builder(this, "swill")
            .setContentTitle("SWILL Dodge").setContentText("Захват экрана активен")
            .setSmallIcon(android.R.drawable.ic_menu_view).build();
        startForeground(1, n);
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (vd != null) vd.release();
        if (reader != null) reader.close();
        if (projection != null) projection.stop();
        super.onDestroy();
    }
    @Nullable @Override public IBinder onBind(Intent i) { return null; }
}
