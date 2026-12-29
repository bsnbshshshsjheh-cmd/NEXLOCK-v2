package com.nexlock.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.provider.Settings;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.graphics.drawable.Drawable;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREF="nex";
    private static final int BG=Color.rgb(5,8,23), PANEL=Color.rgb(12,19,48);
    private static final int CYAN=Color.rgb(0,205,255), BLUE=Color.rgb(0,100,255);
    private static final int PURPLE=Color.rgb(132,35,255), WHITE=Color.WHITE;
    private LinearLayout root, appList;
    private TextView permissionStatus, pinStatus;
    private final ArrayList<AppInfo> apps=new ArrayList<>();

    static class AppInfo {
        String label, pkg; Drawable icon;
        AppInfo(String l,String p,Drawable d){label=l;pkg=p;icon=d;}
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        render();
        if (getPrefs().getString("pin","").isEmpty()) showPinDialog(true);
    }

    android.content.SharedPreferences getPrefs(){return getSharedPreferences(PREF,MODE_PRIVATE);}

    GradientDrawable shape(int color,int stroke,int radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke);
        return d;
    }
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    TextView button(String text){
        TextView t=label(text,16,WHITE,true);t.setGravity(Gravity.CENTER);
        t.setBackground(shape(Color.rgb(12,74,158),CYAN,14));pad(t,16,14,16,14);
        return t;
    }
    void render(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        root=column();root.setBackgroundColor(BG);pad(root,18,18,18,24);
        scroll.addView(root);
        LinearLayout header=row();
        TextView brand=label("NEXLOCK",30,CYAN,true);
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView gear=label("⚙",29,WHITE,true);gear.setGravity(Gravity.CENTER);header.addView(gear);
        gear.setOnClickListener(v->showSettings());
        root.addView(header);
        root.addView(label("APP LOCK & PRIVACY PROTECTION",11,Color.LTGRAY,false));
        gap(root,22);

        LinearLayout hero=column();hero.setGravity(Gravity.CENTER);pad(hero,18,22,18,20);
        hero.setBackground(shape(Color.rgb(9,20,57),PURPLE,22));
        TextView shield=label("◈",66,CYAN,true);shield.setGravity(Gravity.CENTER);hero.addView(shield);
        TextView safe=label(isServiceEnabled()?"✓  PERLINDUNGAN SIAP":"⚠  PERLU AKTIVASI IZIN",18,WHITE,true);
        safe.setGravity(Gravity.CENTER);hero.addView(safe);
        TextView hint=label("Lindungi aplikasi pilihan dengan PIN NEXLOCK",12,Color.LTGRAY,false);
        hint.setGravity(Gravity.CENTER);hero.addView(hint);
        root.addView(hero);gap(root,18);

        TextView manage=button("🔒   KELOLA APLIKASI TERKUNCI     ›");
        root.addView(manage);manage.setOnClickListener(v->{
            if(appList!=null) appList.requestFocus();
            Toast.makeText(this,"Pilih aplikasi pada daftar di bawah",Toast.LENGTH_SHORT).show();
        });
        gap(root,22);

        LinearLayout titleRow=row();
        titleRow.addView(label("APLIKASI TERPASANG",17,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView refresh=label("↻ Muat ulang",13,CYAN,true);titleRow.addView(refresh);
        refresh.setOnClickListener(v->loadApps());
        root.addView(titleRow);
        root.addView(label("Aktifkan tombol untuk meminta PIN saat aplikasi dibuka.",11,Color.LTGRAY,false));
        gap(root,10);

        appList=column();appList.setBackground(shape(PANEL,Color.rgb(36,61,130),18));pad(appList,12,8,12,8);
        root.addView(appList);
        loadApps();

        gap(root,18);
        TextView perm=button(isServiceEnabled()?"✓  IZIN PENGUNCI AKTIF  •  KELOLA":"AKTIFKAN IZIN AKSESIBILITAS");
        root.addView(perm);
        perm.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        gap(root,10);
        TextView usage=label("NEXLOCK menggunakan layanan Aksesibilitas untuk mendeteksi aplikasi yang kamu pilih. Aktifkan NEXLOCK secara manual di Pengaturan Android. Layanan ini tidak membaca isi layar.",11,Color.LTGRAY,false);
        root.addView(usage);
        gap(root,18);

        LinearLayout actions=row();
        TextView pin=button("⚙  PENGATURAN PIN");actions.addView(pin,new LinearLayout.LayoutParams(0,-2,1));
        View spacer=new View(this);actions.addView(spacer,new LinearLayout.LayoutParams(dp(8),1));
        TextView about=button("ⓘ  TENTANG");actions.addView(about,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(actions);
        pin.setOnClickListener(v->showPinDialog(false));
        about.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("NEXLOCK 2.0")
            .setMessage("NEXLOCK adalah pengunci aplikasi lokal. PIN disimpan pada preferensi privat aplikasi. Versi ini belum menyediakan biometrik atau perlindungan terhadap pencopotan paksa.")
            .setPositiveButton("TUTUP",null).show());
        gap(root,24);
        TextView footer=label("NEXLOCK  •  YOUR APPS. YOUR PRIVACY.",11,CYAN,true);
        footer.setGravity(Gravity.CENTER);root.addView(footer);
        setContentView(scroll);
    }

    void loadApps(){
        if(appList==null)return;
        appList.removeAllViews();apps.clear();
        PackageManager pm=getPackageManager();
        Intent intent=new Intent(Intent.ACTION_MAIN,null);intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found=pm.queryIntentActivities(intent,0);
        for(ResolveInfo ri:found){
            String pkg=ri.activityInfo.packageName;
            if(pkg.equals(getPackageName()))continue;
            String name=ri.loadLabel(pm).toString();
            Drawable icon=ri.loadIcon(pm);
            apps.add(new AppInfo(name,pkg,icon));
        }
        Collections.sort(apps,(a,b)->a.label.compareToIgnoreCase(b.label));
        if(apps.isEmpty()){
            TextView empty=label("Tidak menemukan aplikasi yang bisa dibuka.",13,Color.LTGRAY,false);
            appList.addView(empty);return;
        }
        for(AppInfo a:apps){
            LinearLayout item=row();pad(item,4,9,4,9);
            ImageView icon=new ImageView(this);icon.setImageDrawable(a.icon);
            item.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(38)));
            TextView name=label(a.label,15,WHITE,true);name.setSingleLine(true);name.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,-2,1);np.setMargins(dp(12),0,dp(8),0);item.addView(name,np);
            Switch sw=new Switch(this);sw.setButtonTintList(null);
            sw.setChecked(getPrefs().getBoolean(a.pkg,false));
            sw.setOnCheckedChangeListener((v,checked)->getPrefs().edit().putBoolean(a.pkg,checked).apply());
            item.addView(sw);
            appList.addView(item);
            View line=new View(this);line.setBackgroundColor(Color.rgb(35,48,88));
            appList.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        }
    }

    boolean isServiceEnabled(){
        String enabled=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if(enabled==null)return false;
        String target=getPackageName()+"/"+AppWatchService.class.getName();
        return enabled.toLowerCase().contains(target.toLowerCase());
    }

    void showPinDialog(boolean first){
        LinearLayout box=column();pad(box,20,8,20,4);
        EditText input=new EditText(this);input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint("PIN baru (4–6 angka)");box.addView(input);
        EditText confirm=new EditText(this);confirm.setSingleLine(true);
        confirm.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        confirm.setHint("Ulangi PIN");box.addView(confirm);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(first?"Buat PIN NEXLOCK":"Ganti PIN NEXLOCK")
            .setView(box).setNegativeButton("BATAL",null).setPositiveButton("SIMPAN",null).create();
        dialog.setOnShowListener(x->dialog.getButton(-1).setOnClickListener(v->{
            String p=input.getText().toString(),c=confirm.getText().toString();
            if(p.length()<4||p.length()>6||!p.matches("[0-9]+")){
                input.setError("PIN harus 4–6 angka");return;
            }
            if(!p.equals(c)){confirm.setError("PIN tidak sama");return;}
            getPrefs().edit().putString("pin",p).apply();
            Toast.makeText(this,"PIN berhasil disimpan",Toast.LENGTH_SHORT).show();
            dialog.dismiss();render();
        }));
        dialog.show();
    }

    void showSettings(){
        String[] opts={"Ganti PIN","Aktifkan layanan Aksesibilitas","Muat ulang daftar aplikasi","Tentang NEXLOCK"};
        new AlertDialog.Builder(this).setTitle("Pengaturan NEXLOCK").setItems(opts,(d,w)->{
            if(w==0)showPinDialog(false);
            if(w==1)startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            if(w==2){loadApps();Toast.makeText(this,"Daftar aplikasi diperbarui",Toast.LENGTH_SHORT).show();}
            if(w==3)new AlertDialog.Builder(this).setTitle("NEXLOCK 2.0").setMessage("Pengunci aplikasi berbasis PIN dan Accessibility Service.").setPositiveButton("OK",null).show();
        }).show();
    }

    @Override protected void onResume(){super.onResume();if(root!=null)render();}
}
