package fr.philou.calepinssiap;
public final class AiBackendPolicyTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(AiBackendPolicy.order("auto","gemma-4-E2B-it-gpu.litertlm",2340870772L)[0].equals("GPU"));
        check(AiBackendPolicy.order("auto","",2340870772L)[0].equals("GPU"));
        check(AiBackendPolicy.order("auto","gemma3-270m-it-q8.litertlm",304000000L)[0].equals("CPU"));
        check(AiBackendPolicy.order("cpu","",2340870772L).length==1);
        check(AiBackendPolicy.order("gpu","",0)[1].equals("CPU"));
        System.out.println("PASS: automatic GPU selection for existing large model and explicit CPU/GPU modes");
    }
}
