package com.todos.app;

import android.os.Bundle;
import androidx.core.view.WindowCompat;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        /* 自己写的插件要在 super.onCreate 之前注册，否则 Bridge 初始化时找不到 */
        registerPlugin(SaveFilePlugin.class);
        registerPlugin(OrientationPlugin.class);
        super.onCreate(savedInstanceState);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
            .setAppearanceLightStatusBars(true);
    }
}
