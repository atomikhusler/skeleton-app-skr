package com.studio.skeleton.core.app

import android.app.Application
import android.content.Intent
import android.os.Build
import android.os.Process
import com.studio.skeleton.BuildConfig
import java.io.PrintWriter
import java.io.StringWriter
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.exitProcess

class CrashHandler private constructor(
    private val application: Application,
    private val previousHandler: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {

    private val handlingCrash = AtomicBoolean(false)

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        if (!handlingCrash.compareAndSet(false, true)) {
            previousHandler?.uncaughtException(thread, throwable)
            return
        }

        val stackTrace = formatCrashReport(thread, throwable)
        runCatching {
            val intent = Intent(application, CrashActivity::class.java).apply {
                putExtra(CrashActivity.EXTRA_STACK_TRACE, stackTrace)
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION,
                )
            }
            application.startActivity(intent)
        }

        Process.killProcess(Process.myPid())
        exitProcess(1)
    }

    private fun formatCrashReport(thread: Thread, throwable: Throwable): String {
        val writer = StringWriter()
        val printWriter = PrintWriter(writer)
        printWriter.println("App Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        printWriter.println("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        printWriter.println("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        printWriter.println("Thread: ${thread.name}")
        printWriter.println()
        throwable.printStackTrace(printWriter)
        printWriter.flush()
        return writer.toString()
    }

    companion object {
        private const val CRASH_PROCESS_SUFFIX = ":crash"

        fun install(application: Application) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                Application.getProcessName().endsWith(CRASH_PROCESS_SUFFIX)
            ) {
                return
            }
            val currentHandler = Thread.getDefaultUncaughtExceptionHandler()
            if (currentHandler is CrashHandler) return
            Thread.setDefaultUncaughtExceptionHandler(
                CrashHandler(
                    application = application,
                    previousHandler = currentHandler,
                ),
            )
        }
    }
}
