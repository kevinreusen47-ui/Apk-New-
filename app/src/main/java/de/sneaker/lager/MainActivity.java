package de.sneaker.lager;

import android.app.*;
import android.os.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.*;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
 SQLiteDatabase db; LinearLayout list,root; TextView stats; int photoId=0; String photo="";
 int navy=Color.rgb(24,38,67), blue=Color.rgb(42,95,174);
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density);}
 TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(navy);t.setPadding(dp(10),dp(8),dp(10),dp(8));return t;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(navy);db=openOrCreateDatabase("sneaker.db",MODE_PRIVATE,null);db.execSQL("CREATE TABLE IF NOT EXISTS shoes(id INTEGER PRIMARY KEY AUTOINCREMENT,brand TEXT,model TEXT,shoeSize TEXT,condition TEXT,buy REAL,sell REAL,status TEXT,delivery TEXT,notes TEXT,photo TEXT)");show();}
 void show(){root=column();root.setBackgroundColor(Color.rgb(244,247,251));setContentView(root);
 LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(16),dp(8),dp(16),dp(8));bar.setBackgroundColor(navy);
 TextView title=text("SNEAKER  /  LAGER",23);title.setTextColor(-1);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
 Button add=button("+ Sneaker anlegen");bar.addView(add);add.setOnClickListener(v->edit(-1));root.addView(bar);
 stats=text("",16);root.addView(stats);ScrollView sc=new ScrollView(this);list=column();list.setPadding(dp(12),0,dp(12),dp(16));sc.addView(list);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));refresh();}
 void refresh(){list.removeAllViews();Cursor c=db.rawQuery("SELECT id,brand,model,shoeSize,condition,buy,sell,status,delivery,photo FROM shoes ORDER BY id DESC",null);
 int total=0,sold=0;double cost=0,expected=0;
 while(c.moveToNext()){total++;int id=c.getInt(0);String brand=c.getString(1),model=c.getString(2),size=c.getString(3),condition=c.getString(4),status=c.getString(7),delivery=c.getString(8),img=c.getString(9);double buy=c.getDouble(5),sell=c.getDouble(6);cost+=buy;expected+=sell;if("Verkauft".equals(status))sold++;
 LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(10),dp(8),dp(10),dp(8));card.setBackgroundColor(-1);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(106));cp.bottomMargin=dp(8);list.addView(card,cp);
 ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.CENTER_CROP);if(img!=null&&!img.isEmpty()){try{image.setImageBitmap(BitmapFactory.decodeFile(img));}catch(Exception e){}}else image.setImageResource(android.R.drawable.ic_menu_gallery);card.addView(image,new LinearLayout.LayoutParams(dp(110),dp(90)));
 LinearLayout info=column();card.addView(info,new LinearLayout.LayoutParams(0,-2,1));info.addView(text(brand+"  "+model+"   |   EU "+size,19));info.addView(text(condition+"   •   "+status+"   •   "+delivery,13));info.addView(text(String.format(java.util.Locale.GERMANY,"EK %.2f €   |   VK %.2f €   |   Marge %.2f €",buy,sell,sell-buy),14));
 Button edit=button("Bearbeiten");card.addView(edit);edit.setOnClickListener(v->edit(id));
 }c.close();stats.setText(String.format(java.util.Locale.GERMANY,"%d Paar im System   •   %d verkauft   •   Einkauf %.2f €   •   Zielverkauf %.2f €",total,sold,cost,expected));if(total==0)list.addView(text("Noch keine Sneaker erfasst. Tippe auf + Sneaker anlegen.",18));}
 EditText field(LinearLayout l,String hint,String value,boolean numeric){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setText(value==null?"":value);if(numeric)e.setInputType(8194);l.addView(e);return e;}
 Spinner spinner(LinearLayout l,String[] values,String selected){Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);s.setAdapter(a);int index=Arrays.asList(values).indexOf(selected);s.setSelection(Math.max(0,index));l.addView(s);return s;}
 String val(Cursor c,int n){String v=c.getString(n);return v==null?"":v;}
 void edit(int id){String[] values={"","","","","0","0","Auf Lager","Noch offen","",""};if(id!=-1){Cursor c=db.rawQuery("SELECT brand,model,shoeSize,condition,buy,sell,status,delivery,notes,photo FROM shoes WHERE id=?",new String[]{""+id});if(c.moveToFirst())for(int i=0;i<10;i++)values[i]=val(c,i);c.close();}
 photo=values[9];ScrollView sc=new ScrollView(this);LinearLayout form=column();form.setPadding(dp(18),dp(8),dp(18),dp(8));sc.addView(form);
 EditText brand=field(form,"Marke (z.B. New Balance)",values[0],false),model=field(form,"Modell",values[1],false),size=field(form,"EU Schuhgröße",values[2],false);
 form.addView(text("Zustand",14));Spinner condition=spinner(form,new String[]{"Sehr gut","Gut","Akzeptabel","Neu"},values[3]);EditText buy=field(form,"Einkaufspreis €",values[4],true),sell=field(form,"Verkaufspreis €",values[5],true);
 form.addView(text("Warenstatus",14));Spinner status=spinner(form,new String[]{"Auf Lager","Aufbereitung","Inseriert","Reserviert","Verkauft","Abgeschlossen"},values[6]);form.addView(text("Übergabe",14));Spinner delivery=spinner(form,new String[]{"Noch offen","Versenden","Abholung","Versendet","Abgeholt"},values[7]);
 EditText notes=field(form,"Notizen",values[8],false);Button pic=button(photo.isEmpty()?"Foto auswählen":"Foto vorhanden – ändern");form.addView(pic);pic.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");startActivityForResult(i,1);});
 AlertDialog d=new AlertDialog.Builder(this).setTitle(id<0?"Sneaker anlegen":"Sneaker bearbeiten").setView(sc).setNegativeButton("Abbrechen",null).setPositiveButton("Speichern",null).create();if(id>=0)d.setButton(-3,"Löschen",(DialogInterface.OnClickListener)null);
 d.setOnShowListener(v->{d.getButton(-1).setOnClickListener(w->{try{android.content.ContentValues cv=new android.content.ContentValues();cv.put("brand",brand.getText().toString());cv.put("model",model.getText().toString());cv.put("shoeSize",size.getText().toString());cv.put("condition",condition.getSelectedItem().toString());cv.put("buy",Double.parseDouble(buy.getText().toString().replace(",",".")));cv.put("sell",Double.parseDouble(sell.getText().toString().replace(",",".")));cv.put("status",status.getSelectedItem().toString());cv.put("delivery",delivery.getSelectedItem().toString());cv.put("notes",notes.getText().toString());cv.put("photo",photo);if(id<0)db.insert("shoes",null,cv);else db.update("shoes",cv,"id=?",new String[]{""+id});d.dismiss();refresh();}catch(Exception e){Toast.makeText(this,"Bitte gültige Preise eingeben",Toast.LENGTH_LONG).show();}});if(id>=0)d.getButton(-3).setOnClickListener(w->new AlertDialog.Builder(this).setMessage("Sneaker wirklich löschen?").setNegativeButton("Abbrechen",null).setPositiveButton("Löschen",(a,b)->{db.delete("shoes","id=?",new String[]{""+id});d.dismiss();refresh();}).show());});d.show();}
 protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==1&&result==RESULT_OK&&data!=null){try{InputStream in=getContentResolver().openInputStream(data.getData());Bitmap bmp=BitmapFactory.decodeStream(in);in.close();if(bmp==null)return;int w=bmp.getWidth(),h=bmp.getHeight();float scale=Math.min(1f,1000f/Math.max(w,h));Bitmap scaled=Bitmap.createScaledBitmap(bmp,(int)(w*scale),(int)(h*scale),true);File f=new File(getFilesDir(),"shoe_"+System.currentTimeMillis()+".jpg");FileOutputStream out=new FileOutputStream(f);scaled.compress(Bitmap.CompressFormat.JPEG,82,out);out.close();photo=f.getAbsolutePath();Toast.makeText(this,"Foto ausgewählt – jetzt speichern",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Foto konnte nicht geladen werden",Toast.LENGTH_LONG).show();}}}
}
