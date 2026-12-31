package org.quds.buraq.pulse;

import android.app.NativeActivity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.nio.charset.StandardCharsets;

public class MainActivity extends NativeActivity implements TextWatcher, TextView.OnEditorActionListener, View.OnKeyListener {
    private EditText imeBridge;
    private boolean updatingBridge = false;

    private native void nativeCommitUtf8(byte[] utf8);
    private native void nativeKeyAction(int action);
    private native void nativeSyncClipboardIn(byte[] utf8);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            imeBridge = new EditText(this);
            imeBridge.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            imeBridge.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            imeBridge.setAlpha(0.0f);
            imeBridge.setBackgroundColor(0);
            imeBridge.setVisibility(View.GONE);
            imeBridge.setFocusable(true);
            imeBridge.setFocusableInTouchMode(true);
            addContentView(imeBridge, new FrameLayout.LayoutParams(1, 1));
            resetImeAnchor();
            imeBridge.addTextChangedListener(this);
            imeBridge.setOnEditorActionListener(this);
            imeBridge.setOnKeyListener(this);
        } catch (Throwable ignored) {}
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable s) {
        if (updatingBridge) return;
        try {
            String cur = s.toString();
            if (cur.length() == 0) {
                nativeKeyAction(1);
                resetImeAnchor();
            } else if (cur.length() > 1) {
                String added = cur.startsWith("\u200B") ? cur.substring(1) : cur;
                if (!added.isEmpty()) {
                    nativeCommitUtf8(added.getBytes(StandardCharsets.UTF_8));
                }
                resetImeAnchor();
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
        try {
            nativeKeyAction(2);
            buraqSetKeyboard(false);
        } catch (Throwable ignored) {}
        return true;
    }

    @Override
    public boolean onKey(View v, int keyCode, KeyEvent event) {
        if (event != null && event.getAction() == KeyEvent.ACTION_DOWN) {
            try {
                if (keyCode == KeyEvent.KEYCODE_DEL) { nativeKeyAction(1); return true; }
                if (keyCode == KeyEvent.KEYCODE_ENTER) { nativeKeyAction(2); buraqSetKeyboard(false); return true; }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private void resetImeAnchor() {
        if (imeBridge == null) return;
        updatingBridge = true;
        imeBridge.setText("\u200B");
        imeBridge.setSelection(1);
        updatingBridge = false;
    }

    public void buraqSetKeyboard(final boolean show) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    syncSystemClipboardToNative();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm == null || imeBridge == null) return;
                    if (show) {
                        imeBridge.setVisibility(View.VISIBLE);
                        resetImeAnchor();
                        imeBridge.requestFocus();
                        imm.showSoftInput(imeBridge, InputMethodManager.SHOW_IMPLICIT);
                    } else {
                        imm.hideSoftInputFromWindow(imeBridge.getWindowToken(), 0);
                        imeBridge.clearFocus();
                        imeBridge.setVisibility(View.GONE);
                    }
                } catch (Throwable ignored) {}
            }
        });
    }

    public void buraqSetClipboard(final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("buraq", text == null ? "" : text));
                    }
                } catch (Throwable ignored) {}
            }
        });
    }

    private void syncSystemClipboardToNative() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
                if (cs != null && cs.length() > 0) {
                    nativeSyncClipboardIn(cs.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Throwable ignored) {}
    }
}
