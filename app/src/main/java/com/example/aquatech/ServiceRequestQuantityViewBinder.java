package com.example.aquatech;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

public class ServiceRequestQuantityViewBinder {

    public interface QuantityUpdateListener {
        void onQuantityUpdated(String key, boolean increment, TextView display);
    }

    public static void bindAllQuantityButtons(
            Activity activity,
            QuantityUpdateListener listener
    ) {
        if (activity == null || listener == null) {
            return;
        }

        bindPair(
                activity,
                R.id.incrementWayvalve,
                R.id.decrementWayvalve1,
                R.id.qtyWayvalve2,
                "WAYVALVE",
                listener
        );

        bindPair(
                activity,
                R.id.incrementCBC,
                R.id.decrementCBC,
                R.id.qtyCBC,
                "CBC",
                listener
        );

        bindPair(
                activity,
                R.id.incrementSEDIMENT,
                R.id.decrementSEDIMENT,
                R.id.qtySEDIMENT,
                "SEDIMENT",
                listener
        );

        bindPair(
                activity,
                R.id.incrementAquaTal,
                R.id.decrementAquatal,
                R.id.qtyAquatal,
                "AQUATAL",
                listener
        );

        bindPair(
                activity,
                R.id.incrementInlineFilter,
                R.id.decrementInlineFilter,
                R.id.qtyInlineFilter,
                "INLINE",
                listener
        );

        bindPair(
                activity,
                R.id.incrementUvLampLabel,
                R.id.decrementUvLampLabel,
                R.id.qtyUvLampLabel,
                "UV",
                listener
        );

        bindPair(
                activity,
                R.id.incrementTouchPanel,
                R.id.decrementTouchPanel,
                R.id.qtyTouchPanel,
                "TOUCH",
                listener
        );

        bindPair(
                activity,
                R.id.incrementPbcBoard,
                R.id.decrementPbcBoard,
                R.id.qtyPbcBoard,
                "PBC",
                listener
        );

        bindPair(
                activity,
                R.id.incrementSMSF1uCBC,
                R.id.decrementSMSF1uCBC1,
                R.id.qtySMSF1uCBC2,
                "SMSF1",
                listener
        );

        bindPair(
                activity,
                R.id.incrementSMSF10uSED,
                R.id.decrementSMSF10uSED_1,
                R.id.qtySMSF10uSED2,
                "SMSF10",
                listener
        );
    }

    private static void bindPair(
            Activity act,
            int incId,
            int decId,
            int tvId,
            String key,
            QuantityUpdateListener listener
    ) {
        View inc = act.findViewById(incId);
        View dec = act.findViewById(decId);
        TextView tv = act.findViewById(tvId);

        if (inc != null) {
            inc.setOnClickListener(v -> {
                listener.onQuantityUpdated(key, true, tv);
            });
        }

        if (dec != null) {
            dec.setOnClickListener(v -> {
                listener.onQuantityUpdated(key, false, tv);
            });
        }
    }
}
