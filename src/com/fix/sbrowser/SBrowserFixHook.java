package com.fix.sbrowser;

import android.app.Activity;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class SBrowserFixHook implements IXposedHookLoadPackage {
    private static final String TAG = "SBrowserFix";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.sec.android.app.sbrowser".equals(lpparam.packageName)) return;
        Log.i(TAG, "Loaded in " + lpparam.processName);

        try {
            XposedHelpers.findAndHookMethod(View.class, "setRenderEffect", RenderEffect.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (param.args[0] != null) {
                        param.args[0] = null;
                    }
                }
            });
        } catch (Throwable ignored) {}

        try {
            XposedHelpers.findAndHookMethod(RenderNode.class, "setRenderEffect", RenderEffect.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (param.args[0] != null) {
                        param.args[0] = null;
                    }
                }
            });
        } catch (Throwable ignored) {}

        try {
            XposedHelpers.findAndHookMethod(Activity.class, "onCreate", Bundle.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Activity act = (Activity) param.thisObject;
                    String cls = act.getClass().getName();
                    if (cls.contains(".settings.")) {
                        Log.i(TAG, "Set software layer for " + cls);
                        act.getWindow().getDecorView().setLayerType(View.LAYER_TYPE_SOFTWARE, null);
                    }
                }
            });
            Log.i(TAG, "Hooked Activity.onCreate");
        } catch (Throwable t) {
            Log.w(TAG, "Hook Activity.onCreate failed: " + t);
        }
    }
}
