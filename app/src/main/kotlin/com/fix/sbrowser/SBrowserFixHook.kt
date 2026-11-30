package com.fix.sbrowser

import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.os.Bundle
import android.util.Log
import android.view.View
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XC_MethodHook.MethodHookParam
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

private const val TAG = "SBrowserFix"

/** Nulls the argument, which disables RenderEffect (blur etc.) in this process. */
private val dropRenderEffect = object : XC_MethodHook() {
    override fun beforeHookedMethod(param: MethodHookParam) {
        if (param.args[0] != null) {
            param.args[0] = null
        }
    }
}

class SBrowserFixHook : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.sec.android.app.sbrowser") return
        Log.i(TAG, "Loaded in ${lpparam.processName}")

        try {
            XposedHelpers.findAndHookMethod(
                View::class.java, "setRenderEffect", RenderEffect::class.java, dropRenderEffect,
            )
        } catch (_: Throwable) {
        }

        try {
            XposedHelpers.findAndHookMethod(
                RenderNode::class.java, "setRenderEffect", RenderEffect::class.java, dropRenderEffect,
            )
        } catch (_: Throwable) {
        }

        try {
            XposedHelpers.findAndHookMethod(
                Activity::class.java, "onCreate", Bundle::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val act = param.thisObject as Activity
                        val cls = act.javaClass.name
                        if (cls.contains(".settings.")) {
                            Log.i(TAG, "Set software layer for $cls")
                            act.window.decorView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                        }
                    }
                },
            )
            Log.i(TAG, "Hooked Activity.onCreate")
        } catch (t: Throwable) {
            Log.w(TAG, "Hook Activity.onCreate failed: $t")
        }
    }
}
