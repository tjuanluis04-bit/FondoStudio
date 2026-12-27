package com.fondostudio.app;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
public class MainActivity extends BridgeActivity {
  @Override public void onCreate(Bundle s) { registerPlugin(GalleryPlugin.class); super.onCreate(s); }
}
