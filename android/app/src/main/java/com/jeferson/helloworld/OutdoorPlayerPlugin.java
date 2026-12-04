package com.jeferson.helloworld;

import android.content.Intent;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "OutdoorPlayer")
public class OutdoorPlayerPlugin extends Plugin {
    @PluginMethod
    public void start(PluginCall call) {
        getActivity().startActivity(new Intent(getActivity(), VideoPlayerActivity.class));
        call.resolve();
    }
}
