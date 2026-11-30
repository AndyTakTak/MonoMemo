package org.monomemo.app;
import android.app.Activity;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.text.format.DateFormat;
import java.util.Date;
public class AmbientActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private LinearLayout group;
    private TextView clock;
    private int step;
    private int dp(int x) { return Math.round(x*getResources().getDisplayMetrics().density); }
    private final Runnable tick = new Runnable() { public void run() {
        clock.setText(DateFormat.getTimeFormat(AmbientActivity.this).format(new Date()));
        group.setTranslationX(dp((step%5-2)*5)); group.setTranslationY(dp(((step/5)%5-2)*5)); step=(step+1)%25;
        handler.postDelayed(this,30000);
    }};
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        WindowManager.LayoutParams attrs = getWindow().getAttributes(); attrs.screenBrightness=0.02f; getWindow().setAttributes(attrs);
        getWindow().setStatusBarColor(Color.BLACK); getWindow().setNavigationBarColor(Color.BLACK);
        if(Build.VERSION.SDK_INT>=30) { WindowInsetsController c=getWindow().getInsetsController(); if(c!=null){ c.hide(WindowInsets.Type.systemBars()); c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE); } }
        else getWindow().getDecorView().setSystemUiVisibility(5894);
        FrameLayout root=new FrameLayout(this); root.setBackgroundColor(Color.BLACK); root.setPadding(dp(32),dp(32),dp(32),dp(32));
        group=new LinearLayout(this); group.setOrientation(LinearLayout.VERTICAL); group.setGravity(Gravity.CENTER);
        clock=new TextView(this); clock.setTextColor(0xffaaaaaa); clock.setTextSize(48); group.addView(clock);
        TextView note=new TextView(this); note.setTextColor(0xffaaaaaa); note.setTextSize(21); note.setGravity(Gravity.CENTER); note.setMaxLines(8); note.setEllipsize(android.text.TextUtils.TruncateAt.END); note.setText(Note.text(this)); group.addView(note,new LinearLayout.LayoutParams(-1,-2));
        root.addView(group,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));
        TextView exit=new TextView(this); exit.setText(R.string.exit); exit.setTextSize(14); exit.setTextColor(0xff777777); exit.setPadding(dp(20),dp(20),dp(20),dp(20)); exit.setOnClickListener(v->finish()); root.addView(exit,new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL));
        setContentView(root);
    }
    @Override protected void onResume(){ super.onResume(); handler.removeCallbacks(tick); tick.run(); }
    @Override protected void onPause(){ handler.removeCallbacks(tick); super.onPause(); finish(); }
}