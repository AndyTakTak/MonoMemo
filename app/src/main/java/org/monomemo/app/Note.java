package org.monomemo.app;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
final class Note {
    static final String CHANNEL = "pinned_note";
    static final int ID = 1;
    static android.content.SharedPreferences prefs(Context c) { return c.getSharedPreferences("memo", Context.MODE_PRIVATE); }
    static String text(Context c) { return prefs(c).getString("text", ""); }
    static boolean pinned(Context c) { return prefs(c).getBoolean("pinned", false); }
    static void save(Context c, String text) { prefs(c).edit().putString("text", text).apply(); }
    static void setPinned(Context c, boolean value) { prefs(c).edit().putBoolean("pinned", value).apply(); }
    static PendingIntent editor(Context c) {
        return PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
    static boolean allowed(Context c) {
        return (Build.VERSION.SDK_INT < 33 || c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) && c.getSystemService(NotificationManager.class).areNotificationsEnabled();
    }
    static void publish(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(CHANNEL, c.getString(R.string.channel), NotificationManager.IMPORTANCE_LOW);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        channel.setShowBadge(false);
        nm.createNotificationChannel(channel);
        String note = text(c).trim();
        if (!pinned(c) || note.isEmpty() || !allowed(c)) { nm.cancel(ID); return; }
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_note).setContentTitle(note)
                .setStyle(new Notification.BigTextStyle().bigText(note))
                .setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(true)
                .setOnlyAlertOnce(true).setShowWhen(false).setContentIntent(editor(c)).build();
        try { nm.notify(ID, n); } catch (SecurityException ignored) { }
    }
    static void refresh(Context c) { publish(c); NoteWidget.refresh(c); LockNoteWidget.refresh(c); }
}