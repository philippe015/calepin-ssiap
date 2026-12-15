package fr.philou.calepinssiap;
import java.math.BigDecimal;
public final class CollectivePayTest {
    static BigDecimal n(String s){return new BigDecimal(s);}
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void eq(BigDecimal v,String expected){if(v.compareTo(n(expected))!=0)throw new AssertionError(v+" != "+expected);}
    public static void main(String[] args){
        check(CollectivePay.ROWS.length==25);
        eq(CollectivePay.ROWS[2].amount(2026),"1965.78");
        eq(CollectivePay.ROWS[3].amount(2026),"2039.33");
        CollectivePay.Row am=CollectivePay.ROWS[10];
        eq(am.amount(2026),"2234.30");eq(am.amount(2025),"2173.44");
        eq(CollectivePay.ROWS[16].amount(2026),"3282.88");
        CollectivePay.Result v=CollectivePay.calculate(am,2026,n("2234.30"),5,n("10"),n("0"),n("0"),n("25"),n("0"),n("10"));
        eq(v.seniority,"111.72");eq(v.night,"14.73");eq(v.gross,"2360.75");eq(v.meal,"44.80");
        eq(CollectivePay.leave(n("12"),n("0"),n("0")),"30");
        eq(CollectivePay.leave(n("0"),n("12"),n("0")),"24");
        eq(CollectivePay.leave(n("10"),n("2"),n("10")),"19");
        eq(CollectivePay.leave(n("5"),n("0"),n("0")),"13");
        boolean rejected=false;try{CollectivePay.leave(n("12"),n("1"),n("0"));}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        rejected=false;try{am.amount(2027);}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        rejected=false;try{CollectivePay.calculate(CollectivePay.ROWS[19],2026,n("3000"),5,n("0"),n("0"),n("0"),n("25"),n("0"),n("0"));}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        CollectivePay.Shift sat=new CollectivePay.Shift(5,1200,480);
        check(sat.worked==720 && sat.night==540 && sat.sunday==480 && sat.both==360);
        eq(sat.premium(n("1965.78"),sat.night),"11.66");
        eq(sat.premium(n("1965.78"),sat.sunday),"10.37");
        CollectivePay.Shift sun=new CollectivePay.Shift(6,21*60+15,6*60+15);
        check(sun.night==525 && sun.sunday==165 && sun.both==165);
        for(int day=0;day<7;day++)for(int start=0;start<1440;start+=15){
            CollectivePay.Shift part=new CollectivePay.Shift(day,start,(start+15)%1440);
            check(part.worked==15&&part.sunday==(day==6?15:0));
            check(part.night==(start<360||start>=1260?15:0));
            check(part.both==Math.min(part.sunday,part.night));
        }
        check(CollectivePay.Shift.duration(605).equals("10 h 05"));
        rejected=false;try{new CollectivePay.Shift(5,0,0);}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        eq(CollectivePay.outstanding(n("8.5"),n("6")),"2.5");
        eq(CollectivePay.outstanding(n("3"),n("4")),"-1");
        CollectivePay.Result total=CollectivePay.calculate(CollectivePay.ROWS[2],2026,n("1965.78"),0,n("9"),n("8"),n("0"),n("25"),n("0"),n("1"));
        eq(total.gross,"1987.81");eq(total.sunday,"10.37");eq(total.meal,"4.48");
        System.out.println("PASS: grille datée, catégories distinctes, ancienneté, nuit, panier et congés");
    }
}
