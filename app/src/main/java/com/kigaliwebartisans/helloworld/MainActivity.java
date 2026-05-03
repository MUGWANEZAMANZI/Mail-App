package com.kigaliwebartisans.helloworld;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupMailItems();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Adding the navigation item to the Toolbar
        MenuItem item = menu.add(Menu.NONE, 1, Menu.NONE, R.string.action_student_list);
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 1) {
            // Navigation to Assignment 3
            Intent intent = new Intent(MainActivity.this, RecyclerViewActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupMailItems() {
        setMailItem(findViewById(R.id.item1), "a", "The Huston", "Last chance to save big on tech!", "Just now");
        setMailItem(findViewById(R.id.item2), "b_", "Jonathan, David, Susan", "Adding a roommate to the lease", "5m");
        setMailItem(findViewById(R.id.item3), "c_", "Windy Airlines", "Summer sale on one way flights", "1h");
        setMailItem(findViewById(R.id.item4), "d_", "Miranda Le", "Roadmap for launch", "1h");
        setMailItem(findViewById(R.id.item5), "e_", "Pamela Young", "Hotels for Orlando Trip", "1d");
    }

    private void setMailItem(android.view.View container, String imgResName, String sender, String subject, String time) {
        if (container == null) return;

        ImageView avatar = container.findViewById(R.id.iv_avatar);
        TextView tvSender = container.findViewById(R.id.tv_sender);
        TextView tvSubject = container.findViewById(R.id.tv_subject);
        TextView tvTime = container.findViewById(R.id.tv_time);

        int resId = getResources().getIdentifier(imgResName, "mipmap", getPackageName());
        if (resId != 0) {
            avatar.setImageResource(resId);
        }

        tvSender.setText(sender);
        tvSubject.setText(subject);
        tvTime.setText(time);
    }
}