package com.petsy.app;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.Locale;

public final class QrHelper {
    public static final String PREFIX = "PETSY:";

    private QrHelper() {}

    /**
     * The tag text. The first line is the id Petsy uses to open the pet; the lines after it are
     * readable details, so a normal QR scanner (Google Lens, the camera app) shows something useful.
     */
    public static String content(Pet pet) {
        return PREFIX + pet.id + "\n"
                + pet.name + "\n"
                + pet.category + ", " + pet.getAgeText() + ", " + pet.gender + "\n"
                + String.format(Locale.US, "Rs. %,.0f", pet.price);
    }

    public static Bitmap make(Pet pet, int size) {
        try {
            BitMatrix m = new QRCodeWriter().encode(content(pet), BarcodeFormat.QR_CODE, size, size);
            Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    bmp.setPixel(x, y, m.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bmp;
        } catch (WriterException e) {
            return null;
        }
    }
}
