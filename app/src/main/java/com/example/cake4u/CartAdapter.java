package com.example.cake4u;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import com.bumptech.glide.Glide; // Import thư viện Glide
import java.util.ArrayList;

public class CartAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<CartItem> cartList;

    // Interface để giao tiếp với CartActivity
    private OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onTotalChange();       // Gọi khi tích vào CheckBox (để tính tiền)
        void onDelete(int cartId);  // Gọi khi bấm nút Xóa
    }

    public CartAdapter(Context context, ArrayList<CartItem> cartList, OnCartChangeListener listener) {
        this.context = context;
        this.cartList = cartList;
        this.listener = listener;
    }

    @Override
    public int getCount() { return cartList.size(); }

    @Override
    public Object getItem(int position) { return cartList.get(position); }

    @Override
    public long getItemId(int position) { return cartList.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        }

        CartItem item = cartList.get(position);

        // Ánh xạ các View
        CheckBox cbSelect = convertView.findViewById(R.id.cbSelect);
        ImageView imgThumb = convertView.findViewById(R.id.imgCartThumb);
        TextView tvName = convertView.findViewById(R.id.tvCartName);
        TextView tvPrice = convertView.findViewById(R.id.tvCartPrice);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDeleteCartItem);

        // Hiển thị thông tin
        tvName.setText(item.getName());
        double totalItemPrice = item.getPrice() * item.getQuantity();
        tvPrice.setText("SL: " + item.getQuantity() + " x " + String.format("%,.0f", item.getPrice()) +
                "\n= " + String.format("%,.0f VND", totalItemPrice));

        // --- XỬ LÝ HIỂN THỊ ẢNH BẰNG GLIDE (MỚI) ---
        // Glide tự động xử lý cả đường dẫn File và Resource, không cần check if/else thủ công
        String imgUri = item.getImageUri();

        Glide.with(context)
                .load(imgUri)
                .placeholder(R.mipmap.ic_launcher) // Ảnh chờ
                .error(R.mipmap.ic_launcher)       // Ảnh lỗi
                .centerCrop()
                .into(imgThumb);

        // --- 1. XỬ LÝ CHECKBOX (CHỌN MUA) ---
        cbSelect.setOnCheckedChangeListener(null); // Gỡ listener cũ
        cbSelect.setChecked(item.isSelected());

        cbSelect.setOnClickListener(v -> {
            item.setSelected(cbSelect.isChecked()); // Cập nhật model
            if (listener != null) {
                listener.onTotalChange(); // Báo tính lại tiền
            }
        });

        // --- 2. XỬ LÝ NÚT XÓA (DELETE) ---
        btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(item.getId()); // Báo xóa
            }
        });

        return convertView;
    }
}