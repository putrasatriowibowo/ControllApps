//package com.example.controllerapps2;
//
//import android.os.Bundle;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.appcompat.app.AppCompatDelegate;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//
//public class ControllActivity extends AppCompatActivity {
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_controll);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//    }
//}

package com.example.controllerapps2;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

import java.util.Arrays;

public class ControllActivity extends AppCompatActivity {

    private String setAngle, presentAngle, setPid, ipAddress, port;
    private int angleInt;
    private EditText setAngleEditText, setPidEditText;
    private TextView presentAngleViewText;
    private Button setAngleButton, setPIDButton;
    private ImageButton cwButton, ccwButton;
    private ZContext context;
    private ZMQ.Socket socket, socketPush;

    private volatile boolean isPressed = false;

    @SuppressLint({"MissingInflatedId", "ClickableViewAccessibility"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_controll);

        setAngleEditText = findViewById(R.id.setAngleEditText);
        setPidEditText = findViewById(R.id.setPidEditText);
        presentAngleViewText = findViewById(R.id.presentAngleTextView);

        cwButton = findViewById(R.id.cwButton);
        ccwButton = findViewById(R.id.ccwButton);

        Intent i = getIntent();
        ipAddress = i.getStringExtra("IPADDRESS");
        port = i.getStringExtra("PORT");

        try {
            context = new ZContext();
            socket = context.createSocket(SocketType.PUSH);
            socket.connect("tcp://" + ipAddress + ":" + port);

            Log.d("myLog", ipAddress + port);
            socket.send("Connecting".getBytes(ZMQ.CHARSET), 0);

            Toast.makeText(this, "Connected", Toast.LENGTH_SHORT).show();
            Log.d("myLog", "Connected");

        } catch (Exception e) {
            Log.d("myLog", "Error");
            startActivity(i);
        }

        cwButton.setOnTouchListener((View v, MotionEvent event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (!isPressed) {
                        isPressed = true;
                        startSendingContinuously("CW");
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    isPressed = false;
                    return true;
            }
            return false;
        });

        ccwButton.setOnTouchListener((View v, MotionEvent event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (!isPressed) {
                        isPressed = true;
                        startSendingContinuously("CCW");
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    isPressed = false;
                    return true;
            }
            return false;
        });

    }
    public void setAngle(View v) {
        setAngle = "Angle: " + setAngleEditText.getText().toString();

            try {
                socket.send(setAngle.getBytes(ZMQ.CHARSET), 0);
                presentAngle = setAngle;

                Log.d("myLog", "Set Angle: " + presentAngle);

            } catch (Exception e) {
                Log.e("myLog", "Error during ZMQ send", e);
            }

        runOnUiThread(() -> presentAngleViewText.setText(presentAngle));
    }
    public void setPid(View v) {
        setPid = "PID: " + setPidEditText.getText().toString();

        try {
            socket.send(setPid.getBytes(ZMQ.CHARSET), 0);

            Log.d("myLog", "Set PID: " + setPid);

        } catch (Exception e) {
            Log.e("myLog", "Error during ZMQ send", e);
        }

        runOnUiThread(() -> presentAngleViewText.setText(setAngle));
    }

    private void startSendingContinuously(String message) {
        new Thread(() -> {
            try {
                while (isPressed) {
                    if (socket != null) {
                        socket.send(message.getBytes(ZMQ.CHARSET), 0);

                        Log.d("myLog", "Reply: Pressed");
                    }
                    Thread.sleep(100);
                }
            } catch (Exception e) {
                Log.e("myLog", "Error while sending: " + e.getMessage());
            }
        }).start();
    }
    public void disconnect(View v){
        try{
            socket.send("Disconnecting".getBytes(ZMQ.CHARSET), 0);
            socket.disconnect("tcp://" + ipAddress + ":" + port);

            Log.d("myLog", "Reply: Disconnected");
            Toast.makeText(this, "Disconnected", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(this, HomeActivity.class);
            startActivity(i);
        } catch (Exception e){
            Log.d("myLog", "Error disconnecting");
        }

    }
}