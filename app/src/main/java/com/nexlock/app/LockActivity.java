
package com.nexlock.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;

public class LockActivity extends Activity {

    private EditText pinInput;
    private String targetPackage = "";

    private int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        targetPackage = getIntent().getStringExtra("locked_package");
        if (targetPackage == null) targetPackage = "";

        getWindow().setStatusBarColor(Color.rgb(5,8,23));
        getWindow().setNavigationBarColor(Color.rgb(5,8,23));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28),dp(30),dp(28),dp(30));
        root.setBackgroundColor(Color.rgb(5,8,23));

        TextView brand = new TextView(this);
        brand.setText("NEXLOCK");
        brand.setTextColor(Color.rgb(0,205,255));
        brand.setTextSize(32);
        brand.setTypeface(null,Typeface.BOLD);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView shield = new TextView(this);
        shield.setText("◈");
        shield.setTextColor(Color.rgb(0,130,255));
        shield.setTextSize(76);
        shield.setGravity(Gravity.CENTER);
        root.addView(shield);

        TextView title = new TextView(this);
        title.setText("APLIKASI TERKUNCI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null,Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Masukkan PIN NEXLOCK untuk melanjutkan");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0,dp(10),0,dp(20));
        root.addView(subtitle);

        pinInput = new EditText(this);
        pinInput.setSingleLine(true);
        pinInput.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );
        pinInput.setHint("PIN 4–6 digit");
        pinInput.setTextColor(Color.WHITE);
        pinInput.setHintTextColor(Color.GRAY);
        pinInput.setGravity(Gravity.CENTER);
        pinInput.setTextSize(20);

        root.addView(pinInput,
            new LinearLayout.LayoutParams(-1,dp(54)));

        TextView unlock = new TextView(this);
        unlock.setText("BUKA KUNCI");
        unlock.setTextColor(Color.WHITE);
        unlock.setTextSize(16);
        unlock.setTypeface(null,Typeface.BOLD);
        unlock.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{
                Color.rgb(0,130,255),
                Color.rgb(115,20,255)
            }
        );
        bg.setCornerRadius(dp(16));
        unlock.setBackground(bg);

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1,dp(54));
        lp.topMargin = dp(18);
        root.addView(unlock,lp);

        unlock.setOnClickListener(v -> checkPin());

        setContentView(root);
    }

    private void checkPin() {
        SharedPreferences prefs =
            getSharedPreferences("nex",MODE_PRIVATE);

        String saved = prefs.getString("pin","");
        String entered = pinInput.getText().toString();

        if (!saved.isEmpty() && saved.equals(entered)) {

            prefs.edit()
                .putString("unlocked_package",targetPackage)
                .putLong("unlocked_until",
                    System.currentTimeMillis()+120000L)
                .apply();

            finish();

        } else {
            pinInput.setText("");
            pinInput.setError("PIN salah!");
        }
    }

    @Override
    public void onBackPressed() {
        // Tetap berada di halaman kunci.
    }
}
