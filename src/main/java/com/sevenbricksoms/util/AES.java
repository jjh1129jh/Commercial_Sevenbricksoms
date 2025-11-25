package com.sevenbricksoms.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class AES {

	public static String key = "_sevenbricks!@#$";

    /**
     * hex to byte[] : 16진수 문자열을 바이트 배열로 변환한다.
     *
     * @param hex    hex string
     * @return
     */
    public static byte[] hexToByteArray(String hex) {
        if (hex == null || hex.length() == 0) {
            return null;
        }

        byte[] ba = new byte[hex.length() / 2];
        for (int i = 0; i < ba.length; i++) {
            ba[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return ba;
    }

    /**
     * byte[] to hex : unsigned byte(바이트) 배열을 16진수 문자열로 바꾼다.
     *
     * @param ba        byte[]
     * @return
     */
    public static String byteArrayToHex(byte[] ba) {
        if (ba == null || ba.length == 0) {
            return null;
        }

        StringBuffer sb = new StringBuffer(ba.length * 2);
        String hexNumber;
        for (int x = 0; x < ba.length; x++) {
            hexNumber = "0" + Integer.toHexString(0xff & ba[x]);

            sb.append(hexNumber.substring(hexNumber.length() - 2));
        }
        return sb.toString();
    }

    /**
     * AES 방식의 암호화
     *
     * @param message
     * @return
     * @throws Exception
     */
    public static String encrypt(String message) throws Exception {

        // use key coss2
        SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes(), "AES");

        // Instantiate the cipher
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, skeySpec);

        byte[] encrypted = cipher.doFinal(message.getBytes());
        return byteArrayToHex(encrypted);
    }

    /**
     * AES 방식의 복호화
     *
     * @param message
     * @return
     * @throws Exception
     */
    public static String decrypt(String encrypted) throws Exception {

        // use key coss2
        SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes(), "AES");

        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, skeySpec);
        byte[] original = cipher.doFinal(hexToByteArray(encrypted));
        String originalString = new String(original);
        return originalString;
    }
	   
    public static void main(String[] args) {

        System.out.println("current : "+System.currentTimeMillis());

        try {
            /*String encrypt = encrypt("1234");
            System.out.println("encrypt str = "+encrypt);
           
            String decrypt = decrypt("634078f487aa7fa572857c76f0b6ad548dafbd025a693f685182a21aede85d24");
            System.out.println("decrypt str = "+decrypt);*/

            LocalDate today = LocalDate.now();                                                 // 오늘 날짜
            LocalDate searchStartDate = today.minusMonths(1).withDayOfMonth(1); // 시작일 : 저번달 1일
            LocalDate searchEndDate = searchStartDate.plusMonths(1);               // 종료일 : 이번달 1일 (datesUntil : 시작일부터 종료일-1만큼만 담아서 이번달 1일로 설정)

            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("YYYY-MM");
            DateTimeFormatter dateTimeFormatter2 = DateTimeFormatter.ofPattern("d"); // 쿼리 때문에 01 -> 1 로

            List<LocalDate> searchDateArr = searchStartDate.datesUntil(searchEndDate).collect(Collectors.toList());

            String selectQuerySearchDateParam = searchStartDate.format(dateTimeFormatter);
            String querySentence = "";                      // 최종 쿼리 문장

            for(int j=0; j<searchDateArr.size(); j++){
                String day = searchDateArr.get(j).format(dateTimeFormatter2);

                querySentence = querySentence
                    .concat("SELECT COUNT(*) AS COUNT FROM SB_LOGIN_MONTH AS SLM WHERE SLM.USE_YN = 'Y' AND SLM.LOGIN_MONTH = '")
                    .concat(selectQuerySearchDateParam)
                    .concat("' AND SLM.SB_COMPANY_ID = '")
                    .concat("C170113626311500000000145")
                    .concat("' AND SLM.USER_STATUS_")
                    .concat(day)
                    .concat(" = 'G' UNION ALL ");
            }

            querySentence = querySentence.substring(0, querySentence.length()-11);  // 마지막 UNION ALL 삭제

            System.out.println("querySentence : "+querySentence);  // 최종 쿼리 문장


        } catch (Exception e) {
            e.printStackTrace();
        }
       
    }

}