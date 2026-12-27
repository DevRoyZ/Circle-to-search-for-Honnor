package vn.gesture.rebuilt;
import android.app.Activity;import android.os.Bundle;
public class LaunchActivity extends Activity {protected void onCreate(Bundle b){super.onCreate(b);Actions.run(this,getIntent().getStringExtra("action")==null?"circle":getIntent().getStringExtra("action"),"");finish();}}
