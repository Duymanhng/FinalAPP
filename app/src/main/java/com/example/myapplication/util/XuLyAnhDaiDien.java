package com.example.myapplication.util;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.myapplication.R;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public final class XuLyAnhDaiDien {

    public static final String AVATAR_DEFAULT = "preset:avatar";
    public static final String AVATAR_BEAR = "preset:avatar_bear";
    public static final String AVATAR_CAT = "preset:avatar_cat";
    public static final String AVATAR_DOG = "preset:avatar_dog";
    public static final String AVATAR_FOX = "preset:avatar_fox";
    public static final String AVATAR_PO = "preset:avatar_po";
    public static final String AVATAR_RABBIT = "preset:avatar_rabbit";
    public static final String AVATAR_ADMIN_NAM = "preset:avatar_admin_nam";
    public static final String AVATAR_ADMIN_NU = "preset:avatar_admin_nu";
    public static final String AVATAR_ADMIN_DOCTOR = "preset:avatar_admin_doctor";
    public static final String AVATAR_ADMIN_FARMER = "preset:avatar_admin_farmer";
    public static final String AVATAR_ADMIN_FIREMAN = "preset:avatar_admin_fireman";
    public static final String AVATAR_ADMIN_POLICE = "preset:avatar_admin_police";
    public static final String AVATAR_ADMIN_TEACHER = "preset:avatar_admin_teacher";
    public static final String AVATAR_ADMIN_WORKER = "preset:avatar_admin_worker";

    public static final String KEY_PREF_ANH_DAI_DIEN = "ANH_DAI_DIEN";

    private static final int KICH_THUOC_TOI_DA = 200;
    private static final int KICH_THUOC_AVATAR_HIEN_THI = 200;
    private static final LruCache<String, Bitmap> CACHE_DRAWABLE = new LruCache<String, Bitmap>(2 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value == null ? 0 : value.getByteCount();
        }
    };

    public static int layDrawableAvatarMacDinh(String value) {
        if (value == null) return 0;
        String key = value.trim();
        switch (key) {
            case AVATAR_DEFAULT:
            case "avatar":
                return R.drawable.avatar;
            case AVATAR_BEAR:
            case "avatar_bear":
                return R.drawable.avatar_bear;
            case AVATAR_CAT:
            case "avatar_cat":
                return R.drawable.avatar_cat;
            case AVATAR_DOG:
            case "avatar_dog":
                return R.drawable.avatar_dog;
            case AVATAR_FOX:
            case "avatar_fox":
                return R.drawable.avatar_fox;
            case AVATAR_PO:
            case "avatar_po":
                return R.drawable.avatar_po;
            case AVATAR_RABBIT:
            case "avatar_rabbit":
                return R.drawable.avatar_rabbit;
            case AVATAR_ADMIN_NAM:
            case "avatar_admin_nam":
                return R.drawable.avatar_admin_nam;
            case AVATAR_ADMIN_NU:
            case "avatar_admin_nu":
                return R.drawable.avatar_admin_nu;
            case AVATAR_ADMIN_DOCTOR:
            case "avatar_admin_doctor":
                return R.drawable.avatar_admin_doctor;
            case AVATAR_ADMIN_FARMER:
            case "avatar_admin_farmer":
                return R.drawable.avatar_admin_farmer;
            case AVATAR_ADMIN_FIREMAN:
            case "avatar_admin_fireman":
                return R.drawable.avatar_admin_fireman;
            case AVATAR_ADMIN_POLICE:
            case "avatar_admin_police":
                return R.drawable.avatar_admin_police;
            case AVATAR_ADMIN_TEACHER:
            case "avatar_admin_teacher":
                return R.drawable.avatar_admin_teacher;
            case AVATAR_ADMIN_WORKER:
            case "avatar_admin_worker":
                return R.drawable.avatar_admin_worker;
            default:
                return 0;
        }
    }

    public static String chuanHoaKeyAvatarMacDinh(String value) {
        if (value == null) return "";
        String key = value.trim();
        switch (key) {
            case AVATAR_DEFAULT:
            case "avatar":
                return AVATAR_DEFAULT;
            case AVATAR_BEAR:
            case "avatar_bear":
                return AVATAR_BEAR;
            case AVATAR_CAT:
            case "avatar_cat":
                return AVATAR_CAT;
            case AVATAR_DOG:
            case "avatar_dog":
                return AVATAR_DOG;
            case AVATAR_FOX:
            case "avatar_fox":
                return AVATAR_FOX;
            case AVATAR_PO:
            case "avatar_po":
                return AVATAR_PO;
            case AVATAR_RABBIT:
            case "avatar_rabbit":
                return AVATAR_RABBIT;
            case AVATAR_ADMIN_NAM:
            case "avatar_admin_nam":
                return AVATAR_ADMIN_NAM;
            case AVATAR_ADMIN_NU:
            case "avatar_admin_nu":
                return AVATAR_ADMIN_NU;
            case AVATAR_ADMIN_DOCTOR:
            case "avatar_admin_doctor":
                return AVATAR_ADMIN_DOCTOR;
            case AVATAR_ADMIN_FARMER:
            case "avatar_admin_farmer":
                return AVATAR_ADMIN_FARMER;
            case AVATAR_ADMIN_FIREMAN:
            case "avatar_admin_fireman":
                return AVATAR_ADMIN_FIREMAN;
            case AVATAR_ADMIN_POLICE:
            case "avatar_admin_police":
                return AVATAR_ADMIN_POLICE;
            case AVATAR_ADMIN_TEACHER:
            case "avatar_admin_teacher":
                return AVATAR_ADMIN_TEACHER;
            case AVATAR_ADMIN_WORKER:
            case "avatar_admin_worker":
                return AVATAR_ADMIN_WORKER;
            default:
                return "";
        }
    }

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

    public static Bitmap giaiMaDrawableThuNho(Resources res, int resId, int targetPx) {
        if (res == null || resId == 0) return null;
        int kichThuoc = Math.max(48, Math.min(targetPx, KICH_THUOC_TOI_DA));
        String cacheKey = resId + "_" + kichThuoc;
        Bitmap cached = CACHE_DRAWABLE.get(cacheKey);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeResource(res, resId, bounds);

            int sampleSize = 1;
            if (bounds.outWidth > kichThuoc || bounds.outHeight > kichThuoc) {
                int halfW = bounds.outWidth / 2;
                int halfH = bounds.outHeight / 2;
                while ((halfW / sampleSize) >= kichThuoc && (halfH / sampleSize) >= kichThuoc) {
                    sampleSize *= 2;
                }
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sampleSize;
            opts.inScaled = false;
            Bitmap decoded = BitmapFactory.decodeResource(res, resId, opts);
            if (decoded == null) return null;

            Bitmap result = decoded;
            int w = decoded.getWidth();
            int h = decoded.getHeight();
            if (w > kichThuoc || h > kichThuoc) {
                float tyLe = Math.min((float) kichThuoc / w, (float) kichThuoc / h);
                int wMoi = Math.max(1, Math.round(w * tyLe));
                int hMoi = Math.max(1, Math.round(h * tyLe));
                result = Bitmap.createScaledBitmap(decoded, wMoi, hMoi, true);
                if (result != decoded) {
                    decoded.recycle();
                }
            }
            CACHE_DRAWABLE.put(cacheKey, result);
            return result;
        } catch (OutOfMemoryError | Exception e) {
            return null;
        }
    }

    public static void hienThiAvatar(ImageView img, TextView tvChuCai, String avatarData) {
        int resId = layDrawableAvatarMacDinh(avatarData);
        if (resId != 0) {
            if (img != null) {
                Bitmap thumb = giaiMaDrawableThuNho(img.getResources(), resId, KICH_THUOC_AVATAR_HIEN_THI);
                if (thumb != null) {
                    img.setImageBitmap(thumb);
                } else {
                    img.setImageResource(resId);
                }
                img.setVisibility(View.VISIBLE);
            }
            if (tvChuCai != null) {
                tvChuCai.setVisibility(View.GONE);
            }
            return;
        }

        Bitmap bm = giaiMaBase64(avatarData);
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
