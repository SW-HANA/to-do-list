package com.todos.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.activity.result.ActivityResult;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 保存文本文件到用户选的位置。
 *
 * 用系统 SAF（ACTION_CREATE_DOCUMENT）弹「保存到」对话框，用户自己选目录
 * （下载、文档、网盘等），不需要任何存储权限，也不会因为 Android 版本的分区存储
 * 而在某些机型上静默失败。
 *
 * JS 侧用法：
 *   Capacitor.Plugins.SaveFile.saveText({ filename:'todos-backup-2026-12-11.json',
 *                                        content:'...', mime:'application/json' })
 *     .then(...)          // 已保存，返回 { uri }
 *     .catch(e => ...)    // e.message === 'cancelled' 表示用户点了取消
 */
@CapacitorPlugin(name = "SaveFile")
public class SaveFilePlugin extends Plugin {

    private static final String TAG = "SaveFilePlugin";

    /** 等用户选完保存位置期间，先把要写的内容留在这里 */
    private String pendingContent = null;

    @PluginMethod
    public void saveText(PluginCall call) {
        String content = call.getString("content");
        if (content == null) {
            call.reject("内容为空");
            return;
        }
        String filename = call.getString("filename", "backup.json");
        String mime = call.getString("mime", "application/json");

        pendingContent = content;

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(mime);
        intent.putExtra(Intent.EXTRA_TITLE, filename);
        startActivityForResult(call, intent, "saveResult");
    }

    @ActivityCallback
    private void saveResult(PluginCall call, ActivityResult result) {
        String content = pendingContent;
        pendingContent = null;

        if (call == null) return;

        if (result == null || result.getResultCode() != Activity.RESULT_OK) {
            call.reject("cancelled");
            return;
        }
        Intent data = result.getData();
        Uri uri = data == null ? null : data.getData();
        if (uri == null) {
            call.reject("没有拿到保存位置");
            return;
        }
        if (content == null) {
            call.reject("内容已失效，请重试");
            return;
        }

        OutputStream os = null;
        try {
            // "wt" = 写入并截断，避免选到同名文件时留下残余
            os = getContext().getContentResolver().openOutputStream(uri, "wt");
            if (os == null) throw new Exception("无法打开目标文件");
            os.write(content.getBytes(StandardCharsets.UTF_8));
            os.flush();

            JSObject ret = new JSObject();
            ret.put("uri", uri.toString());
            call.resolve(ret);
        } catch (Exception e) {
            Log.e(TAG, "写入备份失败", e);
            call.reject("写入失败：" + e.getMessage());
        } finally {
            if (os != null) {
                try { os.close(); } catch (Exception ignored) { }
            }
        }
    }
}
