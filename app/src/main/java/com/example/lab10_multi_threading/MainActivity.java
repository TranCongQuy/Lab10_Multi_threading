package com.example.lab10_multi_threading;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvCounter;
    private Button btnStart;

    // Khai báo Handler gắn với Main Thread để cập nhật UI
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvCounter = findViewById(R.id.tvCounter);
        btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(v -> {
            // Khóa nút bấm để tránh người dùng nhấn nhiều lần tạo nhiều luồng
            btnStart.setEnabled(false);
            btnStart.setText("Đang đếm...");

            // Bắt đầu đếm
            startCounting();
        });
    }

    private void startCounting() {
        // Tạo một luồng phụ (Background Thread)
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Vòng lặp từ 1 đến 10
                for (int i = 1; i <= 10; i++) {
                    final int currentCount = i; // Biến final để truyền vào Runnable bên trong

                    // Tạm dừng luồng này 1 giây (1000 milliseconds)
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    // Dùng Handler để ném dữ liệu từ luồng phụ về Main Thread (để cập nhật giao diện)
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            tvCounter.setText(String.valueOf(currentCount));

                            // Nếu đếm đến 10 thì hiện Toast và mở khóa nút bấm
                            if (currentCount == 10) {
                                Toast.makeText(MainActivity.this, "Đã đếm xong!", Toast.LENGTH_SHORT).show();
                                btnStart.setEnabled(true);
                                btnStart.setText("Start Counting");
                                // Trả số về 0 để chuẩn bị cho lần bấm tiếp theo
                                // tvCounter.setText("0"); // Bỏ comment dòng này nếu muốn đếm xong tự reset số
                            }
                        }
                    });
                }
            }
        }).start(); // Lệnh start() cực kỳ quan trọng để luồng thực sự chạy
    }
}