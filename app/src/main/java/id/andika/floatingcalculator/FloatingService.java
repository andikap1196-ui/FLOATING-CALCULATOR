package id.andika.floatingcalculator;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.util.Locale;

public class FloatingService extends Service {

    WindowManager wm;
    View panel, bubble;
    WindowManager.LayoutParams panelParams, bubbleParams;
    TextView display;
    String expression = "";
    float downX, downY;
    int startX, startY;
    boolean minimized = false;

    int bg = Color.rgb(25,25,32);
    int buttonBg = Color.rgb(45,45,57);
    int accent = Color.rgb(130,90,255);

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        showPanel();
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    void showPanel() {
        if (bubble != null) {
            try { wm.removeView(bubble); } catch(Exception e) {}
            bubble = null;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(dp(10),dp(10),dp(10),dp(10));
        box.setBackground(shape(bg,dp(22)));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = text("CALCULATOR",17);
        title.setTypeface(null,Typeface.BOLD);
        title.setSingleLine(true);
        header.addView(title,new LinearLayout.LayoutParams(0,dp(48),1));

        TextView mini = text("—",24);
        mini.setTextColor(Color.CYAN);
        header.addView(mini,new LinearLayout.LayoutParams(dp(42),dp(48)));

        TextView close = text("×",27);
        close.setTextColor(Color.RED);
        header.addView(close,new LinearLayout.LayoutParams(dp(42),dp(48)));

        box.addView(header);

        display = text("0",30);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setSingleLine(true);
        display.setTextSize(30);
        display.setPadding(dp(12),dp(10),dp(12),dp(10));
        display.setBackground(shape(Color.rgb(35,35,45),dp(14)));
        box.addView(display,new LinearLayout.LayoutParams(-1,dp(76)));

        String[][] keys = {
            {"C","⌫","%","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"±","0",".","="}
        };

        for (String[] row : keys) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);

            for (String key : row) {
                TextView b = text(key,22);
                b.setTypeface(null,Typeface.BOLD);
                b.setBackground(shape(
                    key.equals("=") ? accent : buttonBg,dp(13)));

                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0,dp(58),1);
                lp.setMargins(dp(3),dp(4),dp(3),dp(4));

                line.addView(b,lp);
                b.setOnClickListener(v -> press(key));
            }
            box.addView(line);
        }

        panel = box;

        panelParams = new WindowManager.LayoutParams(
            dp(280),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        panelParams.gravity = Gravity.TOP|Gravity.LEFT;
        panelParams.x = dp(20);
        panelParams.y = dp(100);

        header.setOnTouchListener((v,e) -> {
            if (e.getAction()==MotionEvent.ACTION_DOWN) {
                downX=e.getRawX();
                downY=e.getRawY();
                startX=panelParams.x;
                startY=panelParams.y;
                return true;
            }

            if (e.getAction()==MotionEvent.ACTION_MOVE) {
                panelParams.x=startX+(int)(e.getRawX()-downX);
                panelParams.y=startY+(int)(e.getRawY()-downY);
                wm.updateViewLayout(panel,panelParams);
                return true;
            }

            return true;
        });

        mini.setOnClickListener(v -> minimize());
        close.setOnClickListener(v -> stopSelf());

        wm.addView(panel,panelParams);
        minimized=false;
    }

    void minimize() {
        if(panel!=null) {
            try { wm.removeView(panel); } catch(Exception e) {}
            panel=null;
        }

        TextView b=text("÷",30);
        b.setTypeface(null,Typeface.BOLD);
        b.setBackground(shape(accent,dp(100)));
        bubble=b;

        bubbleParams=new WindowManager.LayoutParams(
            dp(64),dp(64),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        bubbleParams.gravity=Gravity.TOP|Gravity.LEFT;
        bubbleParams.x=dp(20);
        bubbleParams.y=dp(200);

        b.setOnTouchListener((v,e)->{
            if(e.getAction()==MotionEvent.ACTION_DOWN){
                downX=e.getRawX();
                downY=e.getRawY();
                startX=bubbleParams.x;
                startY=bubbleParams.y;
                return true;
            }

            if(e.getAction()==MotionEvent.ACTION_MOVE){
                bubbleParams.x=startX+(int)(e.getRawX()-downX);
                bubbleParams.y=startY+(int)(e.getRawY()-downY);
                wm.updateViewLayout(bubble,bubbleParams);
                return true;
            }

            if(e.getAction()==MotionEvent.ACTION_UP){
                if(Math.abs(e.getRawX()-downX)<dp(15) &&
                   Math.abs(e.getRawY()-downY)<dp(15)) {
                    showPanel();
                }
                return true;
            }
            return true;
        });

        wm.addView(bubble,bubbleParams);
        minimized=true;
    }

    void press(String k) {
        if(k.equals("C")) expression="";
        else if(k.equals("⌫")) {
            if(expression.length()>0)
                expression=expression.substring(0,expression.length()-1);
        }
        else if(k.equals("=")) {
            try {
                double result=new Calculator().calculate(expression);
                expression=String.valueOf(result);
            } catch(Exception e) {
                expression="Error";
            }
        }
        else if(k.equals("±")) {
            if(expression.startsWith("-"))
                expression=expression.substring(1);
            else expression="-"+expression;
        }
        else {
            if(expression.equals("Error")) expression="";
            expression+=k;
        }
        display.setText(expression.isEmpty()?"0":expression);
    }

    @Override
    public int onStartCommand(Intent i,int flags,int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if(panel!=null) wm.removeView(panel);
        if(bubble!=null) wm.removeView(bubble);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) { return null; }
}
