package com.asif.deutschly;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
public class FileServeProvider extends ContentProvider {
 public boolean onCreate(){return true;}
 public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
  File f=new File(getContext().getCacheDir(),uri.getLastPathSegment());
  return ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY); }
 public String getType(Uri uri){return "application/vnd.android.package-archive";}
 public Cursor query(Uri u,String[] p,String s,String[] a,String o){return null;}
 public Uri insert(Uri u,ContentValues v){return null;}
 public int delete(Uri u,String s,String[] a){return 0;}
 public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
}
