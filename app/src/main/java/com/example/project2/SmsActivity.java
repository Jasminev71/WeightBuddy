package com.example.project2;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SmsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms);

        Button allow = findViewById(R.id.buttonAllowSms);
        Button deny = findViewById(R.id.buttonDenySms);
        TextView status = findViewById(R.id.textSmsStatus);

        allow.setOnClickListener(v ->
                status.setText("SMS notifications enabled.")
        );

        deny.setOnClickListener(v ->
                status.setText("SMS notifications disabled.")
        );
    }
}
