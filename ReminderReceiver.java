package com.focusflow.app;
import android.content.*;
import android.app.*;
import android.os.*;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  String channel="focusflow_reminders";
  if(Build.VERSION.SDK_INT>=26){ NotificationChannel ch=new NotificationChannel(channel,"Study reminders",NotificationManager.IMPORTANCE_DEFAULT); ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch); }
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,channel):new Notification.Builder(c);
  Notification n=b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("FocusFlow reminder").setContentText("Time to return to your study goals. You can do this!").setAutoCancel(true).build();
  ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(101,n);
 }
}
