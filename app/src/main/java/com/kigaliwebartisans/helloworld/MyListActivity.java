package com.kigaliwebartisans.helloworld;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MyListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_list);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Button to open Mail Activity (MainActivity)
        Button btnOpenMail = findViewById(R.id.btn_open_mail);
        btnOpenMail.setOnClickListener(v -> {
            Intent intent = new Intent(MyListActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Button to open Student Directory (RecyclerViewActivity)
        Button btnGoToRecycler = findViewById(R.id.btn_open_recycler);
        btnGoToRecycler.setOnClickListener(v -> {
            Intent intent = new Intent(MyListActivity.this, RecyclerViewActivity.class);
            startActivity(intent);
        });
    }
}