package org.monomemo.app;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public class LockNoteWidget extends AppWidgetProvider {
    static void refresh(Context c) {
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        update(c,m,m.getAppWidgetIds(new ComponentName(c,LockNoteWidget.class)));
    }
    private static void update(Context c,AppWidgetManager m,int[] ids) {
        String note=Note.text(c).trim();
        for(int id:ids) {
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.lock_widget);
            v.setTextViewText(R.id.lock_text,note.isEmpty()?c.getString(R.string.empty):note);
            v.setOnClickPendingIntent(R.id.lock_root,Note.editor(c));
            m.updateAppWidget(id,v);
        }
    }
    @Override public void onEnabled(Context c){refresh(c);}
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c,m,ids);}
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,android.os.Bundle options){update(c,m,new int[]{id});}
}