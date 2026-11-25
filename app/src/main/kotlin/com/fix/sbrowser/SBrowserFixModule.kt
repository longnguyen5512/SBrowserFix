package com.fix.sbrowser

import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.os.Bundle
import android.util.Log
import android.view.View
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedInterface.ExceptionMode
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam

private const val TAG = "SBrowserFix"
private const val TARGET = "com.sec.android.app.sbrowser"

/** Nulls the argument, which disables RenderEffect (blur etc.) in this process. */
private val dropRenderEffect = XposedInterface.Hooker { chain ->
    if (chain.getArg(0) != null) chain.proceed(arrayOf<Any?>(null)) else chain.proceed()
}

class SBrowserFixModule : XposedModule() {
    private var processName = "?"

    override fun onModuleLoaded(param: ModuleLoadedParam) {
        processName = param.processName
    }

    override fun onPackageReady(param: PackageReadyParam) {
        if (param.packageName != TARGET) return
        Log.i(TAG, "Loaded in $processName")

        try {
            hook(View::class.java.getDeclaredMethod("setRenderEffect", RenderEffect::class.java))
                .setExceptionMode(ExceptionMode.PROTECTIVE)
                .intercept(dropRenderEffect)
        } catch (_: Throwable) {
        }

        try {
            hook(RenderNode::class.java.getDeclaredMethod("setRenderEffect", RenderEffect::class.java))
                .setExceptionMode(ExceptionMode.PROTECTIVE)
                .intercept(dropRenderEffect)
        } catch (_: Throwable) {
        }

        try {
            hook(Activity::class.java.getDeclaredMethod("onCreate", Bundle::class.java))
                .setExceptionMode(ExceptionMode.PROTECTIVE)
                .intercept { chain ->
                    val res = chain.proceed()
                    val act = chain.thisObject as Activity
                    val cls = act.javaClass.name
                    if (cls.contains(".settings.")) {
                        Log.i(TAG, "Set software layer for $cls")
                        act.window.decorView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                    }
                    res
                }
            Log.i(TAG, "Hooked Activity.onCreate")
        } catch (t: Throwable) {
            Log.w(TAG, "Hook Activity.onCreate failed: $t")
        }
    }
}
