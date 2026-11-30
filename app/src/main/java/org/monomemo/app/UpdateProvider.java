package org.monomemo.app;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;
public class UpdateProvider extends ContentProvider {
    static final Uri URI=Uri.parse("content://org.monomemo.app.updates/MonoMemo.apk");
    @Override public boolean onCreate(){return true;}
    private File file(Uri u) throws FileNotFoundException {if(!URI.equals(u))throw new FileNotFoundException();return Updates.file(getContext());}
    @Override public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new FileNotFoundException();return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.MODE_READ_ONLY);}
    @Override public String getType(Uri u){return URI.equals(u)?"application/vnd.android.package-archive":null;}
    @Override public Cursor query(Uri u,String[] projection,String selection,String[] args,String sort){
        if(!URI.equals(u))return null;
        String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;
        MatrixCursor c=new MatrixCursor(cols);Object[] row=new Object[cols.length];
        for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]="MonoMemo.apk";else if(OpenableColumns.SIZE.equals(cols[i]))row[i]=Updates.file(getContext()).length();}c.addRow(row);return c;
    }
    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}