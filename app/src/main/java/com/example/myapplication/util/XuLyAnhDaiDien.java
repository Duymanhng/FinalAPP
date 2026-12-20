package com.example.myapplication.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.myapplication.R;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public final class XuLyAnhDaiDien {

    private static final int KICH_THUOC_TOI_DA = 200;

    public static String chuyenUriSangBase64(Context context, Uri uri) {
        if (context == null || uri == null) return "";
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            if (is == null) return "";
            Bitmap goc = BitmapFactory.decodeStream(is);
            if (goc == null) return "";
            Bitmap nho = thuNhoBitmap(goc);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            nho.compress(Bitmap.CompressFormat.JPEG, 70, out);
            if (nho != goc) nho.recycle();
            goc.recycle();
            return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private static Bitmap thuNhoBitmap(Bitmap goc) {
        int w = goc.getWidth();
        int h = goc.getHeight();
        if (w <= KICH_THUOC_TOI_DA && h <= KICH_THUOC_TOI_DA) return goc;
        float tyLe = Math.min((float) KICH_THUOC_TOI_DA / w, (float) KICH_THUOC_TOI_DA / h);
        int wMoi = Math.max(1, Math.round(w * tyLe));
        int hMoi = Math.max(1, Math.round(h * tyLe));
        return Bitmap.createScaledBitmap(goc, wMoi, hMoi, true);
    }

    public static Bitmap giaiMaBase64(String base64) {
        if (base64 == null || base64.trim().isEmpty()) return null;
        try {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }

    public static void hienThiAvatar(ImageView img, TextView tvChuCai, String base64) {
        Bitmap bm = giaiMaBase64(base64);
        if (bm != null) {
            if (img != null) {
                img.setImageBitmap(bm);
                img.setVisibility(View.VISIBLE);
            }
            if (tvChuCai != null) {
                tvChuCai.setVisibility(View.GONE);
            }
        } else {
            if (img != null) {
                img.setImageResource(R.drawable.avatar);
                img.setVisibility(View.VISIBLE);
            }
            if (tvChuCai != null) {
                tvChuCai.setVisibility(View.GONE);
            }
        }
    }
}
