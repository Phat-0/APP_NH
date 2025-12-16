package com.example.da;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.da.Adapter.MenuAdapter;
import com.example.da.Api.ApiClient;
import com.example.da.Api.ApiService;
import com.example.da.model.BanDat;
import com.example.da.model.CartItem;
import com.example.da.model.CheckoutRequest;
import com.example.da.model.CloseTableRequest;
import com.example.da.model.DonMonItem;
import com.example.da.model.DonMonResponse;
import com.example.da.model.DonMonWithItems;
import com.example.da.model.MonAn;
import com.example.da.model.NguoiDung;
import com.example.da.model.OrderDetailItem;
import com.example.da.model.OrderDetailsBulkRequest;
import com.example.da.model.OrderRequest;
import com.example.da.model.SdtRequest;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity
        implements MenuAdapter.OnCartChangeListener,
        CartPreviewAdapter.OnOldOrderActionListener {

    private static final String SECRET_PIN = "1234";
    private static final String PIN_CLOSE_TABLE = "8888";

    // HẰNG SỐ VIETQR ĐỘNG
    private static final String VIETQR_BIN = "970422";
    private static final String VIETQR_ACCOUNT_NO = "0123456789";
    private static final String VIETQR_ACCOUNT_NAME = "NHA HANG ABC";
    private static final String VIETQR_IMAGE_API = "https://img.vietqr.io/image/";


    // UI
    private RecyclerView recyclerMenu;
    private RecyclerView recyclerSelected;
    private TextView txtCartTotalBottom;
    private Button btnGoToCart;
    private Button btnCheckout;
    private View hiddenAdminArea;

    private ImageButton btnUserAvatar;
    private TextView txtBookingNotification;

    private MenuAdapter menuAdapter;
    private CartPreviewAdapter cartAdapter;

    private ArrayList<MonAn> menuList = new ArrayList<>();
    private ArrayList<CartItem> selectedList = new ArrayList<>();
    private ArrayList<DonMonWithItems> oldOrders = new ArrayList<>();

    private SessionManager sessionManager;
    private int soBan;

    private Map<Integer, CartItem> currentCartMap;

    private double totalAllAmount = 0d;

    // STATE
    private NguoiDung currentUser = null;
    private BanDat nearestBooking = null;
    private int currentOrderMaDon = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isConfigured() || sessionManager.getSoBan() <= 0) {
            Intent i = new Intent(this, TableConfigActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return;
        }

        soBan = sessionManager.getSoBan();

        setContentView(R.layout.activity_main);

        // Khởi tạo các View
        recyclerMenu = findViewById(R.id.recyclerMenu);
        recyclerSelected = findViewById(R.id.recyclerSelected);
        txtCartTotalBottom = findViewById(R.id.txtCartTotalBottom);
        btnGoToCart = findViewById(R.id.btnGoToCart);
        btnCheckout = findViewById(R.id.btnCheckout);
        hiddenAdminArea = findViewById(R.id.hiddenAdminArea);
        btnUserAvatar = findViewById(R.id.btnUserAvatar);
        txtBookingNotification = findViewById(R.id.txtBookingNotification);

        // Cấu hình RecyclerView (Dùng HORIZONTAL cho menu món ăn để hiện đủ món)
        recyclerMenu.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        menuAdapter = new MenuAdapter(this, menuList, this);
        recyclerMenu.setAdapter(menuAdapter);

        recyclerSelected.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartPreviewAdapter(this, this);
        recyclerSelected.setAdapter(cartAdapter);


        // 1. Logic Avatar/Đăng nhập
        checkUserLogin();
        btnUserAvatar.setOnClickListener(v -> {
            if (currentUser == null) {
                showPhoneInputDialog();
            } else {
                showProfileDialog();
            }
        });

        // Xử lý PIN Admin
        if (hiddenAdminArea != null) {
            hiddenAdminArea.setOnLongClickListener(v -> {
                showPinBottomDialog();
                return true;
            });
        }

        // LOGIC GỌI MÓN (Chuyển sang CartActivity)
        btnGoToCart.setOnClickListener(v -> {
            if (currentCartMap == null || currentCartMap.isEmpty()) {
                Toast.makeText(MainActivity.this, "Bàn chưa chọn món nào", Toast.LENGTH_SHORT).show();
                return;
            }
            CartHolder.setCartMap(currentCartMap);
            Intent i = new Intent(MainActivity.this, CartActivity.class);
            i.putExtra("so_ban", soBan);
            i.putExtra("ma_don_hien_tai", currentOrderMaDon);
            if (currentUser != null) {
                i.putExtra("tai_khoan_user", currentUser.getTai_khoan());
                i.putExtra("ten_user", currentUser.getTen());
            }
            startActivityForResult(i, 1001);
        });

        // Xử lý nút THANH TOÁN
        btnCheckout.setOnClickListener(v -> {
            if (totalAllAmount <= 0) {
                Toast.makeText(MainActivity.this, "Chưa có gì để thanh toán", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Xác nhận thanh toán")
                    .setPositiveButton("Xác nhận", (dialog, which) -> {
                        showPaymentQrDialog();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        loadMenu();
        refreshCartFromHolder();
        loadOldOrders();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            if (menuAdapter != null) menuAdapter.clearCart();
            CartHolder.clear();
            currentCartMap = null;
            selectedList.clear();
            cartAdapter.setData(oldOrders, selectedList);
            updateBottomSummary();
            loadOldOrders();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCartFromHolder();
        loadOldOrders();
        checkUserLogin();
    }

    private void refreshCartFromHolder() {
        Map<Integer, CartItem> map = CartHolder.getCartMap();
        selectedList.clear();
        if (map == null || map.isEmpty()) {
            currentCartMap = null;
        } else {
            currentCartMap = map;
            selectedList.addAll(map.values());
        }
        cartAdapter.setData(oldOrders, selectedList);
        updateBottomSummary();
    }

    private void checkUserLogin() {
        currentUser = sessionManager.getUser();
        if (currentUser != null) {
            btnUserAvatar.setImageResource(getResources().getIdentifier("ic_user_logged_in", "drawable", getPackageName()));
        } else {
            btnUserAvatar.setImageResource(getResources().getIdentifier("ic_user_default", "drawable", getPackageName()));
        }
    }

    private void showPhoneInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nhập Số Điện Thoại");
        final EditText input = new EditText(this);
        input.setHint("Nhập SĐT của bạn");
        input.setInputType(InputType.TYPE_CLASS_PHONE);
        builder.setView(input);

        builder.setPositiveButton("Xác nhận", (dialog, which) -> {
            String sdt = input.getText().toString().trim();
            if (TextUtils.isEmpty(sdt)) {
                Toast.makeText(this, "SĐT không được để trống", Toast.LENGTH_SHORT).show();
                return;
            }
            // Đăng nhập/Đăng ký chỉ bằng SĐT
            dangKyKhachVangLai(sdt);
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void dangKyKhachVangLai(String sdt) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        SdtRequest request = new SdtRequest(sdt);

        // Thêm log để kiểm tra bắt đầu gọi
        android.util.Log.d("AUTH_DEBUG", "Bắt đầu gọi API cho SĐT: " + sdt);

        api.dangKyBangSdt(request).enqueue(new Callback<NguoiDung>() {
            @Override
            public void onResponse(Call<NguoiDung> call, Response<NguoiDung> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Lấy trực tiếp body vì backend trả về Object User
                    NguoiDung user = response.body();
                    sessionManager.saveUser(user);
                    Toast.makeText(MainActivity.this, "Chào mừng: " + user.getTen(), Toast.LENGTH_SHORT).show();
                    checkUserLogin();
                } else {
                    // In ra mã lỗi để biết tại sao (404: không thấy, 500: lỗi server)
                    String errorBody = "";
                    try { errorBody = response.errorBody().string(); } catch (Exception e) {}
                    android.util.Log.e("AUTH_DEBUG", "Lỗi API: " + response.code() + " - " + errorBody);
                    Toast.makeText(MainActivity.this, "SĐT chưa đăng ký hoặc lỗi hệ thống", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<NguoiDung> call, Throwable t) {
                android.util.Log.e("AUTH_DEBUG", "Lỗi kết nối: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Lỗi mạng, vui lòng kiểm tra lại Wifi/Server", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showProfileDialog() {
        new AlertDialog.Builder(MainActivity.this)
                .setTitle("Thông tin Khách hàng")
                .setMessage("Tài khoản: " + currentUser.getTai_khoan() + "\n" +
                        "Tên: " + currentUser.getTen() + "\n" +
                        "SĐT: " + currentUser.getSdt()
                )
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    sessionManager.clearUser();
                    checkUserLogin();
                })
                .setNegativeButton("Đóng", null)
                .show();
    }


    private String formatBookingTime(String isoDateTime) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            inputFormat.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            Date date = inputFormat.parse(isoDateTime);
            SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return outputFormat.format(date);
        } catch (Exception e) { return "---"; }
    }

    private void showBookingDetailDialog(BanDat banDat) {
        if (banDat.getMa_don() == null || banDat.getMa_don() == 0) {
            showSimpleBookingDetail(banDat);
            return;
        }
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getDonMonById(banDat.getMa_don()).enqueue(new Callback<DonMonWithItems>() {
            @Override
            public void onResponse(Call<DonMonWithItems> call, Response<DonMonWithItems> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayFullBookingDetail(banDat, response.body());
                } else { showSimpleBookingDetail(banDat); }
            }
            @Override
            public void onFailure(Call<DonMonWithItems> call, Throwable t) { showSimpleBookingDetail(banDat); }
        });
    }

    private void showSimpleBookingDetail(BanDat banDat) {
        new AlertDialog.Builder(this)
                .setTitle("Thông tin Đặt bàn")
                .setMessage("Bàn: " + banDat.getSo_ban() + "\nThời gian: " + formatBookingTime(banDat.getThoi_gian()) + "\nKhách: " + banDat.getTen() + "\nGhi chú: " + (banDat.getGhi_chu() != null ? banDat.getGhi_chu() : "Không"))
                .setPositiveButton("OK", null).show();
    }

    private void displayFullBookingDetail(BanDat banDat, DonMonWithItems donMon) {
        StringBuilder sb = new StringBuilder();
        sb.append("Bàn: ").append(banDat.getSo_ban()).append("\nThời gian: ").append(formatBookingTime(banDat.getThoi_gian())).append("\n\n=== MÓN ĐÃ GỌI ===\n");
        for (com.example.da.model.DonMonItem item : donMon.getItems()) {
            sb.append("- ").append(item.getTen_mon()).append(" x").append(item.getSo_luong()).append("\n");
        }
        new AlertDialog.Builder(this).setTitle("Chi tiết đặt bàn & món").setMessage(sb.toString()).setPositiveButton("OK", null).show();
    }

    private void closeTable() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String gioRa = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        CheckoutRequest checkReq = new CheckoutRequest(soBan, gioRa);
        api.checkoutTable(checkReq).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                api.closeTable(new CloseTableRequest(soBan)).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            resetTableUI();
                            Toast.makeText(MainActivity.this, "Đã đóng bàn", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {}
                });
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {}
        });
    }

    private void resetTableUI() {
        CartHolder.clear();
        currentCartMap = null;
        selectedList.clear();
        oldOrders.clear();
        currentOrderMaDon = 0;
        cartAdapter.setData(oldOrders, selectedList);
        updateBottomSummary();
    }

    private void showPaymentQrDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(getResources().getIdentifier("dialog_qr_momo", "layout", getPackageName()));
        if (dialog.getWindow() != null) dialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        ImageView imgQr = dialog.findViewById(getResources().getIdentifier("imgQrMomo", "id", getPackageName()));
        TextView txtAmount = dialog.findViewById(getResources().getIdentifier("txtAmount", "id", getPackageName()));
        Button btnClose = dialog.findViewById(getResources().getIdentifier("btnCloseQr", "id", getPackageName()));

        txtAmount.setText("Số tiền: " + String.format("%,.0f đ", totalAllAmount));
        String qrUrl = VIETQR_IMAGE_API + VIETQR_BIN + "-" + VIETQR_ACCOUNT_NO + "-compact2.png?amount=" + Math.round(totalAllAmount) + "&addInfo=" + Uri.encode("BAN " + soBan) + "&accountName=" + Uri.encode(VIETQR_ACCOUNT_NAME);
        Glide.with(this).load(qrUrl).into(imgQr);

        btnClose.setOnClickListener(v -> {
            dialog.dismiss();
            new AlertDialog.Builder(this).setTitle("Xác nhận").setMessage("Xác nhận đóng bàn?").setPositiveButton("Đồng ý", (d, w) -> closeTable()).setNegativeButton("Hủy", null).show();
        });
        dialog.show();
    }

    private void showPinBottomDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(getResources().getIdentifier("dialog_pin_bottom", "layout", getPackageName()));
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        EditText edtPin = dialog.findViewById(getResources().getIdentifier("edtPinInput", "id", getPackageName()));
        dialog.findViewById(getResources().getIdentifier("btnPinOk", "id", getPackageName())).setOnClickListener(v -> {
            String pin = edtPin.getText().toString().trim();
            if (SECRET_PIN.equals(pin)) { sessionManager.clearSession(); startActivity(new Intent(this, TableConfigActivity.class)); finish(); }
            else if (PIN_CLOSE_TABLE.equals(pin)) { dialog.dismiss(); closeTable(); }
            else Toast.makeText(this, "Sai mã PIN", Toast.LENGTH_SHORT).show();
        });
        dialog.findViewById(getResources().getIdentifier("btnPinCancel", "id", getPackageName())).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void loadMenu() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getMenu().enqueue(new Callback<List<MonAn>>() {
            @Override
            public void onResponse(Call<List<MonAn>> call, Response<List<MonAn>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    menuList.clear(); menuList.addAll(response.body()); menuAdapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<List<MonAn>> call, Throwable t) {}
        });
    }

    private void loadOldOrders() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getOrdersByTable(soBan).enqueue(new Callback<List<DonMonWithItems>>() {
            @Override
            public void onResponse(Call<List<DonMonWithItems>> call, Response<List<DonMonWithItems>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    oldOrders.clear(); oldOrders.addAll(response.body());
                    currentOrderMaDon = oldOrders.stream().mapToInt(DonMonWithItems::getMa_don).max().orElse(0);
                    cartAdapter.setData(oldOrders, selectedList); updateBottomSummary();
                }
            }
            @Override
            public void onFailure(Call<List<DonMonWithItems>> call, Throwable t) {}
        });
    }

    private void updateBottomSummary() {
        double totalNew = currentCartMap != null ? currentCartMap.values().stream().mapToDouble(CartItem::getTotalPrice).sum() : 0;
        double totalOld = oldOrders.stream().flatMap(o -> o.getItems().stream()).mapToDouble(it -> it.getSo_luong() * it.getGia()).sum();
        totalAllAmount = totalOld + totalNew;
        txtCartTotalBottom.setText("Bàn " + soBan + " - Tổng: " + String.format("%,.0f đ", totalAllAmount));
        btnGoToCart.setEnabled(totalNew > 0); btnGoToCart.setAlpha(totalNew > 0 ? 1f : 0.5f);
        btnCheckout.setEnabled(totalAllAmount > 0); btnCheckout.setAlpha(totalAllAmount > 0 ? 1f : 0.5f);
    }

    @Override public void onCartChanged(Map<Integer, CartItem> cartMap) { currentCartMap = cartMap; CartHolder.setCartMap(cartMap); selectedList.clear(); selectedList.addAll(cartMap.values()); cartAdapter.setData(oldOrders, selectedList); updateBottomSummary(); }
    @Override public void onCancelOrder(int maDon) { /* Code cancel order */ }
    @Override public void onCancelOrderItem(int maDon, int maMon) { /* Code cancel item */ }
    @Override public void onBackPressed() {}
}