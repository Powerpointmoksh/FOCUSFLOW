package com.focusflow.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(247,244,255), purple = Color.rgb(119,91,170), ink = Color.rgb(49,40,68), pale = Color.rgb(235,226,250);
    private android.content.SharedPreferences prefs;
    private TextView timerText, totalText, statusText;
    private long startAt=0, elapsed=0;
    private boolean running=false;
    private Handler handler=new Handler();
    private Runnable tick=new Runnable(){ public void run(){ if(running){ long ms=elapsed+(System.currentTimeMillis()-startAt); timerText.setText(format(ms)); handler.postDelayed(this,500); }}};
    private LinearLayout root, taskList;
    private int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    private String format(long ms){ long s=ms/1000; return String.format(Locale.getDefault(),"%02d:%02d:%02d",s/3600,(s%3600)/60,s%60); }
    @Override public void onCreate(Bundle b){ super.onCreate(b); prefs=getSharedPreferences("focusflow",MODE_PRIVATE); elapsed=prefs.getLong("elapsed",0); showHome(); if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},10); }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,Typeface.BOLD); return t; }
    private void pad(View v,int p){ v.setPadding(dp(p),dp(p),dp(p),dp(p)); }
    private LinearLayout column(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    private LinearLayout card(){ LinearLayout c=column(); c.setBackground(round(pale,22)); pad(c,16); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,0,0,dp(12)); c.setLayoutParams(lp); return c; }
    private android.graphics.drawable.GradientDrawable round(int color,int radius){ android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private Button button(String label){ Button b=new Button(this); b.setText(label); b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setBackground(round(purple,16)); return b; }
    private void showHome(){
        root=column(); root.setBackgroundColor(bg); pad(root,20);
        ScrollView sc=new ScrollView(this); sc.addView(root); setContentView(sc);
        TextView brand=text("FocusFlow  ✦",28,ink,true); root.addView(brand);
        TextView sub=text("A calmer way to study",14,purple,false); root.addView(sub);
        TextView spacer=text("",8,ink,false); root.addView(spacer);
        LinearLayout hero=card(); hero.addView(text("YOUR FOCUS SPACE",12,purple,true)); hero.addView(text("One session at a time.",22,ink,true)); root.addView(hero);
        LinearLayout timer=card(); timer.addView(text("STUDY TIMER",13,purple,true)); timerText=text(format(elapsed),38,ink,true); timerText.setGravity(Gravity.CENTER); timer.addView(timerText);
        LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.CENTER); Button start=button(running?"Pause":"Start studying"); Button reset=button("Reset"); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1); bp.setMargins(dp(4),dp(8),dp(4),0); actions.addView(start,bp); actions.addView(reset,bp); timer.addView(actions);
        start.setOnClickListener(v->{ if(running){ elapsed+=System.currentTimeMillis()-startAt; running=false; handler.removeCallbacks(tick); start.setText("Resume"); } else {startAt=System.currentTimeMillis(); running=true; handler.post(tick); start.setText("Pause");} save(); });
        reset.setOnClickListener(v->{running=false; handler.removeCallbacks(tick); elapsed=0; timerText.setText(format(0)); start.setText("Start studying"); save();}); root.addView(timer);
        LinearLayout stats=card(); stats.addView(text("TODAY'S TOTAL",12,purple,true)); totalText=text(format(elapsed),25,ink,true); stats.addView(totalText); stats.addView(text("Your timer progress is saved on this device.",13,ink,false)); root.addView(stats);
        LinearLayout tasks=card(); tasks.addView(text("MY TO-DO LIST",15,ink,true)); EditText input=new EditText(this); input.setSingleLine(true); input.setHint("Add a chapter or task..."); input.setTextColor(ink); tasks.addView(input);
        Button add=button("+ Add task"); tasks.addView(add); taskList=column(); tasks.addView(taskList); add.setOnClickListener(v->{String s=input.getText().toString().trim(); if(!s.isEmpty()){ addTask(s,true); input.setText(""); ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0); }}); loadTasks(); root.addView(tasks);
        LinearLayout reminder=card(); reminder.addView(text("STUDY REMINDER",15,ink,true)); reminder.addView(text("Set a notification to remind you to return to your goals.",13,ink,false)); Button remind=button("Remind me in 30 minutes"); reminder.addView(remind); remind.setOnClickListener(v->scheduleReminder()); root.addView(reminder);
        LinearLayout blocker=card(); blocker.addView(text("DISTRACTION BLOCKER",15,ink,true)); blocker.addView(text("App blocking needs additional Android permissions and a dedicated native blocking service. This starter version does not pretend to block other apps.",13,ink,false)); root.addView(blocker);
        TextView foot=text("FOCUS • BREATHE • REPEAT",11,purple,true); foot.setGravity(Gravity.CENTER); root.addView(foot);
    }
    private void save(){ prefs.edit().putLong("elapsed",elapsed+(running?System.currentTimeMillis()-startAt:0)).apply(); if(totalText!=null) totalText.setText(format(elapsed+(running?System.currentTimeMillis()-startAt:0))); }
    private void addTask(String s,boolean persist){ CheckBox cb=new CheckBox(this); cb.setText(s); cb.setTextColor(ink); taskList.addView(cb); if(persist){String old=prefs.getString("tasks",""); prefs.edit().putString("tasks",old+(old.isEmpty()?"":"\n")+s).apply();} }
    private void loadTasks(){ String all=prefs.getString("tasks",""); if(!all.isEmpty()) for(String s:all.split("\n")) addTask(s,false); }
    private void scheduleReminder(){ try { String channel="focusflow_reminders"; if(Build.VERSION.SDK_INT>=26){ NotificationChannel ch=new NotificationChannel(channel,"Study reminders",NotificationManager.IMPORTANCE_DEFAULT); ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch); }
        Intent intent=new Intent(this,ReminderReceiver.class); PendingIntent pi=PendingIntent.getBroadcast(this,1,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE); AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE); am.set(AlarmManager.RTC_WAKEUP,System.currentTimeMillis()+30*60*1000,pi); Toast.makeText(this,"Reminder set for 30 minutes from now",Toast.LENGTH_LONG).show();
    }catch(Exception e){Toast.makeText(this,"Could not set reminder: "+e.getMessage(),Toast.LENGTH_LONG).show();} }
}
