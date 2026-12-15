package io.github.evilmammoth.taskclock;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** "Close Simmer completely": closes the screen, removes it from recent apps, and ends the app's process. */
@CapacitorPlugin(name = "SimmerQuit")
public class QuitPlugin extends Plugin {
    @PluginMethod
    public void quit(PluginCall call) {
        call.resolve();
        Activity a = getActivity();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (a != null) a.finishAndRemoveTask();
            new Handler(Looper.getMainLooper()).postDelayed(() -> Process.killProcess(Process.myPid()), 300);
        }, 150);
    }
}
