package com.example.cake4u;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide; // Import thư viện Glide
import java.util.ArrayList;

public class ProductAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<Product> productList;

    public ProductAdapter(Context context, ArrayList<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @Override
    public int getCount() {
        return productList.size();
    }

    @Override
    public Object getItem(int position) {
        return productList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return productList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        }

        Product product = productList.get(position);

        ImageView img = convertView.findViewById(R.id.imgProduct);
        TextView name = convertView.findViewById(R.id.tvProductName);
        TextView price = convertView.findViewById(R.id.tvProductPrice);

        name.setText(product.getName());
        price.setText(String.format("%,.0f VND", product.getPrice()));

        // --- SỬ DỤNG GLIDE ĐỂ LOAD ẢNH SIÊU MƯỢT ---
        String imgUriPath = product.getImageUri();

        Glide.with(context)
                .load(imgUriPath) // Glide tự động nhận diện đường dẫn File hoặc Resource
                .placeholder(R.mipmap.ic_launcher) // Hiển thị ảnh này trong khi đang tải
                .error(R.mipmap.ic_launcher)       // Hiển thị ảnh này nếu đường dẫn bị lỗi
                .centerCrop()                      // Cắt ảnh cho vừa khít khung (đẹp hơn)
                .into(img);                        // Đẩy ảnh vào ImageView

        return convertView;
    }
}