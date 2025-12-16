package com.example.da;

import android.content.Context;
import android.os.Build;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.da.model.CartItem;
import com.example.da.model.DonMonItem;
import com.example.da.model.DonMonWithItems;

import java.util.ArrayList;
import java.util.List;

public class CartPreviewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_OLD_ORDER_HEADER = 0;
    private static final int TYPE_OLD_ORDER_ITEM   = 1;
    private static final int TYPE_NEW_ORDER_ITEM   = 3;

    public interface OnOldOrderActionListener {
        void onCancelOrder(int maDon);
        void onCancelOrderItem(int maDon, int maMon);
    }

    private final Context context;
    private final OnOldOrderActionListener listener;
    private final List<Row> rows = new ArrayList<>();

    public CartPreviewAdapter(Context context, OnOldOrderActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private String formatTime(String raw) {
        if (raw == null || raw.isEmpty()) return "";

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return raw;
        }

        try {
            java.time.OffsetDateTime odt = java.time.OffsetDateTime.parse(raw);
            java.time.ZonedDateTime zdt =
                    odt.atZoneSameInstant(java.time.ZoneId.systemDefault());

            java.time.format.DateTimeFormatter fmt =
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

            return zdt.format(fmt);

        } catch (Exception e) {
            try {
                String s = raw.replace(" ", "T");
                java.time.LocalDateTime dt = java.time.LocalDateTime.parse(s);

                java.time.format.DateTimeFormatter fmt =
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

                return dt.format(fmt);
            } catch (Exception ex2) {
                return raw;
            }
        }
    }

    // Gọi mỗi khi dữ liệu thay đổi
    public void setData(List<DonMonWithItems> oldOrders, List<CartItem> newItems) {
        rows.clear();

        if (newItems != null && !newItems.isEmpty()) {
            for (CartItem c : newItems) {
                rows.add(Row.newItem(c));
            }
        }

        if (oldOrders != null && !oldOrders.isEmpty()) {
            // duyệt NGƯỢC: đơn mới nhất nằm TRÊN
            for (int i = oldOrders.size() - 1; i >= 0; i--) {
                DonMonWithItems order = oldOrders.get(i);
                int maDon = order.getMa_don();

                double total = 0;
                if (order.getItems() != null) {
                    for (DonMonItem it : order.getItems()) {
                        total += it.getSo_luong() * it.getGia();
                    }
                }
                String time = order.getThoi_gian();

                rows.add(Row.oldHeader(maDon, time, total));

                if (order.getItems() != null) {
                    for (DonMonItem it : order.getItems()) {
                        rows.add(Row.oldItem(maDon, it));
                    }
                }
            }
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        LayoutInflater inflater = LayoutInflater.from(context);

        if (viewType == TYPE_OLD_ORDER_HEADER) {
            View v = inflater.inflate(R.layout.item_cart_preview_header, parent, false);
            return new HeaderVH(v);
        } else if (viewType == TYPE_OLD_ORDER_ITEM) {
            View v = inflater.inflate(R.layout.item_cart_preview_old_item, parent, false);
            return new OldItemVH(v);
        } else { // TYPE_NEW_ORDER_ITEM
            View v = inflater.inflate(R.layout.item_cart_preview_new_item, parent, false);
            return new NewItemVH(v);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder,
            int position
    ) {
        Row row = rows.get(position);
        switch (row.type) {
            case TYPE_OLD_ORDER_HEADER: {
                HeaderVH vh = (HeaderVH) holder;
                String displayTime = formatTime(row.timeLabel);
                vh.txtTitle.setText(displayTime);

                // 🔹 Nhấn giữ header để HUỶ TOÀN BỘ ĐƠN
                vh.itemView.setOnLongClickListener(v -> {
                    if (listener == null) return false;

                    new AlertDialog.Builder(context)
                            .setTitle("Hoàn đơn")
                            .setMessage(
                                    "Bạn có chắc muốn hoàn toàn bộ đơn này?\n\n"
                            )
                            .setPositiveButton("Hoàn đơn", (d, which) -> {
                                listener.onCancelOrder(row.maDon);
                            })
                            .setNegativeButton("Đóng", null)
                            .show();
                    return true;
                });
                break;
            }

            case TYPE_OLD_ORDER_ITEM: {
                OldItemVH vh = (OldItemVH) holder;
                DonMonItem it = row.oldItem;
                vh.txtLine.setText(
                        it.getTen_mon() + " x" + it.getSo_luong() +
                                " - " + String.format("%,.0f đ", it.getSo_luong() * it.getGia())
                );

                vh.itemView.setOnLongClickListener(v -> {
                    if (listener == null) return false;

                    new AlertDialog.Builder(context)
                            .setTitle("Hoàn món trong đơn")
                            .setMessage(
                                    "Bạn có chắc muốn hoàn món \"" + it.getTen_mon() )
                            .setPositiveButton("Hoàn món", (d, which) -> {
                                listener.onCancelOrderItem(row.maDon, it.getMa_mon());
                            })
                            .setNegativeButton("Đóng", null)
                            .show();
                    return true;
                });
                break;
            }
            case TYPE_NEW_ORDER_ITEM: {
                NewItemVH vh = (NewItemVH) holder;
                CartItem c = row.newItem;
                vh.txtLine.setText(
                        c.getMon().getTen_mon() + " x" + c.getQuantity() +
                                " - " + String.format("%,.0f đ", c.getTotalPrice())
                );
                vh.itemView.setOnLongClickListener(v -> {
                    Toast.makeText(context,
                            "Món đang chọn, hãy sửa/xoá trực tiếp trong danh sách bên trên.",
                            Toast.LENGTH_SHORT).show();
                    return true;
                });
                break;
            }
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    private static class Row {
        int type;

        int maDon;

        String timeLabel;
        double total;

        DonMonItem oldItem;

        CartItem newItem;

        static Row oldHeader(int maDon, String time, double total) {
            Row r = new Row();
            r.type = TYPE_OLD_ORDER_HEADER;
            r.maDon = maDon;
            r.timeLabel = time;
            r.total = total;
            return r;
        }

        static Row oldItem(int maDon, DonMonItem item) {
            Row r = new Row();
            r.type = TYPE_OLD_ORDER_ITEM;
            r.maDon = maDon;
            r.oldItem = item;
            return r;
        }

        static Row newItem(CartItem item) {
            Row r = new Row();
            r.type = TYPE_NEW_ORDER_ITEM;
            r.newItem = item;
            return r;
        }
    }

    // ===== ViewHolder =====

    static class HeaderVH extends RecyclerView.ViewHolder {
        TextView txtTitle;
        HeaderVH(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtHeader);
            txtTitle.setGravity(Gravity.CENTER_HORIZONTAL);
            txtTitle.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        }
    }

    static class OldItemVH extends RecyclerView.ViewHolder {
        TextView txtLine;
        OldItemVH(@NonNull View itemView) {
            super(itemView);
            txtLine = itemView.findViewById(R.id.txtLineOld);
        }
    }

    static class NewItemVH extends RecyclerView.ViewHolder {
        TextView txtLine;
        NewItemVH(@NonNull View itemView) {
            super(itemView);
            txtLine = itemView.findViewById(R.id.txtLineNew);
        }
    }
}
