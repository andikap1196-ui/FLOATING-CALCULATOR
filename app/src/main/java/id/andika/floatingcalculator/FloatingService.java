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

    void showPanel() {
        if (bubble != null) {
            try { wm.removeView(bubble); } catch(Exception e) {}
            bubble = null;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(12,12,12,12);
        box.setBackground(shape(bg,25));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = text("CALCULATOR",16);
        title.setTypeface(null,Typeface.BOLD);
        header.addView(title,new LinearLayout.LayoutParams(0,48,1));

        TextView mini = text("—",24);
        mini.setTextColor(Color.CYAN);
        header.addView(mini,new LinearLayout.LayoutParams(45,48));

        TextView close = text("×",27);
        close.setTextColor(Color.RED);
        header.addView(close,new LinearLayout.LayoutParams(40,48));

        box.addView(header);

        display = text("0",28);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setPadding(10,15,10,15);
        display.setBackground(shape(Color.rgb(35,35,45),15));
        box.addView(display,new LinearLayout.LayoutParams(-1,75));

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
                TextView b = text(key,20);
                b.setBackground(shape(
                    key.equals("=") ? accent : buttonBg,15));
                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0,52,1);
                p.setMargins(3,4,3,4);
                line.addView(b,p);
                b.setOnClickListener(v -> press(key));
            }
            box.addView(line);
        }

        box.setOnTouchListener((v,e) -> {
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

        panel=box;
        panelParams=new WindowManager.LayoutParams(
            300,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        panelParams.gravity=Gravity.TOP|Gravity.LEFT;
        panelParams.x=30;
        panelParams.y=120;

        wm.addView(panel,panelParams);
        minimized=false;
    }

    void minimize() {
        if(panel!=null) {
            wm.removeView(panel);
            panel=null;
        }

        TextView b=text("÷",27);
        b.setTypeface(null,Typeface.BOLD);
        b.setBackground(shape(accent,100));
        bubble=b;

        bubbleParams=new WindowManager.LayoutParams(
            62,62,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        bubbleParams.gravity=Gravity.TOP|Gravity.LEFT;
        bubbleParams.x=20;
        bubbleParams.y=200;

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
                if(Math.abs(e.getRawX()-downX)<15 &&
                   Math.abs(e.getRawY()-downY)<15) showPanel();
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
