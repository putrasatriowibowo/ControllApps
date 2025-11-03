//package com.example.controllerapps2;
//
//import android.os.Bundle;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//
//public class MainActivity extends AppCompatActivity {
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_main);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//    }
//}

package com.example.controllerapps2;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

public class MainActivity extends AppCompatActivity {

    private Button myButton;
    private Handler handler = new Handler(Looper.getMainLooper());
    private static final long REPEAT_INTERVAL_MS = 100; // Jeda pengulangan (dalam milidetik)

    // Runnable yang akan menjalankan fungsi secara berulang
    private Runnable continuousAction = new Runnable() {
        @Override
        public void run() {
            // Panggil fungsi yang ingin Anda ulangi di sini
            executeRepeatedFunction();

            // Jadwalkan ulang fungsi untuk dieksekusi setelah jeda waktu tertentu
            handler.postDelayed(this, REPEAT_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myButton = findViewById(R.id.myButton);

        // Terapkan OnTouchListener untuk mendeteksi saat tombol ditekan dan dilepas
        myButton.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // Ketika tombol mulai ditekan:
                        // 1. Batalkan semua callback yang mungkin ada (pencegahan)
                        handler.removeCallbacks(continuousAction);
                        // 2. Mulai eksekusi fungsi berulang
                        handler.post(continuousAction);
                        v.setPressed(true); // Memberikan feedback visual 'ditekan'
                        return true; // Konsumsi event sentuhan

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        // Ketika tombol dilepas atau sentuhan dibatalkan:
                        // 1. Hentikan eksekusi berulang
                        handler.removeCallbacks(continuousAction);
                        v.setPressed(false); // Menghentikan feedback visual
                        return true; // Konsumsi event sentuhan
                }
                return false; // Biarkan event lain ditangani secara default
            }
        });
    }

    // Fungsi yang akan dijalankan terus menerus selama tombol ditekan
    private void executeRepeatedFunction() {
        // Ganti dengan kode fungsi yang Anda inginkan
        Log.d("myLog", "Tombol Detekan");
        // Contoh: menambah nilai pada TextView, memindahkan objek game, dll.
    }

    // Penting: Hapus semua callback yang tertunda saat Activity dihancurkan
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(continuousAction);
    }
}