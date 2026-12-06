package com.example.aquatech;

import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

public class ServiceRequestQuantityState {

    public int qtyWayValve = 0;
    public int qtyCbc = 0;
    public int qtySediment = 0;
    public int qtyAquatal = 0;
    public int qtyInlineFilter = 0;
    public int qtyUvLamp = 0;
    public int qtyTouchPanel = 0;
    public int qtyPbcBoard = 0;
    public int qtySmsf1Cbc = 0;
    public int qtySmsf10Sed = 0;

    public void updateQuantity(String key, boolean increment, TextView display) {
        if (key == null) {
            return;
        }

        switch (key) {
            case "WAYVALVE":
                qtyWayValve = updateVal(qtyWayValve, increment, display);
                break;
            case "CBC":
                qtyCbc = updateVal(qtyCbc, increment, display);
                break;
            case "SEDIMENT":
                qtySediment = updateVal(qtySediment, increment, display);
                break;
            case "AQUATAL":
                qtyAquatal = updateVal(qtyAquatal, increment, display);
                break;
            case "INLINE":
                qtyInlineFilter = updateVal(qtyInlineFilter, increment, display);
                break;
            case "UV":
                qtyUvLamp = updateVal(qtyUvLamp, increment, display);
                break;
            case "TOUCH":
                qtyTouchPanel = updateVal(qtyTouchPanel, increment, display);
                break;
            case "PBC":
                qtyPbcBoard = updateVal(qtyPbcBoard, increment, display);
                break;
            case "SMSF1":
                qtySmsf1Cbc = updateVal(qtySmsf1Cbc, increment, display);
                break;
            case "SMSF10":
                qtySmsf10Sed = updateVal(qtySmsf10Sed, increment, display);
                break;
        }
    }

    private int updateVal(int currentVal, boolean increment, TextView display) {
        if (increment) {
            return ServiceRequestQuantityHandler.incrementQty(currentVal, display);
        } else {
            return ServiceRequestQuantityHandler.decrementQty(currentVal, display);
        }
    }

    public Map<String, Integer> toMap() {
        Map<String, Integer> map = new HashMap<>();
        map.put("CBC Filter", qtyCbc);
        map.put("Sediment Filter", qtySediment);
        map.put("Aquatal Unit", qtyAquatal);
        map.put("Inline Filter", qtyInlineFilter);
        map.put("UV Lamp", qtyUvLamp);
        map.put("Touch Panel", qtyTouchPanel);
        map.put("PBC Board", qtyPbcBoard);
        map.put("SMSF-1 Filter", qtySmsf1Cbc);
        map.put("SMSF-10 Filter", qtySmsf10Sed);
        map.put("1/4 Way Valve", qtyWayValve);
        return map;
    }

    public boolean hasNoItemsSelected() {
        return qtyWayValve == 0 && qtyCbc == 0 && qtySediment == 0 &&
                qtyAquatal == 0 && qtyInlineFilter == 0 && qtyUvLamp == 0 &&
                qtyTouchPanel == 0 && qtyPbcBoard == 0 && qtySmsf1Cbc == 0 &&
                qtySmsf10Sed == 0;
    }
}
