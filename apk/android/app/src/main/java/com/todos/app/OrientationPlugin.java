package com.todos.app;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "TodoOrientation")
public class OrientationPlugin extends Plugin {
    private final OnBackPressedCallback back = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
            getBridge().getWebView().evaluateJavascript("window.appBack && window.appBack()", null);
        }
    };

    @Override
    public void load() {
        getActivity().getOnBackPressedDispatcher().addCallback(getActivity(), back);
    }

    @PluginMethod
    public void setBackEnabled(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            back.setEnabled(call.getBoolean("enabled", false));
            call.resolve();
        });
    }

    @PluginMethod
    public void setPortrait(PluginCall call) {
        boolean locked = call.getBoolean("locked", true);
        Activity activity = getActivity();
        activity.runOnUiThread(() -> {
            try {
                activity.setRequestedOrientation(locked
                    ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    : ActivityInfo.SCREEN_ORIENTATION_USER);
                call.resolve();
            } catch (RuntimeException ex) {
                call.reject("当前窗口无法切换方向", ex);
            }
        });
    }
}
