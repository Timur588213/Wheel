package com.timur588213.wheel;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class ClassicActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(new WheelView());
    }

    private class WheelView extends View {
        private final Paint p = new Paint(3);
        private final ArrayList<String> items = new ArrayList<String>();
        private final int[] colors = new int[] {
            Color.rgb(244,67,54), Color.rgb(255,152,0),
            Color.rgb(255,235,59), Color.rgb(76,175,80),
            Color.rgb(0,188,212), Color.rgb(33,150,243),
            Color.rgb(103,58,183), Color.rgb(233,30,99)
        };
        private final Handler handler = new Handler();
        private final SharedPreferences prefs;
        private float angle = 0f;
        private float startAngle = 0f;
        private float spinFrom = 0f;
        private long spinStart = 0L;
        private boolean spinning = false;
        private String result = "";
        private float wheelCx, wheelCy, radius;\n        private float uiScale = 1f;\n        private float textScale = 1f;
        private RectF wheelRect = new RectF();

        WheelView() {
            super(ClassicActivity.this);
            prefs = getSharedPreferences("wheel_classic", 0);
            String saved = prefs.getString("items", "Minecraft\nRoblox\nPizza\nTea");
            items.addAll(Arrays.asList(saved.split("\n")));
            if (items.size() == 0) {
                items.add("Minecraft"); items.add("Roblox");
            }
            setFocusable(true);
        }

        private void save() {
            StringBuilder b = new StringBuilder();
            for (int i=0; i<items.size(); i++) {
                if (i>0) b.append('\n');
                b.append(items.get(i));
            }
            prefs.edit().putString("items", b.toString()).commit();
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();
            c.drawColor(Color.rgb(245,245,245));
            p.setColor(Color.rgb(65,65,65)); p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(25 * textScale); p.setFakeBoldText(true);
            c.drawText("Колесо фортуны", w/2, 38, p);
            wheelCx = w/2; wheelCy = h*0.39f;
            radius = Math.min(w*0.39f, h*0.29f);
            wheelRect.set(wheelCx-radius, wheelCy-radius, wheelCx+radius, wheelCy+radius);
            if (items.size() > 0) {
                float sweep = 360f/items.size();
                for (int i=0; i<items.size(); i++) {
                    p.setColor(colors[i%colors.length]);
                    c.drawArc(wheelRect, angle+i*sweep, sweep+1f, true, p);
                    c.save();
                    c.rotate(angle+(i+0.5f)*sweep, wheelCx, wheelCy);
                    p.setColor(Color.WHITE); p.setTextSize(Math.max(11f * textScale, Math.min(17f * textScale, radius*0.13f)));
                    p.setFakeBoldText(true); p.setTextAlign(Paint.Align.RIGHT);
                    String label=items.get(i);
                    if (label.length()>16) label=label.substring(0,15)+"…";
                    c.drawText(label, wheelCx+radius*0.88f, wheelCy+5f, p);
                    c.restore();
                }
            }
            p.setColor(Color.WHITE); c.drawCircle(wheelCx,wheelCy,Math.max(12f,radius*0.12f),p);
            p.setColor(Color.DKGRAY); c.drawCircle(wheelCx,wheelCy,Math.max(5f,radius*0.055f),p);
            p.setColor(Color.rgb(60,60,60));
            c.drawText("▼", wheelCx, wheelCy-radius-4, p);

            float top = h*0.72f;
            drawButton(c, w*0.08f, top, w*0.92f, top+48, "КРУТИТЬ");
            drawButton(c, w*0.08f, top+58, w*0.47f, top+104, "ДОБАВИТЬ");
            drawButton(c, w*0.53f, top+58, w*0.92f, top+104, "СПИСОК / УДАЛИТЬ");
            p.setColor(Color.DKGRAY); p.setTextSize(16); p.setFakeBoldText(false);
            String line = result.length()==0 ? "Вариантов: "+items.size() : "Результат: "+result;
            c.drawText(line, w/2, Math.min(h-15, top+132), p);
        }

        private void drawButton(Canvas c,float l,float t,float r,float b,String text) {
            p.setColor(Color.rgb(66,133,244)); c.drawRoundRect(new RectF(l,t,r,b),7,7,p);
            p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(16 * textScale); p.setFakeBoldText(true);
            c.drawText(text,(l+r)/2,(t+b)/2+5 * uiScale,p);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction()!=MotionEvent.ACTION_UP) return true;
            float x=e.getX(), y=e.getY(), w=getWidth(), h=getHeight();
            float top=h*0.72f;
            if (y>=top && y<=top+48 && x>w*0.08f && x<w*0.92f) spin();
            else if (y>=top+58 && y<=top+104) {
                if (x<w*0.5f) addItem(); else manageItems();
            }
            return true;
        }

        private void spin() {
            if (spinning || items.size()<2) {
                if(items.size()<2) Toast.makeText(ClassicActivity.this,"Добавьте хотя бы два варианта",Toast.LENGTH_SHORT).show();
                return;
            }
            spinning=true; result="";
            spinFrom=angle; spinStart=System.currentTimeMillis();
            final float total=1440f+new Random().nextInt(1080);
            handler.post(new Runnable() {
                public void run() {
                    float t=(System.currentTimeMillis()-spinStart)/2600f;
                    if(t>=1f) {
                        angle=(spinFrom+total)%360f; spinning=false;
                        float pos=(270f-angle+360f)%360f;
                        int index=(int)(pos/(360f/items.size()));
                        if(index>=items.size()) index=items.size()-1;
                        result=items.get(index);
                        Toast.makeText(ClassicActivity.this,"Выпало: "+result,Toast.LENGTH_LONG).show();
                        invalidate(); return;
                    }
                    float eased=1f-(1f-t)*(1f-t)*(1f-t);
                    angle=(spinFrom+total*eased)%360f;
                    invalidate(); handler.postDelayed(this,16);
                }
            });
        }

        private void addItem() {
            final EditText input=new EditText(ClassicActivity.this);
            input.setSingleLine(true);
            new AlertDialog.Builder(ClassicActivity.this)
                .setTitle("Новый вариант").setView(input)
                .setPositiveButton("Добавить",new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d,int which) {
                        String value=input.getText().toString().trim();
                        if(value.length()>0 && items.size()<100) { items.add(value); save(); invalidate(); }
                        else Toast.makeText(ClassicActivity.this,"Нужно слово; максимум 100 вариантов",Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("Отмена",null).show();
        }


        private void manageItems() {
            if (items.size() == 0) {
                Toast.makeText(ClassicActivity.this,"Список пуст. Добавьте вариант.",Toast.LENGTH_SHORT).show();
                return;
            }
            final String[] labels = items.toArray(new String[items.size()]);
            new AlertDialog.Builder(ClassicActivity.this)
                .setTitle("Выберите вариант для удаления")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, final int which) {
                        if (which < 0 || which >= items.size()) return;
                        final String selected = items.get(which);
                        new AlertDialog.Builder(ClassicActivity.this)
                            .setTitle("Удалить вариант?")
                            .setMessage(selected)
                            .setPositiveButton("Удалить", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface d, int w) {
                                    if (which < items.size() && items.get(which).equals(selected)) {
                                        items.remove(which);
                                    } else {
                                        items.remove(selected);
                                    }
                                    if (selected.equals(result)) result = "";
                                    save();
                                    invalidate();
                                }
                            })
                            .setNegativeButton("Отмена", null)
                            .show();
                    }
                })
                .setNegativeButton("Закрыть", null)
                .show();
        }

        private void removeResult() {
            if(result.length()==0) {
                Toast.makeText(ClassicActivity.this,"Сначала крутаните колесо",Toast.LENGTH_SHORT).show(); return;
            }
            items.remove(result); save(); result=""; invalidate();
        }
    }
}