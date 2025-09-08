package com.sdk_integ

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import java.lang.ref.WeakReference

class FBModule(reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext),
    MethodChannel.MethodCallHandler {

    private val FB_ENGINE_ID = "fb_engine"
    private val METHOD_CHANNEL_NAME = "com.example.mysdklibrary/method_channel"

    private var methodChannel: MethodChannel? = null
    private var fbEngine: FlutterEngine? = null
    private var appContextRef: WeakReference<Context>? = null

    override fun getName(): String = "FBModule"

    // Called from RN
    @ReactMethod
    fun openFBActivity() {
        launchFBActivity()
    }

    private fun launchFBActivity() {
        val context = reactApplicationContext
        try {
            Handler(Looper.getMainLooper()).post {
                appContextRef = WeakReference(context)
                
                // Initialize Flutter engine first
                initializeFBEngineWithMethodChannel(context)
                
                // Check if engine is properly initialized
                if (fbEngine == null) {
                    Log.e("FBActivityLauncher", "Flutter engine is null, cannot launch activity")
                    Toast.makeText(context, "Flutter engine initialization failed", Toast.LENGTH_LONG).show()
                    return@post
                }

                val intent = FlutterActivity
                    .withCachedEngine(FB_ENGINE_ID)
                    .build(context)

                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                Log.d("FBActivityLauncher", "Flutter activity launched successfully")
                sendToFB("onActivityLaunched", mapOf("status" to "success"))
            }
        } catch (e: Exception) {
            Log.e("FBActivityLauncher", "Error launching FB activity: ${e.message}", e)
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, "FB SDK Demo Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun initializeFBEngineWithMethodChannel(context: Context) {
        try {
            fbEngine = FlutterEngineCache.getInstance().get(FB_ENGINE_ID)
            if (fbEngine == null) {
                Log.d("FBActivityLauncher", "Creating new Flutter engine")
                fbEngine = FlutterEngine(context).apply {
                    dartExecutor.executeDartEntrypoint(
                        DartExecutor.DartEntrypoint.createDefault()
                    )
                }
                FlutterEngineCache.getInstance().put(FB_ENGINE_ID, fbEngine!!)
                Log.d("FBActivityLauncher", "Flutter engine created and cached")
            } else {
                Log.d("FBActivityLauncher", "Using cached Flutter engine")
            }
            setupMethodChannel()
        } catch (e: Exception) {
            Log.e("FBActivityLauncher", "Error initializing Flutter engine: ${e.message}", e)
            fbEngine = null
        }
    }

    private fun setupMethodChannel() {
        fbEngine?.let { engine ->
            methodChannel = MethodChannel(engine.dartExecutor.binaryMessenger, METHOD_CHANNEL_NAME)
            methodChannel?.setMethodCallHandler(this)
        }
    }

    fun sendToFB(
        method: String,
        arguments: Any? = null,
        callback: ((Any?) -> Unit)? = null
    ) {
        Handler(Looper.getMainLooper()).post {
            methodChannel?.invokeMethod(method, arguments, object : MethodChannel.Result {
                override fun success(result: Any?) {
                    Log.d("FBActivityLauncher", "Method $method succeeded: $result")
                    callback?.invoke(result)
                }

                override fun error(errorCode: String, errorMessage: String?, errorDetails: Any?) {
                    Log.e("FBActivityLauncher", "Method $method failed: $errorCode - $errorMessage")
                    callback?.invoke(null)
                }

                override fun notImplemented() {
                    Log.w("FBActivityLauncher", "Method $method not implemented")
                    callback?.invoke(null)
                }
            })
        }
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "getPlatformVersion" -> {
                Handler(Looper.getMainLooper()).post {
                    result.success("Android ${android.os.Build.VERSION.RELEASE}")
                    appContextRef?.get()?.let { safeContext ->
                        Toast.makeText(
                            safeContext,
                            "FB Callback which is triggering in RN",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            else -> {
                Handler(Looper.getMainLooper()).post {
                    result.notImplemented()
                }
            }
        }
    }
}
