package com.example.myapplication.database;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapplication.model.HocLieu;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class DongBoFirebase {

    private static final String TAG = "DongBoFirebase";
    private static final String NODE_HOC_LIEU = "hoc_lieu";
    private static boolean daBatOffline = false;

    public static synchronized void batCheDoOffline() {
        if (daBatOffline) return;
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true);
        } catch (Exception e) {
            Log.w(TAG, "Khong the bat persistence: " + e.getMessage());
        }
        daBatOffline = true;
    }

    private static DatabaseReference layThamChieu() {
        batCheDoOffline();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(NODE_HOC_LIEU);
        ref.keepSynced(true);
        return ref;
    }

    public static void dayHocLieuLenMay(HocLieu hl) {
        if (hl == null || hl.getId() == null || hl.getId().trim().isEmpty()) return;
        layThamChieu()
                .child(hl.getId().trim())
                .setValue(hl)
                .addOnSuccessListener(unused -> Log.d(TAG, "Da day hoc lieu: " + hl.getId()))
                .addOnFailureListener(e -> Log.e(TAG, "Loi day hoc lieu: " + e.getMessage()));
    }

    public static void xoaHocLieuTrenMay(String id) {
        if (id == null || id.trim().isEmpty()) return;
        layThamChieu()
                .child(id.trim())
                .removeValue()
                .addOnSuccessListener(unused -> Log.d(TAG, "Da xoa hoc lieu: " + id))
                .addOnFailureListener(e -> Log.e(TAG, "Loi xoa hoc lieu: " + e.getMessage()));
    }

    public static void dongBoDuLieuVeMay(Context context, Runnable khiHoanTat) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        DatabaseHelper db = DatabaseHelper.getInstance(appContext);
        DatabaseReference ref = layThamChieu();

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    List<HocLieu> dsLocal = db.layTatCaHocLieu();
                    for (HocLieu hl : dsLocal) {
                        dayHocLieuLenMay(hl);
                    }
                    Log.d(TAG, "Da day " + dsLocal.size() + " hoc lieu mau len Firebase");
                } else {
                    int dem = 0;
                    for (DataSnapshot child : snapshot.getChildren()) {
                        HocLieu hl = child.getValue(HocLieu.class);
                        if (hl != null && hl.getId() != null && !hl.getId().trim().isEmpty()) {
                            db.themHocLieu(hl);
                            dem++;
                        }
                    }
                    Log.d(TAG, "Da dong bo " + dem + " hoc lieu tu Firebase ve SQLite");
                }
                if (khiHoanTat != null) {
                    khiHoanTat.run();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo Firebase: " + error.getMessage());
                if (khiHoanTat != null) {
                    khiHoanTat.run();
                }
            }
        });
    }
}
