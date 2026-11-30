package org.monomemo.app;
import android.Manifest;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refresh = () -> Note.refresh(this);
    private EditText editor;
    private Switch pin;
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView label(String t, int size, int color) { TextView v = new TextView(this); v.setText(t); v.setTextSize(size); v.setTextColor(color); return v; }
    private void action(LinearLayout layout, int text, View.OnClickListener click) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false); b.setOnClickListener(click); layout.addView(b, new LinearLayout.LayoutParams(-1, -2));
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xff111111);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(24),dp(24),dp(24),dp(24));
        scroll.addView(root);
        if (Build.VERSION.SDK_INT >= 30) root.setOnApplyWindowInsetsListener((v, insets) -> { android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()); android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime()); v.setPadding(dp(24)+bars.left,dp(24)+bars.top,dp(24)+bars.right,dp(24)+Math.max(bars.bottom,ime.bottom)); return insets; });
        TextView title = label("MonoMemo", 30, Color.WHITE); title.setTypeface(Typeface.DEFAULT, Typeface.BOLD); root.addView(title);
        TextView status = label(getString(R.string.saved), 13, 0xff999999); root.addView(status);
        editor = new EditText(this); editor.setTextColor(Color.WHITE); editor.setHintTextColor(0xff777777); editor.setTextSize(25); editor.setGravity(Gravity.TOP | Gravity.START); editor.setBackground(null); editor.setPadding(0,dp(20),0,dp(20)); editor.setHint(R.string.hint); editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES); editor.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1500)}); editor.setMinLines(5); editor.setText(Note.text(this));
        root.addView(editor, new LinearLayout.LayoutParams(-1,-2,1));
        editor.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { Note.save(MainActivity.this,s.toString()); handler.removeCallbacks(refresh); handler.postDelayed(refresh,350); }
            public void afterTextChanged(Editable e) {}
        });
        pin = new Switch(this); pin.setText(R.string.pin); pin.setChecked(Note.pinned(this)); root.addView(pin);
        pin.setOnCheckedChangeListener((b, checked) -> {
            Note.setPinned(this, checked);
            if (checked && Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
            else if (checked && !Note.allowed(this)) Toast.makeText(this,R.string.permission_denied,Toast.LENGTH_LONG).show();
            Note.refresh(this);
        });
        TextView privacy = label(getString(R.string.privacy), 13, 0xffaaaaaa); privacy.setPadding(0,dp(8),0,dp(12)); root.addView(privacy);
        action(root,R.string.settings,v -> startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName())));
        action(root,R.string.widget,v -> { AppWidgetManager m = AppWidgetManager.getInstance(this); boolean requested = m.isRequestPinAppWidgetSupported() && m.requestPinAppWidget(new ComponentName(this,NoteWidget.class),null,null); Toast.makeText(this, requested ? R.string.widget_added : R.string.widget_unavailable,Toast.LENGTH_LONG).show(); });
        action(root,R.string.lock_widget_name,v -> new AlertDialog.Builder(this).setMessage(R.string.lock_help).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.settings_open,(d,w)->{
            Intent i=new Intent("android.settings.LOCK_SCREEN_SETTINGS"); try{startActivity(i);}catch(ActivityNotFoundException|SecurityException e){startActivity(new Intent(Settings.ACTION_SETTINGS));}
        }).show());
        action(root,R.string.refresh_widgets,v->{
            Note.refresh(this);
            AppWidgetManager m=AppWidgetManager.getInstance(this);
            int normal=m.getAppWidgetIds(new ComponentName(this,NoteWidget.class)).length;
            int lock=m.getAppWidgetIds(new ComponentName(this,LockNoteWidget.class)).length;
            new AlertDialog.Builder(this).setTitle(R.string.refresh_widgets).setMessage(getString(R.string.widget_counts,normal,lock,Note.text(this).length())).setPositiveButton(android.R.string.ok,null).show();
        });
        Switch auto=new Switch(this); auto.setText(R.string.auto_updates); auto.setChecked(UpdateJob.enabled(this)); root.addView(auto);
        auto.setOnCheckedChangeListener((b,checked)->UpdateJob.setEnabled(this,checked));
        action(root,R.string.check_update,v->Updates.manual(this));
        action(root,R.string.ambient,v -> new AlertDialog.Builder(this).setMessage(R.string.ambient_info).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.ambient,(d,w)->startActivity(new Intent(this,AmbientActivity.class))).show());
        action(root,R.string.clear,v -> new AlertDialog.Builder(this).setMessage(R.string.clear_confirm).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.clear,(d,w)->{editor.setText(""); Note.refresh(this);}).show());
        root.setFocusableInTouchMode(true); root.requestFocus(); setContentView(scroll);
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g) { super.onRequestPermissionsResult(r,p,g); if(r==7) { if(!Note.allowed(this)) { pin.setChecked(false); Toast.makeText(this,R.string.permission_denied,Toast.LENGTH_LONG).show(); } Note.refresh(this); } }
    @Override protected void onResume() { super.onResume(); Note.refresh(this); UpdateJob.schedule(this); Updates.promptIfReady(this); }
    @Override protected void onPause() { handler.removeCallbacks(refresh); Note.refresh(this); super.onPause(); }
}