package com.example.myapplication.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.models.HocLieu;

import java.util.List;

public class HocLieuAdapter extends BaseAdapter {
    private final Context context;
    private final List<HocLieu> listHocLieu;
    private final String currentUserId;
    private final String currentUserRole;
    private final OnHocLieuActionListener listener;

    public interface OnHocLieuActionListener {
        void onSuaClick(HocLieu hocLieu);
        void onXoaClick(HocLieu hocLieu);
        void onYeuThichClick(HocLieu hocLieu);
    }

    public HocLieuAdapter(Context context, List<HocLieu> listHocLieu,
                          String currentUserId, String currentUserRole,
                          OnHocLieuActionListener listener) {
        this.context = context;
        this.listHocLieu = listHocLieu;
        this.currentUserId = currentUserId;
        this.currentUserRole = currentUserRole;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return listHocLieu != null ? listHocLieu.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return listHocLieu.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_hoc_lieu, parent, false);
            holder = new ViewHolder();
            holder.iconLoaiHocLieu = convertView.findViewById(R.id.iconloaihoclieu);
            holder.tieuDeHocLieu = convertView.findViewById(R.id.tieudehoclieu);
            holder.nhanLoai = convertView.findViewById(R.id.nhanloai);
            holder.ngayTao = convertView.findViewById(R.id.ngaytao);
            holder.thoiLuong = convertView.findViewById(R.id.thoiluong);
            holder.diemDanhGia = convertView.findViewById(R.id.diemdanhgia);
            holder.nutYeuThich = convertView.findViewById(R.id.nutyeuthich);
            holder.khungHanhDongAdmin = convertView.findViewById(R.id.khunghanhdongadmin);
            holder.nutSuaHocLieu = convertView.findViewById(R.id.nutsuahoclieu);
            holder.nutXoaHocLieu = convertView.findViewById(R.id.nutxoahoclieu);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        HocLieu hl = listHocLieu.get(position);

        holder.tieuDeHocLieu.setText(hl.getTen());
        holder.nhanLoai.setText(hl.getTheLoai());
        holder.ngayTao.setText(hl.getNgayTao());
        holder.thoiLuong.setText("· " + hl.getThoiLuong());
        holder.diemDanhGia.setText(String.valueOf(hl.getDiemDanhGia()));

        // Yêu thích
        holder.nutYeuThich.setAlpha(hl.isYeuThich() ? 1.0f : 0.35f);
        holder.nutYeuThich.setOnClickListener(v -> {
            if ("GUEST".equals(currentUserRole)) {
                Toast.makeText(context, "Vui lòng đăng nhập để lưu học liệu yêu thích!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (listener != null) listener.onYeuThichClick(hl);
        });

        // Phân quyền hiển thị nút Sửa / Xóa
        boolean isAdmin = "ADMIN".equals(currentUserRole);
        boolean isOwner = currentUserId != null && !currentUserId.isEmpty()
                && currentUserId.equals(hl.getNguoiTaoId());

        holder.khungHanhDongAdmin.setVisibility((isAdmin || isOwner) ? View.VISIBLE : View.GONE);

        holder.nutSuaHocLieu.setOnClickListener(v -> {
            if (listener != null) listener.onSuaClick(hl);
        });

        holder.nutXoaHocLieu.setOnClickListener(v -> {
            if (listener != null) listener.onXoaClick(hl);
        });

        return convertView;
    }

    static class ViewHolder {
        ImageView iconLoaiHocLieu;
        TextView tieuDeHocLieu, nhanLoai, ngayTao, thoiLuong, diemDanhGia;
        ImageButton nutYeuThich, nutSuaHocLieu, nutXoaHocLieu;
        LinearLayout khungHanhDongAdmin;
    }
}
