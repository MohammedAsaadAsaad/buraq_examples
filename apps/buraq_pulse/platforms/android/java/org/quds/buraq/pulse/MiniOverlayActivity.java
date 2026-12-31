package org.quds.buraq.pulse;

import android.app.NativeActivity;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.view.WindowManager;

/**
 * Second Independent Zero-Dim Cut-Out Transparent NativeActivity (SURFACE_MINI = 2).
 * Runs simultaneously alongside MainActivity and OverlayActivity while sharing Buraq's live state!
 */
public class MiniOverlayActivity extends NativeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFormat(PixelFormat.TRANSLUCENT);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        getWindow().setDimAmount(0.0f);
    }
}
