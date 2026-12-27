package com.fondostudio.app;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.*;

@CapacitorPlugin(name = "Gallery")
public class GalleryPlugin extends Plugin {
  @PluginMethod
  public void save(PluginCall call) {
    if (Build.VERSION.SDK_INT < 29) { call.reject("Android antiguo"); return; }
    ContentResolver r = getContext().getContentResolver();
    Uri uri = null;
    try {
      File src = new File(Uri.parse(call.getString("path")).getPath());
      ContentValues v = new ContentValues();
      v.put(MediaStore.MediaColumns.DISPLAY_NAME, src.getName());
      boolean img = src.getName().endsWith(".jpg");
      v.put(MediaStore.MediaColumns.MIME_TYPE, img ? "image/jpeg" : "video/mp4");
      v.put(MediaStore.MediaColumns.RELATIVE_PATH, img ? "Pictures/FondoStudio" : "Movies/FondoStudio");
      v.put(MediaStore.MediaColumns.IS_PENDING, 1);
      uri = r.insert(img ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI : MediaStore.Video.Media.EXTERNAL_CONTENT_URI, v);
      try (InputStream in = new FileInputStream(src); OutputStream out = r.openOutputStream(uri)) {
        byte[] b = new byte[65536]; int n;
        while ((n = in.read(b)) > 0) out.write(b, 0, n);
      }
      v.clear(); v.put(MediaStore.MediaColumns.IS_PENDING, 0);
      r.update(uri, v, null, null);
      call.resolve();
    } catch (Exception e) {
      if (uri != null) r.delete(uri, null, null);
      call.reject(e.getMessage());
    }
  }
}
