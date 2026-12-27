package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

public class GioiThieu3Activity extends Activity {

    private ImageView btnNextArrow;
    private boolean isNavigating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gioi_thieu_3);

        btnNextArrow = findViewById(R.id.btnNextArrow);

        if (btnNextArrow != null) {
            btnNextArrow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isNavigating) {
                        isNavigating = true;
                        navigateToNext();
                    }
                }
            });
        }

        View rootLayout = findViewById(R.id.rootLayout);
        if (rootLayout != null) {
            rootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isNavigating) {
                        isNavigating = true;
                        navigateToNext();
                    }
                }
            });
        }
    }

    private void navigateToNext() {
        Intent intent = new Intent(GioiThieu3Activity.this, GioiThieu4Activity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isNavigating = false;
    }
}