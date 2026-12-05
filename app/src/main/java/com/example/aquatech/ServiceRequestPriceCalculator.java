package com.example.aquatech;

public class ServiceRequestPriceCalculator {

    public static final int PRICE_3WAY_VALVE = 350;
    public static final int PRICE_0064_CBC = 450;
    public static final int PRICE_0055_SED = 350;
    public static final int PRICE_AQUATAL = 15000;
    public static final int PRICE_INLINE = 550;
    public static final int PRICE_UV_LAMP = 850;
    public static final int PRICE_TOUCH_PANEL = 1200;
    public static final int PRICE_PBC_BOARD = 1800;
    public static final int PRICE_SMSF_1_CBC = 650;
    public static final int PRICE_SMSF_10_SED = 500;

    public static int calculateTotal(
            int qtyWayValve,
            int qtyCbc,
            int qtySediment,
            int qtyAquatal,
            int qtyInline,
            int qtyUvLamp,
            int qtyTouchPanel,
            int qtyPbcBoard,
            int qtySmsf1,
            int qtySmsf10
    ) {
        int total = 0;
        total += qtyWayValve * PRICE_3WAY_VALVE;
        total += qtyCbc * PRICE_0064_CBC;
        total += qtySediment * PRICE_0055_SED;
        total += qtyAquatal * PRICE_AQUATAL;
        total += qtyInline * PRICE_INLINE;
        total += qtyUvLamp * PRICE_UV_LAMP;
        total += qtyTouchPanel * PRICE_TOUCH_PANEL;
        total += qtyPbcBoard * PRICE_PBC_BOARD;
        total += qtySmsf1 * PRICE_SMSF_1_CBC;
        total += qtySmsf10 * PRICE_SMSF_10_SED;
        return total;
    }
}
