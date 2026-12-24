package com.onekey.usbdebug;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;

final class DebugSettings {

    private DebugSettings() {}

    static boolean hasPermission(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    static boolean isDeveloperOptionsEnabled(ContentResolver resolver) {
        return Settings.Global.getInt(resolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1;
    }

    static void setDeveloperOptionsEnabled(ContentResolver resolver, boolean enabled) {
        try {
            Settings.Global.putInt(resolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, enabled ? 1 : 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static boolean isUsbDebugEnabled(ContentResolver resolver) {
        return Settings.Global.getInt(resolver, Settings.Global.ADB_ENABLED, 0) == 1;
    }

    static void setUsbDebugEnabled(ContentResolver resolver, boolean enabled) {
        try {
            int value = enabled ? 1 : 0;
            Settings.Global.putInt(resolver, Settings.Global.ADB_ENABLED, value);
            Settings.Secure.putInt(resolver, "adb_enabled", value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static boolean isWirelessDebugSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;
    }

    static boolean isWirelessDebugEnabled(ContentResolver resolver) {
        return isWirelessDebugSupported()
                && Settings.Global.getInt(resolver, "adb_wifi_enabled", 0) == 1;
    }

    static void setWirelessDebugEnabled(ContentResolver resolver, boolean enabled) {
        if (!isWirelessDebugSupported()) return;
        try {
            Settings.Global.putInt(resolver, "adb_wifi_enabled", enabled ? 1 : 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static boolean isBypassRestrictionsEnabled(ContentResolver resolver) {
        return Settings.Global.getInt(resolver, "package_verifier_enable", 1) == 0;
    }

    static void setBypassRestrictionsEnabled(ContentResolver resolver, boolean enabled) {
        try {
            int on = enabled ? 1 : 0;
            int off = enabled ? 0 : 1;
            Settings.Secure.putInt(resolver, "adb_input_method_enable", on);
            Settings.Global.putInt(resolver, "op_permission_monitor_enabled", off);
            Settings.Global.putInt(resolver, "op_permission_monitor_status", off);
            Settings.Global.putInt(resolver, "package_verifier_enable", off);
            Settings.Global.putInt(resolver, "adb_install_verify", off);
            Settings.Secure.putInt(resolver, "adb_install_status", on);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void setAll(ContentResolver resolver, boolean enabled) {
        setDeveloperOptionsEnabled(resolver, enabled);
        setUsbDebugEnabled(resolver, enabled);
        if (!enabled) {
            setWirelessDebugEnabled(resolver, false);
        }
    }

    static boolean isAllMainEnabled(ContentResolver resolver) {
        return isDeveloperOptionsEnabled(resolver) && isUsbDebugEnabled(resolver);
    }
}
