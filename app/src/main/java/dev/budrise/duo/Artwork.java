package dev.budrise.duo;
import android.content.Context;
import java.io.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
final class Artwork {
 private static final String[] NAMES={"earbuds.png","watch.png"};
 private static final String[] HASH={"a67f5c976f5c5c3ba04d25171935155e0f0a082aff06e7cc33f9c808818eb7ee","1c6cf67b8fba10e186b0501f5d65adba2b6d2d389ae1036bd1a3f28cef54d3d1"};
 static InputStream open(Context c,String name)throws IOException{try{return c.getAssets().open(name);}catch(IOException e){return c.openFileInput(name);}}
 static void importApk(Context c,InputStream stream)throws Exception {
  if(stream==null)throw new IOException("No input");
  Map<String,byte[]> found=new HashMap<>();
  try(ZipInputStream z=new ZipInputStream(stream)){ZipEntry e;while((e=z.getNextEntry())!=null){for(int j=0;j<NAMES.length;j++){if(!e.getName().equals("res/drawable-nodpi/"+NAMES[j]))continue;ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[8192];int count;while((count=z.read(buf))!=-1){if(b.size()+count>4*1024*1024)throw new IOException("Artwork too large");b.write(buf,0,count);}byte[] data=b.toByteArray();StringBuilder hex=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(data))hex.append(String.format(Locale.ROOT,"%02x",x&255));if(!HASH[j].equals(hex.toString()))throw new IOException("Wrong image hash");found.put(NAMES[j],data);}z.closeEntry();}}
  if(found.size()!=2)throw new IOException("Missing images");
  for(String name:NAMES)try(OutputStream out=c.openFileOutput(name,Context.MODE_PRIVATE)){out.write(found.get(name));}
 }
}
