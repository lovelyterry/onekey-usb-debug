package com.onekey.usbdebug;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private View layoutInstructions;
    private View layoutDashboard;
    private TextView tvCommand;
    private View viewStatusDot;
    private TextView tvMasterStatus;
    private TextView tvMasterSummary;
    private Switch switchDeveloperOptions;
    private Switch switchUsbDebug;
    private Switch switchWirelessDebug;
    private Switch switchBypassRestrictions;
    private Button btnMasterToggle;

    private boolean isUpdatingUI = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (DebugSettings.hasPermission(this)) {
            showDashboard();
        } else {
            layoutInstructions.setVisibility(View.VISIBLE);
            layoutDashboard.setVisibility(View.GONE);
        }
    }

    private void initViews() {
        layoutInstructions = findViewById(R.id.layout_instructions);
        layoutDashboard = findViewById(R.id.layout_dashboard);
        tvCommand = findViewById(R.id.tv_command);
        viewStatusDot = findViewById(R.id.view_status_dot);
        tvMasterStatus = findViewById(R.id.tv_master_status);
        tvMasterSummary = findViewById(R.id.tv_master_summary);
        switchDeveloperOptions = findViewById(R.id.switch_developer_options);
        switchUsbDebug = findViewById(R.id.switch_usb_debug);
        switchWirelessDebug = findViewById(R.id.switch_wireless_debug);
        switchBypassRestrictions = findViewById(R.id.switch_bypass_restrictions);
        btnMasterToggle = findViewById(R.id.btn_master_toggle);

        if (!DebugSettings.isWirelessDebugSupported()) {
            findViewById(R.id.divider_wireless_debug).setVisibility(View.GONE);
            findViewById(R.id.row_wireless_debug).setVisibility(View.GONE);
        }
    }

    private void setupListeners() {
        findViewById(R.id.btn_copy).setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("ADB Command", tvCommand.getText()));
                Toast.makeText(this, R.string.copied_toast, Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btn_recheck).setOnClickListener(v -> {
            if (DebugSettings.hasPermission(this)) {
                Toast.makeText(this, R.string.permission_success_toast, Toast.LENGTH_SHORT).show();
                showDashboard();
            } else {
                Toast.makeText(this, R.string.permission_error_toast, Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btn_root_grant).setOnClickListener(v -> {
            if (grantPermissionViaRoot() && DebugSettings.hasPermission(this)) {
                Toast.makeText(this, R.string.root_success_toast, Toast.LENGTH_SHORT).show();
                showDashboard();
            } else {
                Toast.makeText(this, R.string.root_failed_toast, Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.row_developer_options).setOnClickListener(v -> switchDeveloperOptions.toggle());
        findViewById(R.id.row_usb_debug).setOnClickListener(v -> switchUsbDebug.toggle());
        findViewById(R.id.row_wireless_debug).setOnClickListener(v -> switchWirelessDebug.toggle());
        findViewById(R.id.row_bypass_restrictions).setOnClickListener(v -> switchBypassRestrictions.toggle());

        ContentResolver resolver = getContentResolver();
        switchDeveloperOptions.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isUpdatingUI) {
                DebugSettings.setDeveloperOptionsEnabled(resolver, isChecked);
                updateUIState();
            }
        });

        switchUsbDebug.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isUpdatingUI) {
                DebugSettings.setUsbDebugEnabled(resolver, isChecked);
                updateUIState();
            }
        });

        switchWirelessDebug.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isUpdatingUI) {
                DebugSettings.setWirelessDebugEnabled(resolver, isChecked);
                refreshSwitchesState();
                updateUIState();
            }
        });

        switchBypassRestrictions.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isUpdatingUI) {
                DebugSettings.setBypassRestrictionsEnabled(resolver, isChecked);
                updateUIState();
            }
        });

        btnMasterToggle.setOnClickListener(v -> {
            boolean targetState = !DebugSettings.isAllMainEnabled(resolver);
            DebugSettings.setAll(resolver, targetState);
            refreshSwitchesState();
            updateUIState();
            Toast.makeText(
                    this,
                    targetState ? R.string.enabled_all_toast : R.string.disabled_all_toast,
                    Toast.LENGTH_SHORT
            ).show();
        });

        findViewById(R.id.btn_open_settings).setOnClickListener(v -> openDeveloperSettings());
    }

    private void openDeveloperSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception ex) {
                Toast.makeText(this, R.string.open_settings_failed, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showDashboard() {
        layoutInstructions.setVisibility(View.GONE);
        layoutDashboard.setVisibility(View.VISIBLE);
        refreshSwitchesState();
        updateUIState();
    }

    private void refreshSwitchesState() {
        ContentResolver resolver = getContentResolver();
        isUpdatingUI = true;
        switchDeveloperOptions.setChecked(DebugSettings.isDeveloperOptionsEnabled(resolver));
        switchUsbDebug.setChecked(DebugSettings.isUsbDebugEnabled(resolver));
        switchWirelessDebug.setChecked(DebugSettings.isWirelessDebugEnabled(resolver));
        switchBypassRestrictions.setChecked(DebugSettings.isBypassRestrictionsEnabled(resolver));
        isUpdatingUI = false;
    }

    private void updateUIState() {
        boolean isDevEnabled = switchDeveloperOptions.isChecked();
        boolean isUsbEnabled = switchUsbDebug.isChecked();
        boolean isWirelessEnabled = switchWirelessDebug.isChecked();
        boolean isBypassEnabled = switchBypassRestrictions.isChecked();

        if (isDevEnabled && isUsbEnabled) {
            applyState(R.color.status_on, R.string.status_enabled, R.string.status_summary_enabled,
                    R.string.disable_all, R.drawable.bg_btn_danger, R.color.danger_text);
        } else if (isDevEnabled || isUsbEnabled || isWirelessEnabled || isBypassEnabled) {
            applyState(R.color.status_partial, R.string.status_partial, R.string.status_summary_partial,
                    R.string.enable_all, R.drawable.bg_btn_primary, R.color.text_on_accent);
        } else {
            applyState(R.color.status_off, R.string.status_disabled, R.string.status_summary_disabled,
                    R.string.enable_all, R.drawable.bg_btn_primary, R.color.text_on_accent);
        }
    }

    private void applyState(int dotColor, int statusText, int summaryText,
                            int buttonText, int buttonBg, int buttonTextColor) {
        viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(getColor(dotColor)));
        tvMasterStatus.setText(statusText);
        tvMasterSummary.setText(summaryText);
        btnMasterToggle.setText(buttonText);
        btnMasterToggle.setBackgroundResource(buttonBg);
        btnMasterToggle.setTextColor(getColor(buttonTextColor));
    }

    private boolean grantPermissionViaRoot() {
        try {
            Process process = Runtime.getRuntime().exec("su");
            java.io.OutputStream os = process.getOutputStream();
            os.write("pm grant com.onekey.usbdebug android.permission.WRITE_SECURE_SETTINGS\n".getBytes());
            os.write("exit\n".getBytes());
            os.flush();
            return process.waitFor() == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
