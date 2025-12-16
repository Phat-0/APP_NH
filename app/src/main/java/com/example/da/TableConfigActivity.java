package com.example.da;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class TableConfigActivity extends AppCompatActivity {

    private EditText edtSoBan, edtPin;
    private Button btnSave;
    private TextView txtTitleConfig;

    private SessionManager sessionManager;

    // Mã PIN nội bộ để nhân viên cấu hình
    private static final String SECRET_PIN = "1234";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_table_config);

        sessionManager = new SessionManager(this);

        boolean isReconfig = getIntent().getBooleanExtra("reconfig", false);

        // 👉 Nếu không phải reconfig, mà đã cấu hình rồi => nhảy thẳng vào MainActivity luôn
        if (!isReconfig && sessionManager.isConfigured() && sessionManager.getSoBan() > 0) {
            goToMain();
            return;
        }

        txtTitleConfig = findViewById(R.id.txtTitleConfig);
        edtSoBan = findViewById(R.id.edtSoBan);
        edtPin = findViewById(R.id.edtPin);
        btnSave = findViewById(R.id.btnSaveConfig);

        if (isReconfig) {
            txtTitleConfig.setText("Đổi bàn cho thiết bị");
            int currentTable = sessionManager.getSoBan();
            if (currentTable > 0) {
                edtSoBan.setText(String.valueOf(currentTable)); // gợi ý sẵn bàn hiện tại
            }
        } else {
            txtTitleConfig.setText("Thiết lập bàn cho thiết bị");
        }

        btnSave.setOnClickListener(v -> saveConfig());
    }

    private void saveConfig() {
        String soBanStr = edtSoBan.getText().toString().trim();
        String pin = edtPin.getText().toString().trim();

        if (TextUtils.isEmpty(soBanStr)) {
            Toast.makeText(this, "Vui lòng nhập số bàn", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(pin)) {
            Toast.makeText(this, "Vui lòng nhập mã PIN", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!SECRET_PIN.equals(pin)) {
            Toast.makeText(this, "Mã PIN không đúng", Toast.LENGTH_SHORT).show();
            return;
        }

        int soBan;
        try {
            soBan = Integer.parseInt(soBanStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số bàn không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (soBan <= 0) {
            Toast.makeText(this, "Số bàn phải > 0", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lưu cấu hình (ghi đè nếu đã có)
        sessionManager.saveConfig(soBan);
        Toast.makeText(this, "Cấu hình thành công cho Bàn " + soBan, Toast.LENGTH_SHORT).show();

        goToMain();
    }

    private void goToMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    @Override
    public void onBackPressed() {
    }
}
