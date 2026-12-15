package io.github.evilmammoth.taskclock;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Lets the app tell the home screen widget that tasks changed. */
@CapacitorPlugin(name = "SimmerWidget")
public class WidgetPlugin extends Plugin {
    @PluginMethod
    public void refresh(PluginCall call) {
        SimmerWidget.refresh(getContext());
        call.resolve();
    }
}
