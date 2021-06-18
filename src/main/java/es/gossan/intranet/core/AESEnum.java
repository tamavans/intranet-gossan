package es.gossan.intranet.core;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public enum AESEnum {
    instance;
    private Cipher cipher = null;

    private SecretKeySpec keySpec = new SecretKeySpec("03021704ACDB0123".getBytes(), "AES");
    private IvParameterSpec ivSpec = new IvParameterSpec("03021704ACDB0123".getBytes());

    private AESEnum() {
        try {
            cipher = Cipher.getInstance("AES/CBC/NoPadding");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public String encode(String id) throws Exception {
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
        return bytesToHex(cipher.doFinal(id.getBytes()));
    }

    public String decode(String cid) throws Exception {
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
        return new String(cipher.doFinal(hexToBytes(cid))).trim();
    }

    private String bytesToHex(byte[] data) {
        if (data == null) {
            return null;
        } else {
            int len = data.length;
            String str = "";
            for (int i = 0; i < len; i++) {
                if ((data[i] & 0xFF) < 16)
                    str = str + "0" + java.lang.Integer.toHexString(data[i] & 0xFF);
                else
                    str = str + java.lang.Integer.toHexString(data[i] & 0xFF);
            }
            return str;
        }
    }

    private byte[] hexToBytes(String str) {
        if (str == null) {
            return null;
        } else if (str.length() < 2) {
            return null;
        } else {
            int len = str.length() / 2;
            byte[] buffer = new byte[len];
            for (int i = 0; i < len; i++) {
                buffer[i] = (byte) Integer.parseInt(str.substring(i * 2, i * 2 + 2), 16);
            }
            return buffer;
        }

    }
}
