package id.andika.floatingcalculator;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {

    LinearLayout root;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setGravity(Gravity.CENTER);
        root.setPadding(30,30,30,30);
        root.setBackgroundColor(Color.rgb(18,18,24));

        TextView title = new TextView(this);
        title.setText("FLOATING CALCULATOR");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setTypeface(null,Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("\nKalkulator melayang Android\n\nPanel dan ikon bulat\nTema Dark");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(16);
        info.setGravity(Gravity.CENTER);
        root.addView(info);

        Button start = new Button(this);
        start.setText("AKTIFKAN KALKULATOR MELAYANG");
        root.addView(start);

        start.setOnClickListener(v -> activate());

        setContentView(root);
    }

    void activate() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(i);
            Toast.makeText(this,
                "Aktifkan izin tampil di atas aplikasi lain",
                Toast.LENGTH_LONG).show();
            return;
        }

        startService(new Intent(this,FloatingService.class));
        Toast.makeText(this,"Floating Calculator Aktif",
            Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }
}
