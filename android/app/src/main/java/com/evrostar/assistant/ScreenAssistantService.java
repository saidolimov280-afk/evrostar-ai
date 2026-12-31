package com.evrostar.assistant;
import android.accessibilityservice.AccessibilityService;
import android.graphics.PixelFormat;
import android.content.Intent;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
public class ScreenAssistantService extends AccessibilityService {
 private WindowManager wm; private TextView bubble;
 @Override public void onServiceConnected(){super.onServiceConnected();wm=(WindowManager)getSystemService(WINDOW_SERVICE);bubble=new TextView(this);bubble.setText("E");bubble.setTextColor(Color.WHITE);bubble.setTextSize(20);bubble.setTypeface(Typeface.DEFAULT,Typeface.BOLD);bubble.setGravity(Gravity.CENTER);GradientDrawable bg=new GradientDrawable();bg.setColor(Color.rgb(0,145,190));bg.setShape(GradientDrawable.OVAL);bg.setStroke(2,Color.WHITE);bubble.setBackground(bg);bubble.setOnClickListener(v->translate());WindowManager.LayoutParams p=new WindowManager.LayoutParams(dp(54),dp(54),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);p.gravity=Gravity.RIGHT|Gravity.CENTER_VERTICAL;p.x=dp(12);wm.addView(bubble,p);}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){} @Override public void onInterrupt(){}
 private void translate(){AccessibilityNodeInfo root=getRootInActiveWindow();StringBuilder b=new StringBuilder();if(root!=null)collect(root,b);String s=b.toString().trim();if(s.isEmpty())s="Дар экран матни хондашаванда ёфт нашуд.";if(s.length()>9000)s=s.substring(0,9000);Intent i=new Intent(this,MainActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);i.setAction(MainActivity.ACTION_TRANSLATE_SCREEN);i.putExtra(MainActivity.EXTRA_SCREEN_TEXT,s);startActivity(i);}
 private void collect(AccessibilityNodeInfo n,StringBuilder b){if(n==null||b.length()>9000)return;CharSequence t=n.getText();if(t!=null&&t.length()>0)b.append(t).append('\n');CharSequence d=n.getContentDescription();if(d!=null&&d.length()>0)b.append(d).append('\n');for(int x=0;x<n.getChildCount();x++)collect(n.getChild(x),b);}
 @Override public void onDestroy(){if(wm!=null&&bubble!=null)try{wm.removeView(bubble);}catch(Exception ignored){}super.onDestroy();}
}