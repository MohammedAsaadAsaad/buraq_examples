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
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import java.nio.charset.StandardCharsets;

public class MainActivity extends NativeActivity {
    private EditText imeBridge;
    private boolean updatingBridge = false;

    private native void nativeCommitUtf8(byte[] utf8);
    private native void nativeKeyAction(int action);
    private native void nativeSyncClipboardIn(byte[] utf8);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        imeBridge = new EditText(this);
        imeBridge.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        imeBridge.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        imeBridge.setAlpha(0.0f);
        imeBridge.setBackgroundColor(0);
        imeBridge.setFocusable(true);
        imeBridge.setFocusableInTouchMode(true);
        addContentView(imeBridge, new FrameLayout.LayoutParams(1, 1));

        resetImeAnchor();
        imeBridge.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (updatingBridge) return;
                String cur = s.toString();
                if (cur.length() == 0) {
                    nativeKeyAction(1); // Backspace
                    resetImeAnchor();
                } else if (cur.length() > 1) {
                    String added = cur.startsWith("\u200B") ? cur.substring(1) : cur;
                    if (!added.isEmpty()) {
                        nativeCommitUtf8(added.getBytes(StandardCharsets.UTF_8));
                    }
                    resetImeAnchor();
                }
            }
        });
        imeBridge.setOnEditorActionListener((v, actionId, event) -> {
            nativeKeyAction(2); // Enter / Done
            buraqSetKeyboard(false);
            return true;
        });
        imeBridge.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_DEL) { nativeKeyAction(1); return true; }
                if (keyCode == KeyEvent.KEYCODE_ENTER) { nativeKeyAction(2); buraqSetKeyboard(false); return true; }
            }
            return false;
        });
    }

    private void resetImeAnchor() {
        updatingBridge = true;
        imeBridge.setText("\u200B");
        imeBridge.setSelection(1);
        updatingBridge = false;
    }

    public void buraqSetKeyboard(final boolean show) {
        runOnUiThread(() -> {
            syncSystemClipboardToNative();
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm == null || imeBridge == null) return;
            if (show) {
                resetImeAnchor();
                imeBridge.requestFocus();
                imm.showSoftInput(imeBridge, InputMethodManager.SHOW_IMPLICIT);
            } else {
                imm.hideSoftInputFromWindow(imeBridge.getWindowToken(), 0);
                imeBridge.clearFocus();
            }
        });
    }

    public void buraqSetClipboard(final String text) {
        runOnUiThread(() -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("buraq", text == null ? "" : text));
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
