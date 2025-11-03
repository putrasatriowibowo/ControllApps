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
    private ZMQ.Socket socketReq, socketPush;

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
            socketReq = context.createSocket(SocketType.REQ);
            socketReq.connect("tcp://" + ipAddress + ":" + port);

            Log.d("myLog", ipAddress + port);
            socketReq.send("Connecting".getBytes(ZMQ.CHARSET), 0);
            byte[] replyBytes = socketReq.recv(0);
            String replyMessage = new String(replyBytes, ZMQ.CHARSET);

            Toast.makeText(this, replyMessage, Toast.LENGTH_SHORT).show();
            Log.d("myLog", replyMessage);

        } catch (Exception e) {
            Log.e("mylog", "Error during ZMQ operation", e);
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
//        angleInt = Integer.parseInt(setAngle);
//        if (angleInt < 0 || angleInt > 360) {
//            Toast.makeText(this, "Angle harus 0-360", Toast.LENGTH_LONG).show();
//            return;
//        }

            try {
                socketReq.send(setAngle.getBytes(ZMQ.CHARSET), 0);
                byte[] replyBytes = socketReq.recv(0);
                String replyMessage = new String(replyBytes, ZMQ.CHARSET);
                presentAngle = replyMessage;

                Log.d("myLog", "Set Angle: " + replyMessage);

            } catch (Exception e) {
                Log.e("myLog", "Error during ZMQ send", e);
            }

        runOnUiThread(() -> presentAngleViewText.setText(presentAngle));
    }
    public void setPid(View v) {
        setPid = "PID: " + setPidEditText.getText().toString();

        try {
            socketReq.send(setPid.getBytes(ZMQ.CHARSET), 0);
            byte[] replyBytes = socketReq.recv(0);
            String replyMessage = new String(replyBytes, ZMQ.CHARSET);

            Log.d("myLog", "Set PID: " + replyMessage);

        } catch (Exception e) {
            Log.e("myLog", "Error during ZMQ send", e);
        }

        runOnUiThread(() -> presentAngleViewText.setText(setAngle));
    }

    private void startSendingContinuously(String message) {
        new Thread(() -> {
            try {
                while (isPressed) {
                    if (socketReq != null) {
                        socketReq.send(message.getBytes(ZMQ.CHARSET), 0);
                        byte[] replyBytes = socketReq.recv(0);
                        String replyMessage = new String(replyBytes, ZMQ.CHARSET);

                        Log.d("myLog", "Reply: " + replyMessage);
                    }
                    Thread.sleep(100);
                }
            } catch (Exception e) {
                Log.e("myLog", "Error while sending: " + e.getMessage());
            }
        }).start();
    }
    public void disconnect(View v){
        socketReq.send("Disconnecting".getBytes(ZMQ.CHARSET), 0);
        byte[] replyBytes = socketReq.recv(0);
        String replyMessage = new String(replyBytes, ZMQ.CHARSET);
        socketReq.disconnect("tcp://" + ipAddress + ":" + port);

        Log.d("myLog", "Reply: " + replyMessage);
        Toast.makeText(this, "Disconnected", Toast.LENGTH_SHORT).show();

        Intent i = new Intent(this, HomeActivity.class);
        startActivity(i);
    }
}
