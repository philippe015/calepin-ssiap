package fr.philou.calepinssiap;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

/** Personal planning estimates in nominal local-clock minutes, not payroll rules. */
final class PlanningMath {
    private PlanningMath(){}
    static LocalDate day(String value){LocalDate d=LocalDate.parse(value);if(d.getYear()<1900||d.getYear()>2100)throw new IllegalArgumentException("Date");return d;}
    static final class Shift{
        final int start,end,gross,net,night;final boolean overnight;
        Shift(int start,int end,int pause){
            this.start=start;this.end=end;overnight=end>=1440;gross=end-start;
            if(gross<=0||gross>=1440||pause<0||pause>=gross)throw new IllegalArgumentException("Durée/pause");
            net=gross-pause;
            // Gross night overlap with 00:00–06:00 and 21:00–06:00 the following day.
            night=overlapMinutes(start,end,0,360)+overlapMinutes(start,end,1260,1800)+overlapMinutes(start,end,2700,3240);
        }
    }
    private static int minute(String value){
        if(value==null||!value.matches("(?:[01][0-9]|2[0-3]):[0-5][0-9]"))throw new IllegalArgumentException("Heure");
        LocalTime t=LocalTime.parse(value);return t.getHour()*60+t.getMinute();
    }
    static Shift shift(String start,String end,int pause){
        int a=minute(start),b=minute(end);if(a==b)throw new IllegalArgumentException("Même heure");if(b<a)b+=1440;return new Shift(a,b,pause);
    }
    private static int overlapMinutes(int a,int b,int c,int d){return Math.max(0,Math.min(b,d)-Math.max(a,c));}
    static boolean overlap(LocalDate dayA,Shift a,LocalDate dayB,Shift b){
        long x=dayA.toEpochDay()*1440L,y=dayB.toEpochDay()*1440L;
        return x+a.start<y+b.end&&y+b.start<x+a.end;
    }
    static String hours(long minutes){return String.format(Locale.FRANCE,"%d h %02d",minutes/60,minutes%60);}
}
