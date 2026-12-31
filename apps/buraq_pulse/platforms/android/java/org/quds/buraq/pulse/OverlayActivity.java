package org.quds.buraq.pulse;

import android.app.NativeActivity;
import android.graphics.PixelFormat;
import android.os.Bundle;

public class OverlayActivity extends NativeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFormat(PixelFormat.TRANSLUCENT);
    }
}
