package com.onekey.usbdebug;

import android.content.ContentResolver;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public class ToggleTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTileState();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!DebugSettings.hasPermission(this)) {
            Toast.makeText(this, R.string.tile_permission_missing, Toast.LENGTH_LONG).show();
            return;
        }

        ContentResolver resolver = getContentResolver();
        boolean enabled = !DebugSettings.isAllMainEnabled(resolver);
        DebugSettings.setAll(resolver, enabled);

        Toast.makeText(
                this,
                enabled ? R.string.tile_enabled_toast : R.string.tile_disabled_toast,
                Toast.LENGTH_SHORT
        ).show();
        updateTileState();
    }

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) return;

        boolean enabled = DebugSettings.isAllMainEnabled(getContentResolver());
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(enabled ? R.string.tile_label_on : R.string.tile_label_off));
        tile.updateTile();
    }
}
