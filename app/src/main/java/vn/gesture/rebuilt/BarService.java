package vn.gesture.rebuilt;
import android.app.*;import android.app.usage.*;import android.content.*;import android.content.res.Configuration;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.os.*;import android.provider.Settings;import android.view.*;
public class BarService extends Service {
 WindowManager wm; View pill; WindowManager.LayoutParams lp; Handler h=new Handler(Looper.getMainLooper()); boolean down,held,visible=true; float x,y; int baseWidth,baseHeight; int drawWidth,drawAlpha; boolean moved,secondTap; long pendingTap,pressStart; float firstX,firstY; final Runnable expireTap=()->{pendingTap=0;}; long hiddenUntil; long last; boolean launching; int generation; final Runnable restore=()->{hiddenUntil=0;visibility();}; final Runnable launchTimeout=()->{generation++;launching=false;hiddenUntil=0;visibility();}; final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor(); long recoveryUntil; long nextUsageCheck; long detachedSince; boolean building,destroyed; final Runnable hold=()->{if(down&&!moved){cancelTap();held=true;fire("hold");}}; final Runnable idle=()->rest(); final Runnable poll=new Runnable(){public void run(){if(destroyed)return;try{visibility();recoverDetached();}catch(RuntimeException e){Config.log(BarService.this,"Poll: "+android.util.Log.getStackTraceString(e));}finally{if(!destroyed)h.postDelayed(this,SystemClock.uptimeMillis()<recoveryUntil?120:700);}}};
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){if(i!=null&&"stop".equals(i.getAction())){Config.p(this).edit().putBoolean("enabled",false).apply();stopSelf();return START_NOT_STICKY;}if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}try{foreground();wm=getSystemService(WindowManager.class);build();h.removeCallbacks(poll);h.post(poll);return START_STICKY;}catch(RuntimeException e){Config.log(this,"Service: "+android.util.Log.getStackTraceString(e));stopSelf();return START_NOT_STICKY;}}
 void foreground(){NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("bar","Thanh cử chỉ",NotificationManager.IMPORTANCE_LOW));PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,BarService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);Notification n=new Notification.Builder(this,"bar").setSmallIcon(android.R.drawable.ic_menu_search).setContentTitle("Gesture Search Rebuilt").setContentText("Thanh cử chỉ đang hoạt động").setContentIntent(open).addAction(android.R.drawable.ic_menu_close_clear_cancel,"Tắt",stop).setOngoing(true).build();startForeground(7,n);}
 boolean land(){return getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE;}
 int setting(String k,int d){return Config.n(this,land()&&Config.b(this,"land_custom",false)?k+"_land":k,d);}
 void build(){if(building||destroyed)return;building=true;try{remove();int screen=getResources().getDisplayMetrics().widthPixels;baseWidth=Math.min(screen,Config.dp(this,setting("width",108)));baseHeight=Config.dp(this,setting("thickness",4));pill=new View(this){final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG); @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float l=(getWidth()-drawWidth)/2f,t=padY();paint.setColor(Config.n(BarService.this,"color",0xFFD9D9D9));paint.setAlpha(drawAlpha*255/100);canvas.drawRoundRect(l,t,l+drawWidth,t+baseHeight,baseHeight/2f,baseHeight/2f,paint);}};pill.setContentDescription("Thanh cử chỉ");lp=new WindowManager.LayoutParams(baseWidth+padX()*2,baseHeight+padY()+bottomPad(),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;if(Build.VERSION.SDK_INT>=30)lp.setFitInsetsTypes(0);lp.y=offsetPx()-bottomPad();lp.x=Math.round(Config.n(this,"shift",0)*getResources().getDisplayMetrics().density);pill.setOnTouchListener((v,e)->touch(e));wm.addView(pill,lp);visible=true;wake();visibility();}finally{building=false;detachedSince=0;}}
 int padX(){return Math.round(Config.n(this,"touch_x",4)*getResources().getDisplayMetrics().density);}
 int padY(){return Math.round(Config.n(this,"touch_y",8)*getResources().getDisplayMetrics().density);}
 int offsetPx(){return Math.max(0,Math.round(setting("offset",12)*getResources().getDisplayMetrics().density));}
 int bottomPad(){return Math.min(padY(),offsetPx());}
 void cancelTap(){h.removeCallbacks(expireTap);pendingTap=0;secondTap=false;}
 void tap(){if("none".equals(Config.s(this,"double","selector"))){cancelTap();return;}if(secondTap){cancelTap();fire("double");}else{pendingTap=SystemClock.uptimeMillis();firstX=x;firstY=y;h.removeCallbacks(expireTap);h.postDelayed(expireTap,Config.n(this,"double_ms",300));}}
 void appearance(int width,int alpha){if(pill==null)return;drawWidth=width;drawAlpha=alpha;lp.width=width+padX()*2;lp.height=baseHeight+padY()+bottomPad();pill.invalidate();try{wm.updateViewLayout(pill,lp);}catch(RuntimeException ex){Config.log(this,"Layout: "+ex);}}
 void wake(){h.removeCallbacks(idle);appearance(baseWidth,Config.n(this,"opacity",85));h.postDelayed(idle,Config.n(this,"delay",2500));}
 void rest(){if(down)return;int width=Config.b(this,"shrink",false)?Math.max(1,baseWidth*Config.n(this,"idle_length",65)/100):baseWidth;int alpha=Config.b(this,"fade",false)?Config.n(this,"fade_level",40):Config.n(this,"opacity",85);appearance(width,alpha);}
 boolean touch(MotionEvent e){switch(e.getActionMasked()){
 case MotionEvent.ACTION_DOWN:
 if(launching)return false;
 secondTap=pendingTap!=0&&SystemClock.uptimeMillis()-pendingTap<=Config.n(this,"double_ms",300)&&Math.hypot(e.getRawX()-firstX,e.getRawY()-firstY)<=Config.dp(this,48);
 h.removeCallbacks(expireTap);pendingTap=0;down=true;held=false;moved=false;pressStart=SystemClock.uptimeMillis();x=e.getRawX();y=e.getRawY();h.removeCallbacks(idle);h.removeCallbacks(hold);h.postDelayed(hold,Config.n(this,"hold_ms",450));return true;
 case MotionEvent.ACTION_MOVE:if(Math.hypot(e.getRawX()-x,e.getRawY()-y)>Config.dp(this,Config.n(this,"hold_slop",16))){moved=true;cancelTap();h.removeCallbacks(hold);}return true;
 case MotionEvent.ACTION_UP:h.removeCallbacks(hold);if(down&&!held){if(!moved&&Math.hypot(e.getRawX()-x,e.getRawY()-y)<=Config.dp(this,Config.n(this,"hold_slop",16))){if(SystemClock.uptimeMillis()-pressStart>=Config.n(this,"hold_ms",450)){cancelTap();fire("hold");}else tap();}else cancelTap();}down=false;wake();return true;
 case MotionEvent.ACTION_POINTER_DOWN:moved=true;cancelTap();h.removeCallbacks(hold);return true;
 case MotionEvent.ACTION_CANCEL:cancelTap();down=false;h.removeCallbacks(hold);wake();return true;default:return true;}}
 View selector;
 static final String[] AI={"circle","gemini","chatgpt","claude","assistant"};
 static final String[] AI_NAMES={"Search","Gemini","ChatGPT","Claude","Mặc định"};
 boolean allowed(String a){return Config.b(this,"ai_show_"+a,true);}
 boolean validAI(String a){return java.util.Arrays.asList(AI).contains(a)&&allowed(a);}
 void closeSelector(){if(selector!=null){try{wm.removeViewImmediate(selector);}catch(RuntimeException ignored){}selector=null;}}
 void selected(String a){Config.p(this).edit().putString("ai_last",a).apply();closeSelector();h.postDelayed(()->invoke(a,""),64);}
 void choose(){if(selector!=null){closeSelector();return;}String mode=Config.s(this,"ai_mode","ask");String a=mode.equals("last")?Config.s(this,"ai_last",""):mode.equals("preferred")?Config.s(this,"ai_preferred","circle"):"";if(validAI(a)){invoke(a,"");return;}showSelector();}
 void showSelector(){if(selector!=null||pill==null)return;try{
 android.widget.LinearLayout panel=new android.widget.LinearLayout(this);panel.setOrientation(1);int p=Config.dp(this,12);panel.setPadding(p,p,p,p);GradientDrawable bg=new GradientDrawable();bg.setColor(0xFF252525);bg.setCornerRadius(Config.dp(this,22));panel.setBackground(bg);panel.setElevation(Config.dp(this,8));
 android.widget.TextView title=new android.widget.TextView(this);title.setText("Trợ lý AI");title.setTextColor(0xFFF5F5F5);title.setTextSize(16);panel.addView(title);
 android.widget.LinearLayout row=new android.widget.LinearLayout(this);row.setGravity(Gravity.CENTER);panel.addView(row);
 for(int i=0;i<AI.length;i++){final String key=AI[i];if(!allowed(key))continue;android.widget.Button button=new android.widget.Button(this);button.setText(AI_NAMES[i]);button.setAllCaps(false);button.setTextSize(12);button.setTextColor(0xFFF5F5F5);button.setMinWidth(0);button.setMinimumWidth(0);button.setPadding(0,0,0,0);row.addView(button,new android.widget.LinearLayout.LayoutParams(0,Config.dp(this,52),1));button.setOnClickListener(v->selected(key));}
 android.widget.TextView footer=new android.widget.TextView(this);footer.setText("Cài đặt trợ lý • "+Actions.activeLabel(this));footer.setTextColor(0xFFBFC7D5);footer.setTextSize(12);footer.setPadding(0,p,0,p);panel.addView(footer);footer.setOnClickListener(v->{closeSelector();Actions.launch(this,new Intent(Settings.ACTION_VOICE_INPUT_SETTINGS));});
 panel.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_OUTSIDE){closeSelector();return true;}return false;});
 int width=Math.min(Config.dp(this,360),getResources().getDisplayMetrics().widthPixels-Config.dp(this,24));WindowManager.LayoutParams w=new WindowManager.LayoutParams(width,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);w.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;if(Build.VERSION.SDK_INT>=30)w.setFitInsetsTypes(0);w.y=offsetPx()+baseHeight+padY()+Config.dp(this,12);wm.addView(panel,w);selector=panel;
 }catch(RuntimeException e){Config.log(this,"AI selector: "+e);closeSelector();}}
 void fire(String gesture){
 if(!gesture.equals("hold")&&!gesture.equals("double"))return;
 String a=Config.s(this,gesture,gesture.equals("double")?"selector":"circle");if(a.equals("none")||pill==null)return;
 long now=SystemClock.uptimeMillis();if(launching||now-last<80)return;last=now;
 if(Config.b(this,"haptics",true))pill.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
 String pkg=Config.s(this,gesture+"_pkg","");if(a.equals("selector")){choose();return;}if(a.equals("selector_always")){showSelector();return;}invoke(a,pkg);
 }
 void invoke(String a,String pkg){if(pill==null||launching)return;long now=SystemClock.uptimeMillis();
 if(!a.equals("circle")&&!a.equals("gemini")&&!a.equals("chatgpt")&&!a.equals("claude")&&!a.equals("assistant")){try{Actions.run(this,a,pkg);}catch(RuntimeException e){Config.log(this,"Action: "+e);}return;}
 launching=true;recoveryUntil=now+5000;hiddenUntil=now+1500;h.removeCallbacks(restore);h.removeCallbacks(launchTimeout);pill.setVisibility(View.INVISIBLE);visible=false;
 final int token=++generation;
 h.postDelayed(launchTimeout,1500);
 h.postDelayed(()->{if(token!=generation||pill==null)return;try{worker.execute(()->{boolean ok=false;try{ok=a.equals("circle")?Actions.circle(this):Actions.assist(this,a);}catch(Throwable e){Config.log(this,"Circle: "+e);}final boolean success=ok;h.post(()->{if(token!=generation||pill==null)return;h.removeCallbacks(launchTimeout);launching=false;hiddenUntil=SystemClock.uptimeMillis()+Config.n(this,"restore_ms",120);h.removeCallbacks(restore);h.postDelayed(restore,Math.max(0,hiddenUntil-SystemClock.uptimeMillis()));if(!success)android.widget.Toast.makeText(this,"Không gọi được trợ lý. Kiểm tra trợ lý mặc định hoặc nhật ký.",android.widget.Toast.LENGTH_LONG).show();});});}catch(RuntimeException e){Config.log(this,"Circle worker: "+e);launching=false;hiddenUntil=0;visibility();}},32);
 }
 void visibility(){if(pill==null)return;boolean show=SystemClock.uptimeMillis()>=hiddenUntil&&!(land()&&Config.b(this,"hide_land",false));if(show&&Config.b(this,"hide_apps",false)){if(SystemClock.uptimeMillis()>=nextUsageCheck){nextUsageCheck=SystemClock.uptimeMillis()+700;try{UsageStatsManager m=getSystemService(UsageStatsManager.class);long now=System.currentTimeMillis();UsageEvents es=m.queryEvents(now-10000,now);UsageEvents.Event e=new UsageEvents.Event();while(es.hasNextEvent()){es.getNextEvent(e);if(e.getEventType()==UsageEvents.Event.ACTIVITY_RESUMED)foregroundPkg=e.getPackageName();}}catch(RuntimeException ignored){}}show=!Config.p(this).getStringSet("hidden",java.util.Collections.emptySet()).contains(foregroundPkg);}if(!show){if(visible){cancelTap();pill.setVisibility(View.INVISIBLE);visible=false;}}else if(!visible||pill.getVisibility()!=View.VISIBLE){pill.setVisibility(View.VISIBLE);pill.invalidate();visible=true;}}
 void recoverDetached(){
 if(building||destroyed||launching||!Config.b(this,"enabled",false)||!Settings.canDrawOverlays(this)){detachedSince=0;return;}
 if(pill!=null&&pill.isAttachedToWindow()){detachedSince=0;return;}
 long now=SystemClock.uptimeMillis();if(detachedSince==0){detachedSince=now;return;}if(now-detachedSince<2000)return;
 detachedSince=now;try{build();}catch(RuntimeException e){Config.log(this,"Recovery: "+android.util.Log.getStackTraceString(e));}
 }
 String foregroundPkg="";
 void remove(){closeSelector();generation++;launching=false;h.removeCallbacks(launchTimeout);h.removeCallbacks(restore);hiddenUntil=0;cancelTap();h.removeCallbacks(hold);h.removeCallbacks(idle);down=false;if(pill!=null){try{wm.removeViewImmediate(pill);}catch(RuntimeException ignored){}pill=null;}}
 public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);try{build();}catch(RuntimeException e){Config.log(this,"Config: "+e);}}
 public void onDestroy(){destroyed=true;h.removeCallbacksAndMessages(null);remove();worker.shutdownNow();super.onDestroy();}
}
