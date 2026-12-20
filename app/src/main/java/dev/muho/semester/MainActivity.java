package dev.muho.semester;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    final int ink=0xff162745, muted=0xff526684, blue=0xff2754cb, white=Color.WHITE;
    DBHelper db;
    int term=1, tab=0;
    String day;
    LinearLayout body;
    ScrollView scroll;

    protected void onCreate(Bundle state) {
        super.onCreate(state);
        db=new DBHelper(this);
        day=String.format(Locale.US,"%tF", Calendar.getInstance());
        if(state!=null){term=state.getInt("term",1);tab=state.getInt("tab");day=state.getString("day",day);}
        getWindow().setStatusBarColor(ink);
        LinearLayout root=column();
        root.setBackgroundColor(0xfff2f5fb);
        scroll=new ScrollView(this);
        body=column(); body.setPadding(dp(19),dp(22),dp(19),dp(26));
        scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row(); nav.setBackgroundColor(white);nav.setPadding(dp(12),dp(10),dp(12),dp(10));
        root.addView(nav);
        setContentView(root);
        navigation=nav;
        render();
    }
    LinearLayout navigation;
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);b.putInt("term",term);b.putInt("tab",tab);b.putString("day",day);
    }
    protected void onDestroy(){db.close();super.onDestroy();}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    LinearLayout column(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
    LinearLayout row(){LinearLayout v=new LinearLayout(this);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    void rounded(View v,int color,int r){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(r));v.setBackground(d);
    }
    TextView text(LinearLayout box,String s,int size,int color,boolean bold){
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setPadding(0,dp(3),0,dp(4));box.addView(v);return v;
    }
    void flex(View v){v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
    void gap(LinearLayout box,int h){box.addView(new Space(this),new LinearLayout.LayoutParams(-1,dp(h)));}
    TextView action(LinearLayout parent,String title,boolean selected,View.OnClickListener click){
        TextView v=text(parent,title,15,selected?white:blue,true);
        v.setMinHeight(dp(48));v.setGravity(Gravity.CENTER);v.setOnClickListener(click);v.setFocusable(true);
        rounded(v,selected?blue:white,12);
        if(parent.getOrientation()==LinearLayout.HORIZONTAL)flex(v);
        return v;
    }
    LinearLayout card(){
        LinearLayout v=column();rounded(v,white,16);
        v.setPadding(dp(17),dp(13),dp(17),dp(13));body.addView(v);gap(body,10);return v;
    }
    void render(){
        body.removeAllViews(); navigation.removeAllViews();
        String[] labels={"내 성적","일정","취업 정보"};
        for(int i=0;i<labels.length;i++){
            final int to=i;
            action(navigation,labels[i],tab==i,v->{tab=to;render();});
        }
        text(body,"학기 노트",14,blue,true);
        text(body,new String[]{"학기별 성적","나의 일정","취업 정보"}[tab],26,ink,true);
        gap(body,14);
        if(tab==0)grades();else if(tab==1)planner();else jobs();
        scroll.scrollTo(0,0);
    }
    String format(double n){return Double.isNaN(n)?"—":String.format(Locale.US,"%.2f",n);}
    void grades(){
        LinearLayout tabs=row();rounded(tabs,white,12);body.addView(tabs);
        for(int i=1;i<=2;i++){final int t=i;action(tabs,i+"학기",term==i,v->{term=t;render();});}
        gap(body,14);
        LinearLayout summary=row();rounded(summary,ink,18);
        summary.setPadding(dp(20),dp(16),dp(18),dp(16));body.addView(summary);
        for(boolean major:new boolean[]{false,true}){
            LinearLayout box=column();summary.addView(box);flex(box);
            text(box,major?"전공 평점":"전체 평점",14,0xffc6d8ff,false);
            text(box,format(db.average(term,major)),29,white,true);
        }
        gap(body,14);
        try(Cursor c=db.courses(term)){
            text(body,"수강 과목  "+c.getCount(),17,ink,true);
            text(body,"4.5점 만점   /   학점 가중평균",13,muted,false);gap(body,8);
            while(c.moveToNext()){
                long id=c.getLong(0);String course=c.getString(1),prof=c.getString(2);
                boolean major=c.getInt(3)!=0;int credits=c.getInt(4);double grade=c.getDouble(5);
                LinearLayout item=card(), line=row();item.addView(line);
                flex(text(line,course,17,ink,true));text(line,format(grade),18,blue,true);
                text(item,(major?"전공":"교양")+"    "+credits+"학점"+(prof.isEmpty()?"":"    "+prof),14,muted,false);
                item.setOnClickListener(v->edit(id,course,prof,major,credits,grade));item.setFocusable(true);
            }
        }
        action(body,"＋  과목 추가",true,v->edit(0,"","",true,3,0));
        gap(body,6);text(body,"과목을 누르면 수정하거나 삭제할 수 있습니다.",13,muted,false);
    }
    EditText input(LinearLayout p,String hint,String value,int type){
        EditText e=new EditText(this);e.setHint(hint);e.setSingleLine();e.setInputType(type);e.setText(value);
        e.setTextColor(ink);e.setHintTextColor(muted);e.setTextSize(16);e.setMinHeight(dp(50));p.addView(e);return e;
    }
    void edit(long id,String subject,String professor,boolean major,int credits,double grade){
        LinearLayout f=column();f.setPadding(dp(21),dp(12),dp(21),dp(10));
        EditText name=input(f,"과목명",subject,1),prof=input(f,"담당 교수 (선택)",professor,1);
        CheckBox check=new CheckBox(this);check.setText("전공 과목");check.setChecked(major);f.addView(check);
        text(f,"이수 학점 (1~6)",14,muted,true);
        EditText credit=input(f,"학점",""+credits,InputType.TYPE_CLASS_NUMBER);
        text(f,"평점 (0~4.5)",14,muted,true);
        EditText score=input(f,"예시  4.0",id==0?"":format(grade),InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        ScrollView area=new ScrollView(this);area.addView(f);
        AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle(term+"학기 과목 "+(id==0?"추가":"수정"))
            .setView(area).setNegativeButton("취소",null).setPositiveButton("저장",null);
        if(id!=0)builder.setNeutralButton("삭제",(d,b)->confirm(false,id,subject));
        AlertDialog dialog=builder.show();
        dialog.getButton(-1).setOnClickListener(v->{
            if(name.getText().toString().trim().isEmpty()){name.setError("과목명을 입력하세요");return;}
            try{
                db.save(id,term,name.getText().toString(),prof.getText().toString(),check.isChecked(),
                    Integer.parseInt(credit.getText().toString()),Double.parseDouble(score.getText().toString()));
                dialog.dismiss();render();
            }catch(SQLiteConstraintException e){name.setError("같은 학기에 이미 등록한 과목입니다");}
            catch(IllegalArgumentException e){score.setError("학점과 평점의 범위를 확인하세요");}
        });
    }
    void confirm(boolean plan,long id,String label){
        new AlertDialog.Builder(this).setMessage(label+" 항목을 삭제할까요?").setNegativeButton("취소",null)
            .setPositiveButton("삭제",(d,b)->{db.remove(plan,id);render();}).show();
    }
    void planner(){
        LinearLayout f=card();
        text(f,"날짜 선택",14,muted,true);
        TextView current=action(f,day,false,null);
        current.setOnClickListener(v->{
            String[] parts=day.split("-");
            new DatePickerDialog(this,(picker,y,m,d)->{
                day=String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d);current.setText(day);
            },Integer.parseInt(parts[0]),Integer.parseInt(parts[1])-1,Integer.parseInt(parts[2])).show();
        });
        EditText memo=input(f,"과제나 시험 일정을 입력하세요","",1);
        gap(f,10);action(f,"일정 저장",true,v->{
            String value=memo.getText().toString().trim();
            if(value.isEmpty()){memo.setError("일정을 입력하세요");return;}
            db.addPlan(day,value);render();
        });
        text(body,"날짜순으로 보기",17,ink,true);gap(body,8);
        try(Cursor c=db.plans()){
            if(c.getCount()==0)text(body,"저장한 일정이 없습니다.",15,muted,false);
            while(c.moveToNext()){
                long id=c.getLong(0);String title=c.getString(2);
                LinearLayout item=card();
                text(item,c.getString(1),14,blue,true);
                text(item,title,17,ink,true);item.setOnClickListener(v->confirm(true,id,title));item.setFocusable(true);
            }
        }
    }
    void jobs(){
        text(body,"채용 정보를 외부 브라우저에서 엽니다.",15,muted,false);gap(body,14);
        for(String[] item:new String[][]{{"고용24","https://www.work24.go.kr/"},{"사람인","https://www.saramin.co.kr/"},{"잡코리아","https://www.jobkorea.co.kr/"}}){
            action(body,item[0]+"  ↗",false,v->{
                try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(item[1])));}
                catch(ActivityNotFoundException ex){Toast.makeText(this,"브라우저를 설치해 주세요.",Toast.LENGTH_LONG).show();}
            });
            gap(body,10);
        }
    }
}
