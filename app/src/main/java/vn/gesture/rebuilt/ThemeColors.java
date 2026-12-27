package vn.gesture.rebuilt;
import android.content.Context;import android.graphics.*;import android.content.res.Configuration;
final class ThemeColors {
 static final String[] NAMES={"Mặc định","Trắng khói","Bạc","Mint","Sky","Lavender","Hồng","Cam","Vàng","Kẹo ngọt","Kỳ lân","Lá phong","Sushi","Tên lửa","Kẹo mút","Đại dương","Cực quang","Hoàng hôn"};
 static final int[] START={0xffd9d9d9,0xfff5f5f5,0xffbdbdbd,0xff69e5c4,0xff79c9ff,0xffb2a1ff,0xffff85b2,0xffff995c,0xffffd363,0xffffa8ca,0xffea64dc,0xffd64c7f,0xffff8079,0xffffcb45,0xffff758d,0xff4de1ec,0xff76f3a7,0xffff9e65};
 static final int[] END={0xffd9d9d9,0xfff5f5f5,0xffbdbdbd,0xff69e5c4,0xff79c9ff,0xffb2a1ff,0xffff85b2,0xffff995c,0xffffd363,0xff36d9ed,0xff9665ed,0xfff0ba42,0xffffc080,0xffa275e8,0xff8c86f0,0xff7c9cff,0xff729fff,0xffee78bc};
 static void draw(Context c,Canvas canvas,Paint p,float x,float y,float w,float h,int alpha){
 int start=Config.n(c,"color",0xffd9d9d9),end=Config.n(c,"theme_end",start);
 if(Config.b(c,"adaptive_color",false)){boolean dark=(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;start=end=dark?0xffd9d9d9:0xff353535;}
 String mode=Config.s(c,"clarity","balanced");int opacity=Math.max(0,Math.min(255,alpha*255/100));
 p.setShader(null);p.setStyle(Paint.Style.FILL);float radius=h/2f;
 if(!mode.equals("soft")){p.setColor(0xff171717);p.setAlpha(opacity);canvas.drawRoundRect(x,y,x+w,y+h,radius,radius,p);}
 float inset=mode.equals("sharp")?Math.min(h/4f,1.5f):mode.equals("balanced")?Math.min(h/5f,0.8f):0;
 p.setColor(start);if(start!=end&&w>0)p.setShader(new LinearGradient(x,y,x+w,y,start,end,Shader.TileMode.CLAMP));p.setAlpha(opacity);
 canvas.drawRoundRect(x+inset,y+inset,x+w-inset,y+h-inset,Math.max(0,radius-inset),Math.max(0,radius-inset),p);p.setShader(null);
 }
}