package com.sevenbricksoms.util;

import java.util.Random;

public class TemporaryPasswordUtil {
    private static int pwdLength = 10;
    private static final char [] passwordTable = {'A','B','C','D','E','F','G','H','I','J','K','L',
                                                  'M','N','O','P','Q','R','S','T','U','V','W','X',
                                                  'Y','Z','a','b','c','d','e','f','g','h','i','j',
                                                  'k','l','m','n','o','p','q','r','s','t','u','v',
                                                  'w','x','y','z','!','@','#','$','%','^','&','*',
                                                  '(',')','1','2','3','4','5','6','7','8','9','0'};

    public static String executeGenerate(){
        Random random = new Random(System.currentTimeMillis());
        int tableLength = passwordTable.length;
        StringBuffer buf = new StringBuffer();

        for(int i=0; i<pwdLength; i++){
            buf.append(passwordTable[random.nextInt(tableLength)]);
        }

        return buf.toString();
    }

    public int getPwdLength(){
        return pwdLength;
    }

    public void setPwdLength(int pwdLength){
        this.pwdLength = pwdLength;
    }

    public static void main(String[] args){

        try {
        	String tempPassword = executeGenerate();
            System.out.println("tempPassword : "+tempPassword);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
