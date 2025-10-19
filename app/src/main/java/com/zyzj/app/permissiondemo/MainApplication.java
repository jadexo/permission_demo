package com.zyzj.app.permissiondemo;

import android.app.Application;
import android.content.Context;
import android.util.Log;


public class MainApplication extends Application {
    private static final String TAG = "MainApplication";
    private static MainApplication instance;

    // 获取Application的上下文，避免内存泄漏
    public static Context getAppContext() {
        return instance.getApplicationContext();
    }

    // 获取Application的单例实例
    public static MainApplication getInstance() {
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        Log.i(TAG,"run Application");


    }
}
