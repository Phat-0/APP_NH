package com.example.da.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.PopupWindow;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.da.R;
import com.example.da.model.CartItem;
import com.example.da.model.DonMonItem;
import com.example.da.model.DonMonWithItems;
import com.example.da.model.MonAn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuVH> {

    public interface OnCartChangeListener {
        void onCartChanged(Map<Integer, CartItem> cartMap);
    }
    private final Context context;
    private final List<MonAn> list;
    private final Map<Integer, CartItem> cartMap = new HashMap<>();
    private final OnCartChangeListener listener;
    public MenuAdapter(Context context, List<MonAn> list, OnCartChangeListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }
    @NonNull
    @Override
    public MenuVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_mon_an, parent, false);
        return new MenuVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuVH holder, int position) {
        MonAn mon = list.get(position);

        holder.txtTenMon.setText(mon.getTen_mon());
        holder.txtGia.setText(String.format("%,.0f đ", mon.getGia()));
        holder.txtMoTa.setText(mon.getMo_ta() != null ? mon.getMo_ta() : "");
        String imageUrl = null;
        if (mon.getDuong_dan_anh() != null && !mon.getDuong_dan_anh().isEmpty()) {
            imageUrl = "http://10.0.2.2:3001" + mon.getDuong_dan_anh();
            Glide.with(context).load(imageUrl).into(holder.imgMon);
        } else {
            holder.imgMon.setImageResource(R.mipmap.ic_launcher_round);
        }
        CartItem item = cartMap.get(mon.getMa_mon());
        int currentQty = item != null ? item.getQuantity() : 0;
        holder.txtQuantity.setText(String.valueOf(currentQty));

        holder.btnPlus.setOnClickListener(v -> {
            CartItem c = cartMap.get(mon.getMa_mon());
            if (c == null) {
                c = new CartItem(mon, 1);
            } else {
                c.setQuantity(c.getQuantity() + 1);
            }
            cartMap.put(mon.getMa_mon(), c);
            notifyItemChanged(holder.getBindingAdapterPosition());
            if (listener != null) listener.onCartChanged(cartMap);
        });

        holder.btnMinus.setOnClickListener(v -> {
            CartItem c = cartMap.get(mon.getMa_mon());
            if (c == null) return;

            int newQty = c.getQuantity() - 1;
            if (newQty <= 0) {
                cartMap.remove(mon.getMa_mon());
            } else {
                c.setQuantity(newQty);
                cartMap.put(mon.getMa_mon(), c);
            }
            notifyItemChanged(holder.getBindingAdapterPosition());
            if (listener != null) listener.onCartChanged(cartMap);
        });

        final String finalImageUrl = imageUrl;
        holder.imgMon.setOnClickListener(v -> {
            if (finalImageUrl != null) {
                openImagePopup(holder.imgMon, finalImageUrl);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public Map<Integer, CartItem> getCartMap() {
        return cartMap;
    }
    public void clearCart() {
        cartMap.clear();
        notifyDataSetChanged();
    }

    static class MenuVH extends RecyclerView.ViewHolder {
        ImageView imgMon;
        TextView txtTenMon, txtGia, txtMoTa, txtQuantity;
        Button btnPlus, btnMinus;
        public MenuVH(@NonNull View itemView) {
            super(itemView);
            imgMon = itemView.findViewById(R.id.imgMon);
            txtTenMon = itemView.findViewById(R.id.txtTenMon);
            txtGia = itemView.findViewById(R.id.txtGia);
            txtMoTa = itemView.findViewById(R.id.txtMoTa);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
    private void openImagePopup(View anchor, String url) {
        View popupView = LayoutInflater.from(context)
                .inflate(R.layout.popup_image, null);
        ImageView img = popupView.findViewById(R.id.imgFull);

        Glide.with(context)
                .load(url)
                .into(img);

        final PopupWindow popupWindow = new PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );

        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);
        int anchorX = loc[0];
        int anchorY = loc[1];

        popupWindow.showAtLocation(
                anchor,
                Gravity.TOP | Gravity.START,
                anchorX,
                anchorY - 20
        );

        popupView.setOnClickListener(v -> popupWindow.dismiss());
    }
}
