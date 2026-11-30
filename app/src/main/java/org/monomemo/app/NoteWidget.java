package org.monomemo.app;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public class NoteWidget extends AppWidgetProvider {
    static void refresh(Context c) {
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        update(c, manager, manager.getAppWidgetIds(new ComponentName(c, NoteWidget.class)));
    }
    private static void update(Context c, AppWidgetManager manager, int[] ids) {
        String note = Note.text(c).trim();
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.note_widget);
            v.setTextViewText(R.id.widget_text, note.isEmpty() ? c.getString(R.string.empty) : note);
            v.setOnClickPendingIntent(R.id.widget_root, Note.editor(c));
            manager.updateAppWidget(id, v);
        }
    }
    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager manager,int id,android.os.Bundle options){ update(c,manager,new int[]{id}); }
    @Override public void onEnabled(Context c){ refresh(c); }
    @Override public void onUpdate(Context c, AppWidgetManager manager, int[] ids) { update(c, manager, ids); }
}