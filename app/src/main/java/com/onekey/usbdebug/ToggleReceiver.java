package com.onekey.usbdebug;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class ToggleReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!"com.onekey.usbdebug.action.TOGGLE".equals(intent.getAction())) return;

        if (!DebugSettings.hasPermission(context)) {
            Toast.makeText(context, R.string.receiver_permission_missing, Toast.LENGTH_LONG).show();
            return;
        }

        ContentResolver resolver = context.getContentResolver();
        boolean targetState = intent.hasExtra("enable")
                ? intent.getBooleanExtra("enable", false)
                : !DebugSettings.isAllMainEnabled(resolver);

        try {
            DebugSettings.setAll(resolver, targetState);
            Toast.makeText(
                    context,
                    targetState ? R.string.receiver_enabled_toast : R.string.receiver_disabled_toast,
                    Toast.LENGTH_SHORT
            ).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(
                    context,
                    context.getString(R.string.receiver_failed_toast, String.valueOf(e.getMessage())),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
