package com.example.myapplication.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class LichOnTapBootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }

        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            return;
        }

        LichOnTapManager lichOnTapManager = new LichOnTapManager(context);
        lichOnTapManager.khoiPhucCacLichConHieuLuc();
    }
}