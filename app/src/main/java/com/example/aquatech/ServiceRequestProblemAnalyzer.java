package com.example.aquatech;

import android.app.Activity;
import android.widget.TextView;

import java.util.Locale;

public class ServiceRequestProblemAnalyzer {

    public static class AnalysisResult {
        public int qtyWayValve = 0;
        public int qtyCbc = 0;
        public int qtySediment = 0;
        public int qtyAquatal = 0;
        public int qtyInline = 0;
        public int qtyUvLamp = 0;
        public int qtyTouchPanel = 0;
        public int qtyPbcBoard = 0;
        public int qtySmsf1 = 0;
        public int qtySmsf10 = 0;
    }

    public static AnalysisResult analyzeProblemText(String inputProblem) {
        AnalysisResult result = new AnalysisResult();
        if (inputProblem == null || inputProblem.trim().isEmpty()) {
            return result;
        }

        String p = inputProblem.toLowerCase(Locale.ROOT);

        if (match(p, "leak", "tulo", "patak", "valve", "pito", "hose", "adapter", "connect")) {
            result.qtyWayValve = 1;
        }

        if (match(p, "taste", "lasa", "smell", "amoy", "dirty", "madumi", "mabaho", "maintenance", "change", "filter", "pait", "kalawang", "dilaw", "luma")) {
            result.qtyCbc = 1;
            result.qtySediment = 1;
        }

        if (match(p, "aquatal", "alkaline", "mineral", "hataw")) {
            result.qtyAquatal = 1;
        }

        if (match(p, "inline", "slim", "compact")) {
            result.qtyInline = 1;
        }

        if (match(p, "uv", "lamp", "ilaw", "light", "sterilize", "bacteria")) {
            result.qtyUvLamp = 1;
        }

        if (match(p, "touch", "panel", "pindutan", "screen", "display", "button")) {
            result.qtyTouchPanel = 1;
        }

        if (match(p, "board", "power", "patay", "pbc", "circuit", "fuse", "short")) {
            result.qtyPbcBoard = 1;
        }

        if (match(p, "smsf1", "smsf-1", "micro")) {
            result.qtySmsf1 = 1;
        }

        if (match(p, "smsf10", "smsf-10", "mega")) {
            result.qtySmsf10 = 1;
        }

        return result;
    }

    public static void updateAllQtyDisplays(Activity activity, AnalysisResult res) {
        if (activity == null || res == null) {
            return;
        }

        int[] ids = {
                R.id.qtyWayvalve2, R.id.qtyCBC, R.id.qtySEDIMENT,
                R.id.qtyAquatal, R.id.qtyInlineFilter, R.id.qtyUvLampLabel,
                R.id.qtyTouchPanel, R.id.qtyPbcBoard, R.id.qtySMSF1uCBC2, R.id.qtySMSF10uSED2
        };

        int[] values = {
                res.qtyWayValve, res.qtyCbc, res.qtySediment,
                res.qtyAquatal, res.qtyInline, res.qtyUvLamp,
                res.qtyTouchPanel, res.qtyPbcBoard, res.qtySmsf1, res.qtySmsf10
        };

        for (int i = 0; i < ids.length; i++) {
            TextView tv = activity.findViewById(ids[i]);
            if (tv != null) {
                tv.setText(String.valueOf(values[i]));
            }
        }
    }

    private static boolean match(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }
}
