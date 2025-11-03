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
//public class HomeActivity extends AppCompatActivity {
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_home);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//    }
//}

package com.example.controllerapps2;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

public class HomeActivity extends AppCompatActivity {

    private String ipAddress, port;
    private EditText IPAddressText, portText;
    private Button buttonConnect;
    private ZContext context;
    private ZMQ.Socket socketReq;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        IPAddressText = findViewById(R.id.ipAddressEditText);
        portText = findViewById(R.id.portEditText);
    }
    public void connect(View v) {
        Intent i = new Intent(this, ControllActivity.class);

        ipAddress = IPAddressText.getText().toString();
        port = portText.getText().toString();
        i.putExtra("IPADDRESS", ipAddress );
        i.putExtra("PORT", port );
        startActivity(i);



    }
}


//        try {
//            context = new ZContext();
//            socketReq = context.createSocket(SocketType.REQ);
//            socketReq.connect("tcp://" + ipAddress + ":" + port);
//
//            Log.d("myLog", ipAddress + port);
//            socketReq.send("Connecting".getBytes(ZMQ.CHARSET), 0);
//            byte[] replyBytes = socketReq.recv(0);
//            String replyMessage = new String(replyBytes, ZMQ.CHARSET);
//
//            Toast.makeText(this, replyMessage, Toast.LENGTH_SHORT).show();
//            Log.d("myLog", replyMessage);
//
//            startActivity(i);
//
//
//        } catch (Exception e) {
//            Log.e("mylog", "Error during ZMQ operation", e);
//            Toast.makeText(this, "Error Connecting", Toast.LENGTH_LONG).show();
//        }