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
 @Override protected void onServiceConnected(){super.onServiceConnected();connected=true;scan();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){handler.removeCallbacks(refresh);handler.post(refresh);}
 private void scan(){try{boolean open=false;for(AccessibilityWindowInfo w:getWindows()){if(w.getType()==AccessibilityWindowInfo.TYPE_INPUT_METHOD){open=true;break;}}keyboard=open;if(listener!=null)listener.run();}catch(RuntimeException e){connected=false;keyboard=false;if(listener!=null)listener.run();}}
 @Override public void onInterrupt(){}
 @Override public boolean onUnbind(android.content.Intent i){clear();return super.onUnbind(i);}
 @Override public void onDestroy(){clear();super.onDestroy();}
 private void clear(){handler.removeCallbacksAndMessages(null);connected=false;keyboard=false;if(listener!=null)listener.run();}
}