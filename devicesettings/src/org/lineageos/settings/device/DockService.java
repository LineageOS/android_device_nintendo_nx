/*
 * Copyright (C) 2024 The LineageOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.lineageos.settings.device;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Display;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.util.Log;
import android.view.IWindowManager;
import android.view.WindowManagerPolicyConstants;

import android.hardware.power.IPower;
import android.hardware.power.Mode;

import vendor.nvidia.hardware.graphics.display.V1_0.HwcSvcDisplayMode;
import vendor.nvidia.hardware.graphics.display.V1_0.INvDisplay;

public class DockService extends Service {
    private static final String TAG = DockService.class.getSimpleName();
    private static final String SUSTAINED_PERF_PROP = "ro.boot.oc";

    final private Receiver mReceiver = new Receiver();
    private DisplayManager mDisplayManager;
    private INvDisplay mDisplayService;
    private IWindowManager mWindowManager;
    private IPower mPerfMgr;

    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private Runnable mPendingDockSetup;

    private final DisplayManager.DisplayListener mDisplayListener =
            new DisplayManager.DisplayListener() {
        @Override
        public void onDisplayAdded(int displayId) {
            if (displayId == Display.DEFAULT_DISPLAY) {
                return;
            }
            if (mPendingDockSetup != null) {
                mHandler.removeCallbacks(mPendingDockSetup);
            }
            mPendingDockSetup = () -> {
                SharedPreferences sharedPrefs = getSharedPreferences(
                        "org.lineageos.settings.device_preferences", Context.MODE_PRIVATE);
                HwcSvcDisplayMode mode = DisplayUtils.setDisplayMode(1, mDisplayService, sharedPrefs);
                DisplayUtils.applyDockedDisplayScaling(DockService.this, mode);
            };
            // give hwc and hotplug spam time to settle
            mHandler.postDelayed(mPendingDockSetup, 1000);
        }

        @Override
        public void onDisplayRemoved(int displayId) {
            if (displayId == Display.DEFAULT_DISPLAY) {
                return;
            }
            if (mPendingDockSetup != null) {
                mHandler.removeCallbacks(mPendingDockSetup);
                mPendingDockSetup = null;
            }
            DisplayUtils.clearDockedDisplayScaling();
        }

        @Override
        public void onDisplayChanged(int displayId) {
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        // We don't provide binding, so return null
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mWindowManager = IWindowManager.Stub.asInterface(
                                ServiceManager.getService(Context.WINDOW_SERVICE));
        mPerfMgr = IPower.Stub.asInterface(
            ServiceManager.waitForDeclaredService(IPower.DESCRIPTOR + "/default"));

        try {
            mDisplayService = INvDisplay.getService(true /* retry */);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

        mDisplayManager = getSystemService(DisplayManager.class);
        if (mDisplayManager != null) {
            if (mDisplayManager.getDisplays().length <= 1) {
                DisplayUtils.clearDockedDisplayScaling();
            }
            mDisplayManager.registerDisplayListener(
                    mDisplayListener, new Handler(Looper.getMainLooper()));
        }

        mReceiver.init();

        return super.onStartCommand(intent, flags, startId);
    }

    final class Receiver extends BroadcastReceiver {
        private boolean mExternalDisplayConnected = false;

        private void updatePowerState(Context context, boolean connected) {
            final SharedPreferences sharedPrefs = context
                    .getSharedPreferences("org.lineageos.settings.device_preferences",
                            Context.MODE_PRIVATE);
            final boolean perfMode = sharedPrefs.getBoolean("perf_mode", false);
            final boolean sustainedPerf = SystemProperties.getBoolean(SUSTAINED_PERF_PROP, false);

            try {
                if (connected || sustainedPerf) {
                    mPerfMgr.setMode(Mode.LOW_POWER, false);
                    if (perfMode)
                        mPerfMgr.setMode(Mode.SUSTAINED_PERFORMANCE, true);
                    else
                        mPerfMgr.setMode(Mode.SUSTAINED_PERFORMANCE, false);
                } else {
                    mPerfMgr.setMode(Mode.SUSTAINED_PERFORMANCE, false);
                    if (perfMode)
                        mPerfMgr.setMode(Mode.LOW_POWER, false);
                    else
                        mPerfMgr.setMode(Mode.LOW_POWER, true);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Failed to set power profiles");
            }
        }

        public void init() {
            final IntentFilter filter = new IntentFilter();

            filter.addAction(WindowManagerPolicyConstants.ACTION_HDMI_PLUGGED);
            filter.addAction(Intent.ACTION_SCREEN_ON);
            filter.addAction(Intent.ACTION_USER_PRESENT);
            filter.addAction(DisplayUtils.POWER_UPDATE_INTENT);

            registerReceiver(this, filter);
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            SharedPreferences sharedPrefs = context.getSharedPreferences(
                    "org.lineageos.settings.device_preferences", Context.MODE_PRIVATE);
            final String action = intent.getAction();
            final boolean connected = intent.getBooleanExtra(
                    WindowManagerPolicyConstants.EXTRA_HDMI_PLUGGED_STATE, false);

            switch (action) {
                case WindowManagerPolicyConstants.ACTION_HDMI_PLUGGED:
                    mExternalDisplayConnected = connected;
                    updatePowerState(context, mExternalDisplayConnected);

                case Intent.ACTION_SCREEN_ON:
                    Log.i(TAG, "Screen on");

                    DisplayUtils.setInternalDisplayState(!(mExternalDisplayConnected &&
                            sharedPrefs.getBoolean("disable_internal_on_external_connected",
                                    false)));

                    // Unlock device automatically if docked
                    try {
                        if (mExternalDisplayConnected) {
                            mWindowManager.dismissKeyguard(null, null);
                        }
                    } catch (Exception ex) {
                        Log.w(TAG, "Failed to dismiss keyguard");
                    }

                    break;

                case DisplayUtils.POWER_UPDATE_INTENT:
                case Intent.ACTION_USER_PRESENT:
                    updatePowerState(context, mExternalDisplayConnected);
                    break;
                default:
                    break;
            }
        }
    }
}
