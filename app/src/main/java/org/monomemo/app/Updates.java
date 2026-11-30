package org.monomemo.app;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.widget.Toast;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.Arrays;
import java.security.MessageDigest;
final class Updates {
    private static final String API="https://api.github.com/repos/AndyTakTak/MonoMemo/releases/latest";
    private static final String PREFIX="https://github.com/AndyTakTak/MonoMemo/releases/download/";
    private static final long LIMIT=25L*1024*1024;
    private static boolean dialogShown;
    static File file(Context c){return new File(c.getFilesDir(),"update.apk");}
    @SuppressWarnings("deprecation") static int validate(Context c,File f){
        try{
            PackageManager pm=c.getPackageManager();
            PackageInfo installed=pm.getPackageInfo(c.getPackageName(),PackageManager.GET_SIGNATURES);
            PackageInfo next=pm.getPackageArchiveInfo(f.getAbsolutePath(),PackageManager.GET_SIGNATURES);
            if(next==null||!c.getPackageName().equals(next.packageName))return R.string.update_error;
            long a=Build.VERSION.SDK_INT>=28?installed.getLongVersionCode():installed.versionCode;
            long b=Build.VERSION.SDK_INT>=28?next.getLongVersionCode():next.versionCode;
            if(b<=a)return R.string.up_to_date;
            if(installed.signatures==null||next.signatures==null||!Arrays.equals(installed.signatures,next.signatures))return R.string.signature_error;
            return R.string.update_ready;
        }catch(Exception e){return R.string.update_error;}
    }
    private static HttpURLConnection connect(String address)throws Exception {
        URL url=new URL(address);
        for(int i=0;i<6;i++){
            String host=url.getHost();
            if(!"https".equals(url.getProtocol())||!(host.equals("github.com")||host.equals("api.github.com")||host.endsWith(".githubusercontent.com")))throw new IOException("Untrusted URL");
            HttpURLConnection h=(HttpURLConnection)url.openConnection();h.setInstanceFollowRedirects(false);h.setConnectTimeout(15000);h.setReadTimeout(20000);h.setRequestProperty("User-Agent","MonoMemo-Android");
            int code=h.getResponseCode();
            if(code>=300&&code<400){String location=h.getHeaderField("Location");h.disconnect();if(location==null)throw new IOException("Redirect");url=new URL(url,location);continue;}
            if(code!=200){h.disconnect();throw new IOException("HTTP "+code);}return h;
        }throw new IOException("Too many redirects");
    }
    private static byte[] read(String url,int max)throws Exception {
        HttpURLConnection h=connect(url);
        try(InputStream in=h.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(out.size()+n>max)throw new IOException("Too large");out.write(buf,0,n);}return out.toByteArray();
        }finally{h.disconnect();}
    }
    static synchronized int check(Context c){
        File tmp=new File(c.getFilesDir(),"update.part");File ready=file(c);
        try{
            JSONObject release=new JSONObject(new String(read(API,512*1024),java.nio.charset.StandardCharsets.UTF_8));
            String tag=release.getString("tag_name");
            String current=c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName;
            if(tag.equals("v"+current))return validate(c,ready)==R.string.update_ready?R.string.update_ready:R.string.up_to_date;
            JSONArray assets=release.getJSONArray("assets");JSONObject asset=null;
            for(int i=0;i<assets.length();i++){JSONObject x=assets.getJSONObject(i);if("MonoMemo.apk".equals(x.optString("name"))){asset=x;break;}}
            if(asset==null)return R.string.update_error;
            String address=asset.getString("browser_download_url");long size=asset.getLong("size");
            if(!address.startsWith(PREFIX)||size<=0||size>LIMIT)return R.string.update_error;
            String digest=asset.optString("digest","");
            HttpURLConnection h=connect(address);MessageDigest md=MessageDigest.getInstance("SHA-256");long count=0;
            try(InputStream in=h.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){
                byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){count+=n;if(count>LIMIT||count>size)throw new IOException("Size");out.write(buf,0,n);md.update(buf,0,n);}
            }finally{h.disconnect();}
            if(count!=size)throw new IOException("Size");
            StringBuilder hex=new StringBuilder();for(byte b:md.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
            if(digest.startsWith("sha256:")&&!digest.equalsIgnoreCase("sha256:"+hex))throw new IOException("Digest");
            int status=validate(c,tmp);if(status!=R.string.update_ready)return status;
            if(!tmp.renameTo(ready))throw new IOException("Rename");
            return R.string.update_ready;
        }catch(Exception e){return R.string.update_error;}finally{tmp.delete();}
    }
    static void manual(Activity a){
        Toast.makeText(a,R.string.checking,Toast.LENGTH_SHORT).show();
        new Thread(()->{int result=check(a.getApplicationContext());a.runOnUiThread(()->{
            if(a.isFinishing()||a.isDestroyed())return;
            if(result==R.string.update_ready)promptIfReady(a);else Toast.makeText(a,result,Toast.LENGTH_LONG).show();
        });},"MonoMemoManualUpdate").start();
    }
    static void notifyReady(Context c){
        if(!Note.allowed(c))return;
        NotificationManager m=c.getSystemService(NotificationManager.class);
        m.createNotificationChannel(new NotificationChannel("updates",c.getString(R.string.update_ready),NotificationManager.IMPORTANCE_DEFAULT));
        try{m.notify(38,new Notification.Builder(c,"updates").setSmallIcon(R.drawable.ic_note).setContentTitle(c.getString(R.string.update_ready)).setContentIntent(Note.editor(c)).setAutoCancel(true).build());}catch(SecurityException ignored){}
    }
    static void promptIfReady(Activity a){
        if(dialogShown||!file(a).exists()||validate(a,file(a))!=R.string.update_ready)return;
        dialogShown=true;
        new AlertDialog.Builder(a).setMessage(R.string.update_message).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.update_install,(d,w)->install(a)).setOnDismissListener(d->dialogShown=false).show();
    }
    private static void install(Activity a){
        if(validate(a,file(a))!=R.string.update_ready)return;
        try{
            if(!a.getPackageManager().canRequestPackageInstalls()){
                Toast.makeText(a,R.string.update_permission,Toast.LENGTH_LONG).show();
                a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())));return;
            }
            Intent i=new Intent(Intent.ACTION_VIEW).setDataAndType(UpdateProvider.URI,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            a.startActivity(i);
        }catch(ActivityNotFoundException|SecurityException e){Toast.makeText(a,R.string.update_error,Toast.LENGTH_LONG).show();}
    }
}