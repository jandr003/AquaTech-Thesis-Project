package com.example.aquatech;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;

public class ServiceRequestUiClickBinder {

    public interface OnUiActionCallback {
        void onFinishActivity();
        void onBackNavClicked();
        void onOpenMapPicker();
        void onTimeUpdated(String start, String end);
        void onPaymentSelected(String method);
        void onUploadTriggered(boolean isReceipt);
    }

    public static void bindAllUiEvents(
            Activity activity,
            FragmentManager fragmentManager,
            ServiceRequestViewsBinder.ViewHolder vh,
            boolean adminWillSchedule,
            OnUiActionCallback callback
    ) {
        if (activity == null || vh == null || callback == null) {
            return;
        }

        if (vh.exitIcon != null) {
            vh.exitIcon.setOnClickListener(v -> callback.onFinishActivity());
        }

        if (vh.btnNeedHelp != null) {
            vh.btnNeedHelp.setOnClickListener(v -> ServiceRequestSupportHelper.showHelpDialog(activity));
        }

        if (vh.bankSpinner != null) {
            ServiceRequestViewsInitializer.setupBankSpinner(activity, vh.bankSpinner);
            vh.bankSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    String selectedBank = parent.getItemAtPosition(position).toString();
                    ServiceRequestPaymentHandler.updateBankAccNum(vh.tvBankAccNum, selectedBank);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        if (vh.btnBackNav != null) {
            vh.btnBackNav.setOnClickListener(v -> callback.onBackNavClicked());
        }

        View pen1 = activity.findViewById(R.id.EditPen1);
        View pen2 = activity.findViewById(R.id.EditPen2);

        ServiceRequestPenClickListenerBinder.bindEditPenListeners(
                activity,
                pen1,
                pen2,
                vh.etCustomerNumber,
                callback::onOpenMapPicker
        );

        if (vh.purchaseTypeDropdown != null) {
            ServiceRequestViewsInitializer.setupPurchaseTypeSpinner(activity, vh.purchaseTypeDropdown);
        }

        View timeArrow = activity.findViewById(R.id.startTimeArrow);
        ServiceRequestUiInitializer.setupTimePickerTrigger(
                fragmentManager,
                timeArrow,
                vh.startTimeText,
                vh.endTimeText,
                (startTime, endTime) -> {
                    View sUnderline = activity.findViewById(R.id.startTimeUnderline);
                    View serviceTimeLabel = activity.findViewById(R.id.serviceTimeLabel);

                    ServiceRequestTimeColorizer.applyTimeColors(
                            adminWillSchedule,
                            ServiceRequestTimeValidator.isOutsideOfficeHours(startTime),
                            ServiceRequestTimeValidator.isOutsideOfficeHours(endTime),
                            vh.startTimeText,
                            vh.endTimeText,
                            sUnderline,
                            (TextView) serviceTimeLabel
                    );
                    callback.onTimeUpdated(startTime, endTime);
                }
        );

        ServiceRequestPaymentClickListenerBinder.bindPaymentCardListeners(
                vh.cardGCash, vh.cardMaya, vh.cardBank, vh.cardCOD,
                vh.rbGCash, vh.rbMaya, vh.rbBank, vh.rbCOD,
                callback::onPaymentSelected
        );

        View btnUploadReceipt = activity.findViewById(R.id.btnUploadReceipt);
        View idPlaceholder = activity.findViewById(R.id.idPlaceholder);

        ServiceRequestCardClickListenerBinder.bindUploadTriggers(
                activity,
                btnUploadReceipt,
                vh.customerCard,
                idPlaceholder,
                vh.takePhotoOrUpload,
                callback::onUploadTriggered
        );

        ServiceRequestPurchaseTypeHandler.setupPurchaseTypeButtons(
                vh.btnSubscription,
                vh.btnOutright,
                vh.btnOccular,
                selectedType -> {}
        );
    }
}
