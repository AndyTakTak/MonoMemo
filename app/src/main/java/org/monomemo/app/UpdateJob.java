package org.monomemo.app;
import android.app.job.*;
import android.content.*;
public class UpdateJob extends JobService {
    private static final int ID=392;
    static boolean enabled(Context c){return Note.prefs(c).getBoolean("auto_update",true);}
    static void setEnabled(Context c,boolean value){Note.prefs(c).edit().putBoolean("auto_update",value).apply(); schedule(c);}
    static void schedule(Context c){
        JobScheduler s=c.getSystemService(JobScheduler.class);
        if(!enabled(c)){s.cancel(ID);return;}
        if(s.getPendingJob(ID)==null) s.schedule(new JobInfo.Builder(ID,new ComponentName(c,UpdateJob.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED).setPersisted(true).setPeriodic(24L*60*60*1000).build());
    }
    private volatile boolean stopped;
    @Override public boolean onStartJob(JobParameters p){stopped=false; new Thread(()->{
        int result=Updates.check(this);
        if(!stopped){if(result==R.string.update_ready && enabled(this)) Updates.notifyReady(this); jobFinished(p,false);}
    },"MonoMemoUpdate").start();return true;}
    @Override public boolean onStopJob(JobParameters p){stopped=true;return true;}
}