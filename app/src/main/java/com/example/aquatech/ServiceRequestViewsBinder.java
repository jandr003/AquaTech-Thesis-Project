package com.example.aquatech;

import android.app.Activity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.cardview.widget.CardView;

import com.google.android.material.card.MaterialCardView;

public class ServiceRequestViewsBinder {

    public static class ViewHolder {
        public ImageView exitIcon, imgPreview, imgReceiptPreview;
        public TextView tvCustomerNameValue, takePhotoOrUpload, displayDate, startTimeText, endTimeText, tvPaymentTotal, tvServiceFee, tvBankAmount, tvBankAccNum;
        public EditText etCustomerNumber, etCustomerAddress, remarksInput, etCustomerRef, etBankRef;
        public CardView customerCard, btnNeedHelp;
        public RadioButton rbCOD, rbGCash, rbMaya, rbBank;
        public MaterialCardView cardGCash, cardMaya, cardBank, cardCOD;
        public LinearLayout bankDetailsContainer;
        public AppCompatSpinner bankSpinner, purchaseTypeDropdown;
        public AppCompatButton btnSubscription, btnOutright, btnOccular, btnBackNav, buttonSubmit;
    }

    public static ViewHolder bindViews(Activity act) {
        ViewHolder vh = new ViewHolder();
        if (act == null) {
            return vh;
        }

        vh.exitIcon = act.findViewById(R.id.ExitIcon);
        vh.tvCustomerNameValue = act.findViewById(R.id.tvCustomerNameValue);
        vh.etCustomerRef = act.findViewById(R.id.etCustomerRef);
        vh.etCustomerNumber = act.findViewById(R.id.etCustomerNumber);
        vh.etCustomerAddress = act.findViewById(R.id.etCustomerAddress);
        vh.displayDate = act.findViewById(R.id.displayDate);
        vh.buttonSubmit = act.findViewById(R.id.buttonSubmit);
        vh.imgPreview = act.findViewById(R.id.imgPreview);
        vh.takePhotoOrUpload = act.findViewById(R.id.takePhotoOrUpload);
        vh.customerCard = act.findViewById(R.id.customerCard);
        vh.remarksInput = act.findViewById(R.id.remarksInput);
        vh.startTimeText = act.findViewById(R.id.startTimeText);
        vh.endTimeText = act.findViewById(R.id.endTimeText);
        vh.purchaseTypeDropdown = act.findViewById(R.id.purchaseTypeDropdown);

        vh.btnNeedHelp = act.findViewById(R.id.btnNeedHelp);
        vh.rbCOD = act.findViewById(R.id.rbCOD);
        vh.rbGCash = act.findViewById(R.id.rbGCash);
        vh.rbMaya = act.findViewById(R.id.rbMaya);
        vh.rbBank = act.findViewById(R.id.rbBank);

        vh.cardGCash = act.findViewById(R.id.cardGCash);
        vh.cardMaya = act.findViewById(R.id.cardMaya);
        vh.cardBank = act.findViewById(R.id.cardBank);
        vh.cardCOD = act.findViewById(R.id.cardCOD);

        vh.tvPaymentTotal = act.findViewById(R.id.tvPaymentTotal);
        vh.tvServiceFee = act.findViewById(R.id.tvServiceFee);

        vh.bankDetailsContainer = act.findViewById(R.id.bankDetailsContainer);
        vh.tvBankAmount = act.findViewById(R.id.tvBankAmount);
        vh.tvBankAccNum = act.findViewById(R.id.tvBankAccNum);
        vh.etBankRef = act.findViewById(R.id.etBankRef);
        vh.imgReceiptPreview = act.findViewById(R.id.imgReceiptPreview);
        vh.bankSpinner = act.findViewById(R.id.bankSpinner);

        vh.btnSubscription = act.findViewById(R.id.btnSubscription);
        vh.btnOutright = act.findViewById(R.id.btnOutright);
        vh.btnOccular = act.findViewById(R.id.btnOccular);
        vh.btnBackNav = act.findViewById(R.id.btnBackNav);

        return vh;
    }
}
