package com.example.da.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.da.CartHolder;
import com.example.da.R;
import com.example.da.model.CartItem;
import com.example.da.model.MonAn;

import java.util.List;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartVH> {

    private final Context context;
    private final List<CartItem> list;
    private final Map<Integer, CartItem> cartMap; // tham chiếu map gốc
    public CartAdapter(Context context, List<CartItem> list) {
        this.context = context;
        this.list = list;
        this.cartMap = CartHolder.getCartMap();
    }
    @NonNull
    @Override
    public CartVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_cart, parent, false);
        return new CartVH(v);
    }
    @Override
    public void onBindViewHolder(@NonNull CartVH holder, int position) {
        CartItem c = list.get(position);
        MonAn mon = c.getMon();

        holder.txtTenMon.setText(mon.getTen_mon());
        holder.txtSoLuong.setText("x" + c.getQuantity());
        holder.txtThanhTien.setText( String.format("%,.0f đ", c.getTotalPrice()) );
        // Ảnh món
        if (mon.getDuong_dan_anh() != null && !mon.getDuong_dan_anh().isEmpty()) {
            String url = "http://10.0.2.2:3001" + mon.getDuong_dan_anh();
            Glide.with(context).load(url).into(holder.imgMon);
        } else {
            holder.imgMon.setImageResource(R.mipmap.ic_launcher_round);
        }

        // Ghi chú nếu có
        String note = c.getNote();
        if (!TextUtils.isEmpty(note)) {
            holder.txtNote.setVisibility(View.VISIBLE);
            holder.txtNote.setText(note);
        } else {
            holder.txtNote.setVisibility(View.GONE);
        }

        // Nút ghi chú
        holder.btnNote.setOnClickListener(v -> {
            final EditText input = new EditText(context);
            input.setHint("Nhập ghi chú cho món này");
            if (!TextUtils.isEmpty(c.getNote())) {
                input.setText(c.getNote());
                input.setSelection(c.getNote().length());
            }
            new AlertDialog.Builder(context)
                    .setTitle("Ghi chú: " + mon.getTen_mon())
                    .setView(input)
                    .setPositiveButton("Lưu", (dialog, which) -> {
                        String newNote = input.getText().toString().trim();
                        c.setNote(newNote.isEmpty() ? null : newNote);

                        if (cartMap != null) {
                            cartMap.put(mon.getMa_mon(), c);
                        }

                        notifyItemChanged(holder.getBindingAdapterPosition());
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
        // Nút xoá
        holder.btnRemove.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;
            if (cartMap != null) {
                cartMap.remove(mon.getMa_mon());
            }
            list.remove(adapterPos);
            notifyItemRemoved(adapterPos);
        });
    }
    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class CartVH extends RecyclerView.ViewHolder {
        TextView txtTenMon, txtSoLuong, txtThanhTien, txtNote;
        ImageButton btnNote, btnRemove;
        ImageView imgMon;
        public CartVH(@NonNull View itemView) {
            super(itemView);
            imgMon = itemView.findViewById(R.id.imgMonCart);
            txtTenMon = itemView.findViewById(R.id.txtTenMonCart);
            txtSoLuong = itemView.findViewById(R.id.txtSoLuongCart);
            txtThanhTien = itemView.findViewById(R.id.txtThanhTienCart);
            txtNote = itemView.findViewById(R.id.txtNoteCart);
            btnNote = itemView.findViewById(R.id.btnNoteCart);
            btnRemove = itemView.findViewById(R.id.btnRemoveCart);
        }
    }
}
