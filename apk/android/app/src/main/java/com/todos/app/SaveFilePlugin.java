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

/** 通过系统文件选择器保存 UTF-8 备份。用户取消时，前端识别 cancelled 并停止导出。 */
@CapacitorPlugin(name = "SaveFile")
public class SaveFilePlugin extends Plugin {

    private static final String TAG = "SaveFilePlugin";

    @PluginMethod
    public void saveText(PluginCall call) {
        String content = call.getString("content");
        if (content == null) {
            call.reject("内容为空");
            return;
        }
        String filename = call.getString("filename", "backup.json");
        String mime = call.getString("mime", "application/json");

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(mime);
        intent.putExtra(Intent.EXTRA_TITLE, filename);
        startActivityForResult(call, intent, "saveResult");
    }

    @ActivityCallback
    private void saveResult(PluginCall call, ActivityResult result) {
        if (call == null) return;
        String content = call.getString("content");

        if (result == null || result.getResultCode() != Activity.RESULT_OK) {
            call.reject("cancelled");
            return;
        }
        Intent data = result.getData();
        Uri uri = data == null ? null : data.getData();
        if (uri == null) {
            call.reject("无法获取保存位置");
            return;
        }
        if (content == null) {
            call.reject("内容已失效，请重试");
            return;
        }

        // 截断同名文件，关闭输出流成功后再通知网页。
        try (OutputStream output = getContext().getContentResolver().openOutputStream(uri, "wt")) {
            if (output == null) {
                call.reject("无法打开目标文件");
                return;
            }
            output.write(content.getBytes(StandardCharsets.UTF_8));
            output.flush();
        } catch (Exception error) {
            Log.e(TAG, "写入备份失败", error);
            call.reject("无法写入备份，请重试");
            return;
        }

        JSObject response = new JSObject();
        response.put("uri", uri.toString());
        call.resolve(response);
    }
}
