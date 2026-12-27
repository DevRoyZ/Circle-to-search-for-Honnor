package vn.gesture.rebuilt;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityWindowInfo;
import android.os.Handler;
import android.os.Looper;
public class KeyboardObserver extends AccessibilityService {
 static volatile boolean connected=false, keyboard=false;
 static Runnable listener;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable refresh=()->scan();
 private final Runnable periodic=new Runnable(){public void run(){if(!connected)return;scan();handler.postDelayed(this,250);}};
 @Override protected void onServiceConnected(){super.onServiceConnected();connected=true;scan();handler.removeCallbacks(periodic);handler.post(periodic);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){handler.removeCallbacks(refresh);handler.post(refresh);}
 private void scan(){try{boolean open=false;for(AccessibilityWindowInfo w:getWindows()){if(w.getType()==AccessibilityWindowInfo.TYPE_INPUT_METHOD){android.graphics.Rect bounds=new android.graphics.Rect();w.getBoundsInScreen(bounds);if(!bounds.isEmpty()){open=true;break;}}}boolean changed=keyboard!=open;keyboard=open;if(changed&&listener!=null)listener.run();}catch(RuntimeException e){keyboard=false;if(listener!=null)listener.run();}}
 @Override public void onInterrupt(){}
 @Override public boolean onUnbind(android.content.Intent i){clear();return super.onUnbind(i);}
 @Override public void onDestroy(){clear();super.onDestroy();}
 private void clear(){handler.removeCallbacksAndMessages(null);connected=false;keyboard=false;if(listener!=null)listener.run();}
}