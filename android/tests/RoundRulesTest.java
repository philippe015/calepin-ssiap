package fr.philou.calepinssiap;
public final class RoundRulesTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        String t=RoundRules.token("circuit-a",0);
        check(RoundRules.matches("circuit-a",0,t));
        check(!RoundRules.matches("circuit-a",1,t));
        check(!RoundRules.matches("circuit-b",0,t));
        check(!RoundRules.matches("circuit-a",0,"https://example.org"));
        check(RoundRules.validPoint("Accueil","Dégagements"));
        check(!RoundRules.validPoint(" ","Dégagements"));
        check(RoundRules.validResult(0,""));
        check(!RoundRules.validResult(1," "));
        check(!RoundRules.validResult(2,""));
        check(RoundRules.validResult(1,"Issue encombrée"));
        check(RoundRules.validTransition("Ouverte","En cours","Transmission"));
        check(!RoundRules.validTransition("Ouverte","Résolue",""));
        check(!RoundRules.validTransition("Ouverte","Ouverte","test"));
        check(RoundRules.validTransition("Résolue","Ouverte","Nouvelle constatation"));
        check(RoundRules.percent(1,4)==25&&RoundRules.percent(5,4)==100&&RoundRules.percent(0,0)==0);
        System.out.println("PASS: règles QR, contrôle, criticité et suivi");
    }
}
