package com.example.myapplication.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.myapplication.R;
import com.example.myapplication.model.HocLieu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HocLieuAdapter extends BaseAdapter {

    public interface OnHocLieuActionListener {
        void onItemClick(HocLieu hocLieu, int position);
        void onToggleYeuThich(HocLieu hocLieu, int position);
        void onSuaClick(HocLieu hocLieu, int position);
        void onXoaClick(HocLieu hocLieu, int position);
    }

    private final Context context;
    private final LayoutInflater inflater;
    private final List<HocLieu> danhSachHocLieu;
    private boolean laQuanTri;
    private Set<String> dsIdCuaToi = new HashSet<>();
    private OnHocLieuActionListener listener;

    public HocLieuAdapter(
            Context context,
            List<HocLieu> danhSachHocLieu,
            boolean laQuanTri,
            OnHocLieuActionListener listener
    ) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.danhSachHocLieu = danhSachHocLieu != null ? danhSachHocLieu : new ArrayList<>();
        this.laQuanTri = laQuanTri;
        this.listener = listener;
    }

    public void setLaQuanTri(boolean laQuanTri) {
        this.laQuanTri = laQuanTri;
        notifyDataSetChanged();
    }

    public void setDsIdCuaToi(Set<String> dsIdCuaToi) {
        this.dsIdCuaToi = dsIdCuaToi != null ? new HashSet<>(dsIdCuaToi) : new HashSet<>();
        notifyDataSetChanged();
    }

    public void setOnHocLieuActionListener(OnHocLieuActionListener listener) {
        this.listener = listener;
    }

    public void capNhatDanhSach(List<HocLieu> danhSachMoi) {
        danhSachHocLieu.clear();
        if (danhSachMoi != null) {
            danhSachHocLieu.addAll(danhSachMoi);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return danhSachHocLieu.size();
    }

    @Override
    public HocLieu getItem(int position) {
        return danhSachHocLieu.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_hoc_lieu, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        HocLieu item = getItem(position);

        holder.tvTieuDe.setText(nonNull(item.getTieuDe(), "Học liệu chưa có tiêu đề"));
        holder.tvNgayDang.setText(nonNull(item.getNgayDang(), "--/--/----"));

        String thoiLuong = item.getThoiLuongHoacSoTrang();
        if (thoiLuong == null || thoiLuong.trim().isEmpty()) {
            holder.tvThoiLuong.setVisibility(View.GONE);
        } else {
            holder.tvThoiLuong.setVisibility(View.VISIBLE);
            holder.tvThoiLuong.setText("· " + thoiLuong.trim());
        }

        holder.tvDiemDanhGia.setText(String.format(Locale.US, "%.1f", item.getDiemDanhGia()));

        capNhatTheoTheLoai(holder, item.getTheLoai());
        capNhatTrangThaiYeuThich(holder, item.isYeuThich());

        // Ẩn/hiện nút Chỉnh sửa & Xóa theo phân quyền (Admin hoặc học liệu do chính học sinh tạo)
        boolean laCuaToi = item.getId() != null && dsIdCuaToi.contains(item.getId().trim());
        holder.khungHanhDongAdmin.setVisibility((laQuanTri || laCuaToi) ? View.VISIBLE : View.GONE);

        convertView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item, position);
            }
        });

        holder.btnYeuThich.setOnClickListener(v -> {
            if (listener != null) {
                listener.onToggleYeuThich(item, position);
            }
        });

        holder.btnSua.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSuaClick(item, position);
            }
        });

        holder.btnXoa.setOnClickListener(v -> {
            if (listener != null) {
                listener.onXoaClick(item, position);
            }
        });

        return convertView;
    }

    private void capNhatTheoTheLoai(ViewHolder holder, String theLoai) {
        String loaiChuan = theLoai == null ? "PDF" : theLoai.trim();
        String key = loaiChuan.toLowerCase(Locale.ROOT);

        int iconRes;
        int bannerRes;
        int accentColorRes;
        int softBgColorRes;

        if (key.contains("video")) {
            iconRes = R.drawable.ic_video;
            bannerRes = R.drawable.bg_hoc_lieu_banner_video;
            accentColorRes = R.color.rose;
            softBgColorRes = R.color.rose_soft;
        } else if (key.contains("slide") || key.contains("bài giảng") || key.contains("bai giang")) {
            iconRes = R.drawable.ic_slide;
            bannerRes = R.drawable.bg_hoc_lieu_banner_slide;
            accentColorRes = R.color.amber;
            softBgColorRes = R.color.amber_soft;
        } else if (key.contains("đề thi") || key.contains("de thi") || key.contains("quiz")) {
            iconRes = R.drawable.ic_quiz;
            bannerRes = R.drawable.bg_hoc_lieu_banner_quiz;
            accentColorRes = R.color.primary;
            softBgColorRes = R.color.primary_soft;
        } else if (key.contains("mã nguồn") || key.contains("ma nguon") || key.contains("code")) {
            iconRes = R.drawable.ic_code;
            bannerRes = R.drawable.bg_hoc_lieu_banner_code;
            accentColorRes = R.color.teal;
            softBgColorRes = R.color.teal_soft;
        } else {
            iconRes = R.drawable.ic_description;
            bannerRes = R.drawable.bg_hoc_lieu_banner_default;
            accentColorRes = R.color.primary;
            softBgColorRes = R.color.primary_soft;
        }

        int accentColor = ContextCompat.getColor(context, accentColorRes);
        int softBgColor = ContextCompat.getColor(context, softBgColorRes);

        if (holder.anhMinhHoa != null) {
            holder.anhMinhHoa.setImageResource(bannerRes);
        }

        holder.iconLoaiHocLieu.setImageResource(iconRes);
        ImageViewCompat.setImageTintList(holder.iconLoaiHocLieu, ColorStateList.valueOf(accentColor));
        holder.iconLoaiHocLieu.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.bg_card)));

        holder.tvNhanLoai.setText(loaiChuan);
        holder.tvNhanLoai.setTextColor(accentColor);
        holder.tvNhanLoai.setBackgroundTintList(ColorStateList.valueOf(softBgColor));
    }

    private void capNhatTrangThaiYeuThich(ViewHolder holder, boolean yeuThich) {
        if (yeuThich) {
            holder.btnYeuThich.setImageResource(R.drawable.ic_heart_filled);
            ImageViewCompat.setImageTintList(
                    holder.btnYeuThich,
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.rose))
            );
        } else {
            holder.btnYeuThich.setImageResource(R.drawable.ic_heart_outline);
            ImageViewCompat.setImageTintList(
                    holder.btnYeuThich,
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_secondary))
            );
        }
    }

    private static String nonNull(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    static class ViewHolder {
        final ImageView anhMinhHoa;
        final ImageView iconLoaiHocLieu;
        final TextView tvTieuDe;
        final TextView tvNhanLoai;
        final TextView tvNgayDang;
        final TextView tvThoiLuong;
        final TextView tvDiemDanhGia;
        final ImageButton btnYeuThich;
        final LinearLayout khungHanhDongAdmin;
        final ImageButton btnSua;
        final ImageButton btnXoa;

        ViewHolder(View itemView) {
            anhMinhHoa = itemView.findViewById(R.id.anhminhhoahoclieu);
            iconLoaiHocLieu = itemView.findViewById(R.id.iconloaihoclieu);
            tvTieuDe = itemView.findViewById(R.id.tieudehoclieu);
            tvNhanLoai = itemView.findViewById(R.id.nhanloai);
            tvNgayDang = itemView.findViewById(R.id.ngaytao);
            tvThoiLuong = itemView.findViewById(R.id.thoiluong);
            tvDiemDanhGia = itemView.findViewById(R.id.diemdanhgia);
            btnYeuThich = itemView.findViewById(R.id.nutyeuthich);
            khungHanhDongAdmin = itemView.findViewById(R.id.khunghanhdongadmin);
            btnSua = itemView.findViewById(R.id.nutsuahoclieu);
            btnXoa = itemView.findViewById(R.id.nutxoahoclieu);
        }
    }
}
