package fr.philou.calepinssiap;

public final class PlanningMathTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        PlanningMath.Shift day=PlanningMath.shift("08:00","20:00",30);
        check(day.gross==720&&day.net==690&&day.night==0&&!day.overnight);
        PlanningMath.Shift night=PlanningMath.shift("20:00","08:00",45);
        check(night.gross==720&&night.net==675&&night.night==540&&night.overnight);
        check(PlanningMath.shift("22:00","06:00",0).night==480);
        check(PlanningMath.shift("04:00","22:00",0).night==180);
        check(PlanningMath.shift("23:00","00:00",0).night==60);
        var date=PlanningMath.day("2026-12-31");
        check(PlanningMath.overlap(date,night,date.plusDays(1),PlanningMath.shift("06:00","10:00",0)));
        check(!PlanningMath.overlap(date,night,date.plusDays(1),PlanningMath.shift("08:00","10:00",0)));
        check(PlanningMath.hours(675).equals("11 h 15"));
        for(String[] pair:new String[][]{{"08:00","08:00"},{"25:00","08:00"},{"8:00","09:00"}}){
            try{PlanningMath.shift(pair[0],pair[1],0);throw new AssertionError();}catch(IllegalArgumentException expected){}
        }
        try{PlanningMath.shift("08:00","09:00",60);throw new AssertionError();}catch(IllegalArgumentException expected){}
        System.out.println("PASS: day/night shift, pauses, midnight, overlaps and invalid times");
    }
}
