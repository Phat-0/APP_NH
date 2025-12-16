package com.example.da;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.da.Adapter.CartAdapter;
import com.example.da.Api.ApiClient;
import com.example.da.Api.ApiService;
import com.example.da.model.CartItem;
import com.example.da.model.MonAn;
import com.example.da.model.OrderDetailItem;
import com.example.da.model.OrderDetailsBulkRequest;
import com.example.da.model.OrderRequest;
import com.example.da.model.DonMonResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView txtCartTotal;
    private EditText edtGhiChu;
    private Button btnSendOrder;

    private Map<Integer, CartItem> cartMap;
    private int soBan;
    private double totalPrice = 0;

    private SessionManager sessionManager;
    private CartAdapter cartAdapter;   // 🔹 giữ adapter để đăng ký observer

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        sessionManager = new SessionManager(this);

        recyclerCart = findViewById(R.id.recyclerCart);
        txtCartTotal = findViewById(R.id.txtCartTotal);
        edtGhiChu = findViewById(R.id.edtGhiChu);
        btnSendOrder = findViewById(R.id.btnSendOrder);

        cartMap = CartHolder.getCartMap();
        if (cartMap == null || cartMap.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng rỗng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        soBan = sessionManager.getSoBan();
        if (soBan <= 0) {
            Toast.makeText(this, "Thiết bị chưa được gán bàn, vui lòng cấu hình lại", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        List<CartItem> items = new ArrayList<>(cartMap.values());
        recyclerCart.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this, items);
        recyclerCart.setAdapter(cartAdapter);

        // 🔹 mỗi lần adapter thay đổi (xoá / thêm / sửa) -> cập nhật lại tổng tiền
        cartAdapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                updateTotalFromCartHolder();
            }

            @Override
            public void onItemRangeRemoved(int positionStart, int itemCount) {
                updateTotalFromCartHolder();
            }

            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                updateTotalFromCartHolder();
            }
        });

        // Gọi 1 lần lúc đầu
        updateTotalFromCartHolder();

        btnSendOrder.setOnClickListener(v -> sendOrder());
    }

    private void updateTotalFromCartHolder() {
        totalPrice = 0;
        Map<Integer, CartItem> map = CartHolder.getCartMap();
        if (map != null) {
            for (CartItem c : map.values()) {
                totalPrice += c.getTotalPrice();
            }
        }
        txtCartTotal.setText(
                "Bàn " + soBan + " - Tổng: " + String.format("%,.0f đ", totalPrice)
        );
    }

    private void sendOrder() {
        cartMap = CartHolder.getCartMap();
        if (cartMap == null || cartMap.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng rỗng", Toast.LENGTH_SHORT).show();
            return;
        }

        String taiKhoan = null;
        String tenNguoiDat = "Bàn " + soBan;


        String ghiChu = edtGhiChu.getText().toString().trim();

        String thoiGian = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        OrderRequest orderReq = new OrderRequest(
                taiKhoan,                         // tai_khoan
                null,                             // ma_dat
                soBan,                            // so_ban
                "taicho",                         // loai
                tenNguoiDat,                              // ten_nguoi_dat
                thoiGian,
                "confirmed"                       // trạng thái đơn tại chỗ
        );

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.createOrder(orderReq).enqueue(new Callback<DonMonResponse>() {
            @Override
            public void onResponse(Call<DonMonResponse> call, Response<DonMonResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int maDon = response.body().ma_don;
                    sendOrderDetails(maDon, ghiChu);
                } else {
                    Toast.makeText(CartActivity.this,
                            "Lỗi tạo đơn: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DonMonResponse> call, Throwable t) {
                Toast.makeText(CartActivity.this,
                        "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendOrderDetails(int maDon, String ghiChuChung) {
        ApiService api = ApiClient.getClient().create(ApiService.class);

        List<OrderDetailItem> list = new ArrayList<>();
        boolean hasGlobalNote = ghiChuChung != null && !ghiChuChung.trim().isEmpty();

        for (CartItem c : cartMap.values()) {
            MonAn m = c.getMon();
            int soLuong = c.getQuantity();
            double gia = m.getGia();

            // Ưu tiên ghi chú riêng cho món (CartItem.note), không có thì dùng ghi chú chung
            String noteItem = null;
            if (c.getNote() != null && !c.getNote().trim().isEmpty()) {
                noteItem = c.getNote().trim();
            } else if (hasGlobalNote) {
                noteItem = ghiChuChung.trim();
            }

            list.add(new OrderDetailItem(
                    m.getMa_mon(),
                    soLuong,
                    gia,
                    noteItem     // có thể null
            ));
        }

        OrderDetailsBulkRequest body = new OrderDetailsBulkRequest(maDon, list);
        api.createOrderDetails(body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(CartActivity.this,
                            "Gửi đơn thành công!", Toast.LENGTH_LONG).show();
                    CartHolder.clear();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(CartActivity.this,
                            "Lỗi gửi chi tiết đơn", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(CartActivity.this,
                        "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
