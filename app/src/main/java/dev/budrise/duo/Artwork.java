package dev.budrise.duo;
import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import java.io.*;
final class Artwork {
 static String custom(String address){return "custom_"+address.replaceAll("[^A-Za-z0-9]","")+".png";}
 static Bitmap bitmap(Context c,String kind,String address){
  if(address!=null&&!address.isEmpty()){try(InputStream in=c.openFileInput(custom(address))){Bitmap b=BitmapFactory.decodeStream(in);if(b!=null)return b;}catch(IOException ignored){}}
  try(InputStream in=c.getAssets().open(kind+".png")){return BitmapFactory.decodeStream(in);}catch(IOException ignored){return null;}
 }
 static Bitmap popupBitmap(Context c,String kind,String address){
  // Custom photos retain their original framing; only default earbuds get a tighter crop.
  if("earbuds".equals(kind)&&(address==null||address.isEmpty()||!c.getFileStreamPath(custom(address)).exists())){
   try(InputStream in=c.getAssets().open("earbuds_popup.png")){Bitmap b=BitmapFactory.decodeStream(in);if(b!=null)return b;}catch(IOException ignored){}
  }
  return bitmap(c,kind,address);
 }
 static void save(Context c,String address,Uri uri)throws IOException{
  Bitmap b=ImageDecoder.decodeBitmap(ImageDecoder.createSource(c.getContentResolver(),uri),(decoder,info,src)->{int w=info.getSize().getWidth(),h=info.getSize().getHeight();float scale=Math.min(1f,1200f/Math.max(w,h));decoder.setTargetSize(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)));decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);});
  try(OutputStream out=c.openFileOutput(custom(address),Context.MODE_PRIVATE)){if(!b.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Image save failed");}
 }
}
