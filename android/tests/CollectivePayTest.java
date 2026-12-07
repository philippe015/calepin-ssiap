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
        CollectivePay.Result v=CollectivePay.calculate(am,2026,n("2234.30"),5,n("10"),n("0"),n("25"),n("0"),n("10"));
        eq(v.seniority,"111.72");eq(v.night,"14.73");eq(v.gross,"2360.75");eq(v.meal,"44.80");
        eq(CollectivePay.leave(n("12"),n("0"),n("0")),"30");
        eq(CollectivePay.leave(n("0"),n("12"),n("0")),"24");
        eq(CollectivePay.leave(n("10"),n("2"),n("10")),"19");
        eq(CollectivePay.leave(n("5"),n("0"),n("0")),"13");
        boolean rejected=false;try{CollectivePay.leave(n("12"),n("1"),n("0"));}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        rejected=false;try{am.amount(2027);}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        rejected=false;try{CollectivePay.calculate(CollectivePay.ROWS[19],2026,n("3000"),5,n("0"),n("0"),n("25"),n("0"),n("0"));}catch(IllegalArgumentException e){rejected=true;}check(rejected);
        System.out.println("PASS: grille datée, catégories distinctes, ancienneté, nuit, panier et congés");
    }
}
