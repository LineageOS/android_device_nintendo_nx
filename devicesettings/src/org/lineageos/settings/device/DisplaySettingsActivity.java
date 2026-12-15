/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.SystemProperties;
import android.view.WindowManagerPolicyConstants;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

public class DisplaySettingsActivity extends CollapsingToolbarBaseActivity {
    public final Receiver mReceiver = new Receiver();
    public boolean mExternalDisplayConnected;
    private String sku = SystemProperties.get("ro.product.name", "");

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                            new DisplaySettingsFragment())
                    .commitNow();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!sku.equals("vali")) {
            unregisterReceiver(mReceiver);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!sku.equals("vali")) {
            mReceiver.init(this);
        }
    }

    final class Receiver extends BroadcastReceiver {
        public boolean mBlocked;
        private boolean mReceivedInitialIntent = false;

        public void init(Context context) {
            mReceivedInitialIntent = false;

            // Refresh UI on external display status change
            IntentFilter filter = new IntentFilter();
            filter.addAction(WindowManagerPolicyConstants.ACTION_HDMI_PLUGGED);
            context.registerReceiver(this, filter);
        }

        public void onReceive(Context context, Intent intent) {
            mExternalDisplayConnected = intent.getBooleanExtra(
                    WindowManagerPolicyConstants.EXTRA_HDMI_PLUGGED_STATE, false);

            if (mBlocked) {
                return;
            }

            if (mReceivedInitialIntent) {
                recreate();
            }

            mReceivedInitialIntent = true;
        }
    }
}
