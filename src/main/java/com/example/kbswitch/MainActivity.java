package com.example.kbswitch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Button button = new Button(this);
        button.setText("Switch");
        button.setTextSize(32);
        button.setOnClickListener(v -> switchKeyboard());
        setContentView(button);
    }

    private void switchKeyboard() {
        if (SwitchService.instance == null) {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            return;
        }
        String current = Settings.Secure.getString(
                getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        String target = current != null && current.startsWith("com.google.android.inputmethod.latin/")
                ? "com.samsung.android.honeyboard"
                : "com.google.android.inputmethod.latin";

        InputMethodManager imm = getSystemService(InputMethodManager.class);
        for (InputMethodInfo info : imm.getEnabledInputMethodList()) {
            if (info.getPackageName().equals(target)
                    && SwitchService.instance.getSoftKeyboardController()
                            .switchToInputMethod(info.getId())) {
                finish();
                return;
            }
        }
        String report = "Current: " + current + "\nTarget: " + target + "\nSeen:";
        for (InputMethodInfo info : imm.getEnabledInputMethodList()) {
            report += "\n" + info.getId();
        }
        new AlertDialog.Builder(this).setMessage(report).show();
    }
}
