package org.quds.buraq.pulse;

import android.app.NativeActivity;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.view.WindowManager;

public class OverlayActivity extends NativeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFormat(PixelFormat.TRANSLUCENT);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        getWindow().setDimAmount(0.0f);
    }
}
