package com.kigaliwebartisans.helloworld;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupMailItems();
    }

    private void setupMailItems() {
        // Since resource names cannot start with numbers, I assume you will rename


        // Item 1: The Huston
        setMailItem(findViewById(R.id.item1), "a", "The Huston", "Last chance to save big on tech!", "Just now");

        // Item 2: Jonathan, David, Susan
        setMailItem(findViewById(R.id.item2), "b", "Jonathan, David, Susan", "Adding a roommate to the lease", "5m");

        // Item 3: Windy Airlines
        setMailItem(findViewById(R.id.item3), "c", "Windy Airlines", "Summer sale on one way flights", "1h");

        // Item 4: Miranda Le
        setMailItem(findViewById(R.id.item4), "d", "Miranda Le", "Roadmap for launch", "1h");

        // Item 5 (Yesterday): Pamela Young
        setMailItem(findViewById(R.id.item5), "e", "Pamela Young", "Hotels for Orlando Trip", "1d");
    }

    private void setMailItem(android.view.View container, String imgResName, String sender, String subject, String time) {
        if (container == null) return;

        ImageView avatar = container.findViewById(R.id.iv_avatar);
        TextView tvSender = container.findViewById(R.id.tv_sender);
        TextView tvSubject = container.findViewById(R.id.tv_subject);
        TextView tvTime = container.findViewById(R.id.tv_time);

        int resId = getResources().getIdentifier(imgResName, "drawable", getPackageName());
        if (resId != 0) {
            avatar.setImageResource(resId);
        }

        tvSender.setText(sender);
        tvSubject.setText(subject);
        tvTime.setText(time);
    }
}