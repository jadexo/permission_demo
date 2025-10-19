package com.zyzj.app.permissiondemo;

import android.Manifest;
import android.app.Dialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private ActivityResultLauncher<String[]> permissionLauncher;
    private Dialog rationaleDialog;
    private String currentPermissionType;

    // 权限配置
    private final PermissionConfig[] permissionConfigs = {
            new PermissionConfig(
                    "location",
                    "📍 需要位置权限",
                    "我们需要获取您的位置信息用于：\n• 显示附近的商家和服务\n• 聊天时给好友发送定位消息\n• 快速填写您的收货地址",
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }
            ),
            new PermissionConfig(
                    "media",
                    "📁 需要存储权限",
                    "我们需要访问您的设备存储用于：\n• 上传个人头像\n• 聊天时您可以选择分享的文件和照片\n• 上传您的收货地址附近照片",
                    new String[]{
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                    }
            ),
            new PermissionConfig(
                    "camera",
                    "📷 需要相机权限",
                    "相机权限将用于以下功能：\n• 拍摄个人头像和照片\n• 聊天时发送拍摄的视频消息和拍摄的照片\n• 二维码扫码加好友",
                    new String[]{Manifest.permission.CAMERA}
            ),
            new PermissionConfig(
                    "microphone",
                    "🎤 需要麦克风权限",
                    "麦克风权限将用于以下功能：\n• 聊天时发送语音消息",
                    new String[]{Manifest.permission.RECORD_AUDIO}
            )
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializePermissionLauncher();
        setupClickListeners();
    }

    private void initializePermissionLauncher() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    // 延迟关闭自定义提示对话框，确保用户能看到
                    handler.postDelayed(this::dismissRationaleDialog, 300);

                    // 检查权限结果
                    boolean allGranted = true;
                    for (Boolean granted : result.values()) {
                        if (!granted) {
                            allGranted = false;
                            break;
                        }
                    }

                    if (allGranted) {
                        // 权限授予成功，执行相应功能
                        handlePermissionGranted();
                    } else {
                        // 权限被拒绝，显示拒绝提示
                        showPermissionDeniedDialog();
                    }
                }
        );
    }

    private void setupClickListeners() {
        findViewById(R.id.btn_location).setOnClickListener(v ->
                requestPermission(permissionConfigs[0]));
        findViewById(R.id.btn_media).setOnClickListener(v ->
                requestPermission(permissionConfigs[1]));
        findViewById(R.id.btn_camera).setOnClickListener(v ->
                requestPermission(permissionConfigs[2]));
        findViewById(R.id.btn_microphone).setOnClickListener(v ->
                requestPermission(permissionConfigs[3]));
    }

    /**
     * 请求权限 - 显示顶部提示信息并触发系统弹窗
     */
    private void requestPermission(PermissionConfig config) {
        currentPermissionType = config.type;

        // 先检查是否已有权限
        if (hasPermissions(config.permissions)) {
            handlePermissionGranted();
            return;
        }

        // 显示顶部自定义提示对话框
        showTopRationaleDialog(config.title, config.message);

        // 延迟发起系统权限申请，确保提示信息先显示
        handler.postDelayed(() -> {
            permissionLauncher.launch(config.permissions);
        }, 300);
    }

    /**
     * 显示顶部自定义提示对话框 - 无蒙版版本
     */
    private void showTopRationaleDialog(String title, String message) {
        try {
            rationaleDialog = new Dialog(this, android.R.style.Theme_NoTitleBar);

            Window window = rationaleDialog.getWindow();
            if (window != null) {
                // 关键设置：完全移除蒙版和背景变暗
                WindowManager.LayoutParams params = window.getAttributes();

                // 设置位置在顶部
                params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                params.y = 80; // 距离顶部的距离
                params.width = WindowManager.LayoutParams.MATCH_PARENT;
                params.height = WindowManager.LayoutParams.WRAP_CONTENT;

                // 重要：完全移除蒙版和变暗效果
                params.dimAmount = 0.0f;
                params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS |
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
                        WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR;

                window.setAttributes(params);

                // 完全透明背景
                window.setBackgroundDrawableResource(android.R.color.transparent);
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            }

            rationaleDialog.setContentView(R.layout.dialog_permission_rationale);
            rationaleDialog.setCancelable(false);

            // 设置内容
            TextView tvTitle = rationaleDialog.findViewById(R.id.tvTitle);
            TextView tvMessage = rationaleDialog.findViewById(R.id.tvMessage);
            tvTitle.setText(title);
            tvMessage.setText(message);

            rationaleDialog.show();

        } catch (Exception e) {
            e.printStackTrace();
            // 如果对话框显示失败，直接请求权限
            permissionLauncher.launch(getCurrentPermissions());
        }
    }

    /**
     * 获取当前权限数组
     */
    private String[] getCurrentPermissions() {
        for (PermissionConfig config : permissionConfigs) {
            if (config.type.equals(currentPermissionType)) {
                return config.permissions;
            }
        }
        return new String[0];
    }

    /**
     * 关闭自定义提示对话框
     */
    private void dismissRationaleDialog() {
        if (rationaleDialog != null && rationaleDialog.isShowing()) {
            rationaleDialog.dismiss();
            rationaleDialog = null;
        }
    }

    /**
     * 权限授予成功处理
     */
    private void handlePermissionGranted() {
        String message = "";
        switch (currentPermissionType) {
            case "location":
                message = "位置权限已获取，开始定位...";
                break;
            case "media":
                message = "存储权限已获取，可以访问文件了";
                break;
            case "camera":
                message = "相机权限已获取，可以拍照了";
                break;
            case "microphone":
                message = "麦克风权限已获取，可以开始录音了";
                break;
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * 显示权限拒绝提示对话框
     */
    private void showPermissionDeniedDialog() {
        String message = "";
        switch (currentPermissionType) {
            case "location":
                message = "位置权限被拒绝，无法为您提供附近商家推荐和导航服务。";
                break;
            case "media":
                message = "存储权限被拒绝，无法保存和读取文件。";
                break;
            case "camera":
                message = "相机权限被拒绝，无法使用拍照和扫码功能。";
                break;
            case "microphone":
                message = "麦克风权限被拒绝，无法使用语音消息功能。";
                break;
        }

        new AlertDialog.Builder(this)
                .setTitle("权限提示")
                .setMessage(message)
                .setPositiveButton("确定", null)
                .setCancelable(true)
                .show();
    }

    /**
     * 检查是否已有权限
     */
    private boolean hasPermissions(String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) !=
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private final android.os.Handler handler = new android.os.Handler();

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        dismissRationaleDialog();
    }

    /**
     * 权限配置类
     */
    private static class PermissionConfig {
        String type;
        String title;
        String message;
        String[] permissions;

        PermissionConfig(String type, String title, String message, String[] permissions) {
            this.type = type;
            this.title = title;
            this.message = message;
            this.permissions = permissions;
        }
    }
}