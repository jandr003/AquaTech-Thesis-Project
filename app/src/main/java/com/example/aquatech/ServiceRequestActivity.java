package com.example.aquatech;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatSpinner;
import com.google.android.material.card.MaterialCardView;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.bumptech.glide.Glide;

import java.io.File;

public class ServiceRequestActivity extends AppCompatActivity {

    private ServiceRequestViewsBinder.ViewHolder vh;
    private int currentStep = 1;
    private boolean adminWillSchedule = false;
    private File photoFile;
    private Uri photoUri;

    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<PickVisualMediaRequest> galleryLauncher;
    private ActivityResultLauncher<Intent> fileLauncher;
    private ActivityResultLauncher<Intent> mapLauncher;

    private String unitModel;
    private boolean isUploadingReceipt = false;
    private Uri receiptUri;

    private final ServiceRequestQuantityState qtyState = new ServiceRequestQuantityState();

    private final String DB_URL = "https://aquatech-8da99c74-default-rtdb.asia-southeast1.firebasedatabase.app/";
    private FirebaseAuth mAuth;

    private double currentLat = 0.0;
    private double currentLng = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_request);

        mAuth = FirebaseAuth.getInstance();
        initializeViews();

        String userSro = getIntent().getStringExtra("UNIT_SRO");
        if (userSro != null && vh.etCustomerRef != null) {
            vh.etCustomerRef.setText(userSro);
        }

        setupLaunchers();
        setupNavigation();
        setupQuantityHandlers();
        fetchCustomerDetails();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        }

        if (vh.displayDate != null) {
            vh.displayDate.setText(new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date()));
        }

        if (vh.buttonSubmit != null) {
            vh.buttonSubmit.setOnClickListener(v -> checkExistingRequestBeforeSubmission());
        }

        updateStepUI();
    }

    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
        }
    }

    private void checkExistingRequestBeforeSubmission() {
        if (mAuth == null || mAuth.getUid() == null) {
            handleSubmission();
            return;
        }

        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Verifying active service records...");
        pd.setCancelable(false);
        pd.show();

        ServiceRequestActiveRecordChecker.checkActiveRecords(
                DB_URL,
                mAuth.getUid(),
                (hasActiveRecord, activeTicketId) -> {
                    try {
                        pd.dismiss();
                    } catch (Exception ignored) {}

                    if (hasActiveRecord) {
                        new AlertDialog.Builder(ServiceRequestActivity.this)
                                .setTitle("Request Already Exists")
                                .setMessage("You already have an active service request. Please wait for it to be completed or cancelled before making a new one.")
                                .setPositiveButton("OK", (dialog, which) -> finish())
                                .setCancelable(false)
                                .show();
                    } else {
                        handleSubmission();
                    }
                }
        );
    }

    private void handleSubmission() {
        String inputAddress = vh.etCustomerAddress != null ? vh.etCustomerAddress.getText().toString().trim() : "";
        String inputMobile = vh.etCustomerNumber != null ? vh.etCustomerNumber.getText().toString().trim() : "";
        String sTime = vh.startTimeText != null ? vh.startTimeText.getText().toString() : "";
        String eTime = vh.endTimeText != null ? vh.endTimeText.getText().toString() : "";

        ServiceRequestFormValidator.validateForm(
                this,
                adminWillSchedule,
                inputAddress,
                inputMobile,
                sTime,
                eTime,
                new ServiceRequestFormValidator.OnValidationResultListener() {
                    @Override
                    public void onValidationSuccess() {
                        geocodeAndProceed(inputAddress);
                    }

                    @Override
                    public void onValidationFailed(String errorMessage, int targetStep) {
                        Toast.makeText(ServiceRequestActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                        if (targetStep == 3) {
                            showTimeWarning();
                        } else {
                            currentStep = targetStep;
                            updateStepUI();
                        }
                    }
                }
        );
    }

    private void geocodeAndProceed(String inputAddress) {
        Toast.makeText(this, "Optimizing service coordinates...", Toast.LENGTH_SHORT).show();

        ServiceRequestMapLocationPicker.geocodeAddressAsync(
                this,
                inputAddress,
                (latitude, longitude) -> {
                    if (latitude != 0.0 && longitude != 0.0) {
                        currentLat = latitude;
                        currentLng = longitude;
                    }
                    proceedToAnimation();
                }
        );
    }

    private void showTimeWarning() {
        View sUnderline = findViewById(R.id.startTimeUnderline);
        TextView serviceTimeLabel = findViewById(R.id.serviceTimeLabel);
        String sTime = vh.startTimeText != null ? vh.startTimeText.getText().toString() : "";
        String eTime = vh.endTimeText != null ? vh.endTimeText.getText().toString() : "";

        ServiceRequestTimeColorizer.applyTimeColors(
                adminWillSchedule,
                ServiceRequestTimeValidator.isOutsideOfficeHours(sTime),
                ServiceRequestTimeValidator.isOutsideOfficeHours(eTime),
                vh.startTimeText,
                vh.endTimeText,
                sUnderline,
                serviceTimeLabel
        );

        ServiceRequestDialogHelper.showTimeWarningDialog(this, null);
    }

    private void initializeViews() {
        vh = ServiceRequestViewsBinder.bindViews(this);

        if (vh.exitIcon != null) {
            vh.exitIcon.setOnClickListener(v -> {
                finish();
            });
        }

        if (vh.btnNeedHelp != null) {
            vh.btnNeedHelp.setOnClickListener(v -> {
                ServiceRequestSupportHelper.showHelpDialog(this);
            });
        }

        if (vh.bankSpinner != null) {
            ServiceRequestViewsInitializer.setupBankSpinner(this, vh.bankSpinner);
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
            vh.btnBackNav.setOnClickListener(v -> {
                handleBackNavigation();
            });
        }

        View pen1 = findViewById(R.id.EditPen1);
        View pen2 = findViewById(R.id.EditPen2);

        ServiceRequestPenClickListenerBinder.bindEditPenListeners(
                this,
                pen1,
                pen2,
                vh.etCustomerNumber,
                () -> {
                    Intent intent = new Intent(this, MapPickerActivity.class);
                    if (mapLauncher != null) {
                        mapLauncher.launch(intent);
                    }
                }
        );

        if (vh.purchaseTypeDropdown != null) {
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.purchase_type_options, android.R.layout.simple_spinner_item);
            vh.purchaseTypeDropdown.setAdapter(adapter);
        }

        View timeArrow = findViewById(R.id.startTimeArrow);
        ServiceRequestUiInitializer.setupTimePickerTrigger(
                getSupportFragmentManager(),
                timeArrow,
                vh.startTimeText,
                vh.endTimeText,
                (startTime, endTime) -> {
                    View sUnderline = findViewById(R.id.startTimeUnderline);
                    TextView serviceTimeLabel = findViewById(R.id.serviceTimeLabel);

                    ServiceRequestTimeColorizer.applyTimeColors(
                            adminWillSchedule,
                            ServiceRequestTimeValidator.isOutsideOfficeHours(startTime),
                            ServiceRequestTimeValidator.isOutsideOfficeHours(endTime),
                            vh.startTimeText,
                            vh.endTimeText,
                            sUnderline,
                            serviceTimeLabel
                    );
                }
        );

        ServiceRequestPaymentClickListenerBinder.bindPaymentCardListeners(
                vh.cardGCash, vh.cardMaya, vh.cardBank, vh.cardCOD,
                vh.rbGCash, vh.rbMaya, vh.rbBank, vh.rbCOD,
                method -> {
                    ServiceRequestPaymentSelector.selectPaymentMethod(
                            method,
                            vh.rbCOD, vh.rbGCash, vh.rbMaya, vh.rbBank,
                            vh.cardCOD, vh.cardGCash, vh.cardMaya, vh.cardBank,
                            vh.bankDetailsContainer
                    );
                    refreshTotal();
                }
        );

        View btnUploadReceipt = findViewById(R.id.btnUploadReceipt);
        View idPlaceholder = findViewById(R.id.idPlaceholder);

        ServiceRequestCardClickListenerBinder.bindUploadTriggers(
                this,
                btnUploadReceipt,
                vh.customerCard,
                idPlaceholder,
                vh.takePhotoOrUpload,
                isReceipt -> {
                    isUploadingReceipt = isReceipt;
                    showUploadDialog();
                }
        );

        setupPurchaseTypeHandlers();
    }

    private void handleBackNavigation() {
        if (currentStep > 1) {
            currentStep--;
            updateStepUI();
        }
    }

    private void setupPurchaseTypeHandlers() {
        ServiceRequestPurchaseTypeHandler.setupPurchaseTypeButtons(
                vh.btnSubscription,
                vh.btnOutright,
                vh.btnOccular,
                selectedType -> {}
        );
    }

    private void setupLaunchers() {
        cameraLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
            ServiceRequestLauncherManager.handleCameraResult(result, photoUri, isUploadingReceipt, (uri, isReceipt) -> {
                if (isReceipt) {
                    showReceiptPreview(uri);
                } else {
                    showPreview(uri);
                }
            });
        });

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            ServiceRequestLauncherManager.handleGalleryResult(uri, isUploadingReceipt, (u, isReceipt) -> {
                if (isReceipt) {
                    receiptUri = u;
                    showReceiptPreview(u);
                } else {
                    photoUri = u;
                    showPreview(u);
                }
            });
        });

        fileLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) {
                    if (isUploadingReceipt) {
                        receiptUri = uri;
                        showReceiptPreview(uri);
                    } else {
                        photoUri = uri;
                        showPreview(uri);
                    }
                }
            }
        });

        mapLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                ServiceRequestLauncherSetup.parseMapResult(result.getData(), (address, latitude, longitude) -> {
                    if (address != null && vh.etCustomerAddress != null) {
                        vh.etCustomerAddress.setText(address);
                    }
                    currentLat = latitude;
                    currentLng = longitude;
                });
            }
        });
    }

    private void showReceiptPreview(Uri uri) {
        View receiptPlaceholder = findViewById(R.id.receiptPlaceholder);
        ServiceRequestPhotoHelper.showReceiptPreviewImage(this, uri, vh.imgReceiptPreview, receiptPlaceholder);
    }

    private void showUploadDialog() {
        ServiceRequestImageSourceDialog.showSourceDialog(
                this,
                new ServiceRequestImageSourceDialog.OnImageSourceSelectedListener() {
                    @Override
                    public void onCameraSelected() {
                        boolean hasCamPerm = ContextCompat.checkSelfPermission(
                                ServiceRequestActivity.this,
                                Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED;

                        if (hasCamPerm) {
                            openCamera();
                        } else {
                            ActivityCompat.requestPermissions(
                                    ServiceRequestActivity.this,
                                    new String[]{Manifest.permission.CAMERA},
                                    100
                            );
                        }
                    }

                    @Override
                    public void onGallerySelected() {
                        if (galleryLauncher != null) {
                            PickVisualMediaRequest req = new PickVisualMediaRequest.Builder()
                                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                    .build();
                            galleryLauncher.launch(req);
                        }
                    }

                    @Override
                    public void onFileSelected() {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("image/*");
                        if (fileLauncher != null) {
                            fileLauncher.launch(intent);
                        }
                    }
                }
        );
    }

    private void openCamera() {
        try {
            String timeStamp = String.valueOf(System.currentTimeMillis());
            String fileName = "id_" + timeStamp + ".jpg";
            photoFile = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), fileName);
            photoUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", photoFile);

            if (cameraLauncher != null) {
                cameraLauncher.launch(photoUri);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to open camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showPreview(Uri uri) {
        View placeholder = findViewById(R.id.idPlaceholder);
        ServiceRequestPhotoHelper.showPreviewImage(this, uri, vh.imgPreview, placeholder);
    }

    private void proceedToAnimation() {
        String cName = vh.tvCustomerNameValue != null ? vh.tvCustomerNameValue.getText().toString() : "";
        String cNum = vh.etCustomerNumber != null ? vh.etCustomerNumber.getText().toString() : "";
        String cAddr = vh.etCustomerAddress != null ? vh.etCustomerAddress.getText().toString().trim() : "";
        String cRef = vh.etCustomerRef != null ? vh.etCustomerRef.getText().toString() : "";
        String cDate = vh.displayDate != null ? vh.displayDate.getText().toString() : "";
        String sTime = vh.startTimeText != null ? vh.startTimeText.getText().toString() : "";
        String eTime = vh.endTimeText != null ? vh.endTimeText.getText().toString() : "";
        String rem = vh.remarksInput != null ? vh.remarksInput.getText().toString() : "";

        if (vh.etCustomerAddress != null && !cAddr.isEmpty() && mAuth != null && mAuth.getCurrentUser() != null) {
            CheckBox cbSaveAddress = findViewById(R.id.cbSaveAddressToProfile);
            if (cbSaveAddress != null && cbSaveAddress.isChecked()) {
                FirebaseDatabase.getInstance(DB_URL).getReference("Users")
                        .child(mAuth.getCurrentUser().getUid())
                        .child("address")
                        .setValue(cAddr);
            }
        }

        int itemsTotal = ServiceRequestPriceCalculator.calculateTotal(
                qtyState.qtyWayValve,
                qtyState.qtyCbc,
                qtyState.qtySediment,
                qtyState.qtyAquatal,
                qtyState.qtyInlineFilter,
                qtyState.qtyUvLamp,
                qtyState.qtyTouchPanel,
                qtyState.qtyPbcBoard,
                qtyState.qtySmsf1Cbc,
                qtyState.qtySmsf10Sed
        );
        int serviceFee = 0;

        String method = "COD";
        if (vh.rbGCash != null && vh.rbGCash.isChecked()) {
            method = "GCash";
        } else if (vh.rbMaya != null && vh.rbMaya.isChecked()) {
            method = "Maya";
        } else if (vh.rbBank != null && vh.rbBank.isChecked()) {
            method = "Bank Transfer";
        }

        String bName = (method.equals("Bank Transfer") && vh.bankSpinner != null && vh.bankSpinner.getSelectedItem() != null)
                ? vh.bankSpinner.getSelectedItem().toString() : "";
        String bRef = (method.equals("Bank Transfer") && vh.etBankRef != null)
                ? vh.etBankRef.getText().toString() : "";

        ServiceRequestFormSubmitter.submitRequest(
                this,
                cName, cNum, adminWillSchedule, cAddr, cRef, cDate, sTime, eTime, rem,
                itemsTotal, serviceFee, ServiceRequestItemCalculator.buildPartsSummary(qtyState.toMap()), method, bName, bRef, receiptUri, unitModel,
                currentLat, currentLng, photoUri,
                qtyState.qtyCbc, qtyState.qtySediment, qtyState.qtyAquatal, qtyState.qtyInlineFilter,
                qtyState.qtyUvLamp, qtyState.qtyTouchPanel, qtyState.qtyPbcBoard, qtyState.qtySmsf1Cbc,
                qtyState.qtySmsf10Sed, qtyState.qtyWayValve
        );
        finish();
    }

    private void fetchCustomerDetails() {
        if (mAuth == null || mAuth.getUid() == null) {
            return;
        }

        FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(mAuth.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                ServiceRequestFirebaseListener.parseCustomerSnapshot(s, (fullName, mobile, address, refNo, latitude, longitude) -> {
                    if (vh.tvCustomerNameValue != null && fullName != null) {
                        vh.tvCustomerNameValue.setText(fullName);
                    }

                    if (vh.etCustomerNumber != null && mobile != null) {
                        vh.etCustomerNumber.setText(mobile);
                    }

                    if (vh.etCustomerAddress != null && address != null) {
                        vh.etCustomerAddress.setText(address);
                    }

                    if (vh.etCustomerRef != null && refNo != null) {
                        vh.etCustomerRef.setText(refNo);
                    }

                    if (latitude != null) {
                        currentLat = latitude;
                    }

                    if (longitude != null) {
                        currentLng = longitude;
                    }

                    if (unitModel == null || unitModel.isEmpty()) {
                        unitModel = s.child("unitModel").getValue(String.class);
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupQuantityHandlers() {
        ServiceRequestQuantityViewBinder.bindAllQuantityButtons(this, this::updateQuantityValue);
    }

    private void updateQuantityValue(String key, boolean increment, TextView display) {
        qtyState.updateQuantity(key, increment, display);
        refreshTotal();
    }

    private void refreshTotal() {
        int itemsTotal = ServiceRequestPriceCalculator.calculateTotal(
                qtyState.qtyWayValve,
                qtyState.qtyCbc,
                qtyState.qtySediment,
                qtyState.qtyAquatal,
                qtyState.qtyInlineFilter,
                qtyState.qtyUvLamp,
                qtyState.qtyTouchPanel,
                qtyState.qtyPbcBoard,
                qtyState.qtySmsf1Cbc,
                qtyState.qtySmsf10Sed
        );
        int serviceFee = 0;
        int grandTotal = itemsTotal + serviceFee;

        String formattedFee = String.format(Locale.getDefault(), "PHP %,d.00", serviceFee);
        String formattedGrand = String.format(Locale.getDefault(), "PHP %,d.00", grandTotal);

        if (vh.tvServiceFee != null) {
            vh.tvServiceFee.setText(formattedFee);
        }

        if (vh.tvPaymentTotal != null) {
            vh.tvPaymentTotal.setText(formattedGrand);
        }

        if (vh.tvBankAmount != null) {
            vh.tvBankAmount.setText(formattedGrand);
        }
    }

    private void setupNavigation() {
        ServiceRequestStepListenerBinder.bindNavigationButtons(this, step -> {
            if (step == 1) {
                String problem = vh.remarksInput != null ? vh.remarksInput.getText().toString().trim() : "";
                if (problem.isEmpty() || problem.length() < 5) {
                    if (vh.remarksInput != null) {
                        vh.remarksInput.setError("Detailing your concern is required for a better service assessment.");
                        vh.remarksInput.requestFocus();
                    }
                    Toast.makeText(this, "Please provide a brief description of the issue to proceed.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Calendar now = Calendar.getInstance();
                int hour = now.get(Calendar.HOUR_OF_DAY);
                int dayOfWeek = now.get(Calendar.DAY_OF_WEEK);

                adminWillSchedule = (dayOfWeek == Calendar.SUNDAY || hour >= 17 || hour < 8);

                if (adminWillSchedule) {
                    if (vh.startTimeText != null) {
                        vh.startTimeText.setText("To be confirmed");
                    }

                    if (vh.endTimeText != null) {
                        vh.endTimeText.setText("To be confirmed");
                    }
                }

                analyzeProblemAndSuggest(problem);
                currentStep = 2;
                updateStepUI();
            } else if (step == 2) {
                if (adminWillSchedule) {
                    currentStep = 3;
                    updateStepUI();
                    return;
                }

                String start = vh.startTimeText != null ? vh.startTimeText.getText().toString() : "";
                String end = vh.endTimeText != null ? vh.endTimeText.getText().toString() : "";

                if (ServiceRequestTimeValidator.isOutsideOfficeHours(start) || ServiceRequestTimeValidator.isOutsideOfficeHours(end)) {
                    showTimeWarning();
                    return;
                }

                currentStep = 3;
                updateStepUI();
            } else if (step == 3) {
                if (qtyState.hasNoItemsSelected()) {
                    new AlertDialog.Builder(this)
                            .setTitle("No Items Selected")
                            .setMessage("Please select at least one item to proceed.")
                            .setPositiveButton("OK", null)
                            .show();
                    return;
                }

                currentStep = 4;
                updateStepUI();
            }
        });
    }

    private void analyzeProblemAndSuggest(String problem) {
        ServiceRequestProblemAnalyzer.AnalysisResult res = ServiceRequestProblemAnalyzer.analyzeProblemText(problem);
        qtyState.qtyWayValve = res.qtyWayValve;
        qtyState.qtyCbc = res.qtyCbc;
        qtyState.qtySediment = res.qtySediment;
        qtyState.qtyAquatal = res.qtyAquatal;
        qtyState.qtyInlineFilter = res.qtyInline;
        qtyState.qtyUvLamp = res.qtyUvLamp;
        qtyState.qtyTouchPanel = res.qtyTouchPanel;
        qtyState.qtyPbcBoard = res.qtyPbcBoard;
        qtyState.qtySmsf1Cbc = res.qtySmsf1;
        qtyState.qtySmsf10Sed = res.qtySmsf10;

        ServiceRequestProblemAnalyzer.updateAllQtyDisplays(this, res);
        refreshTotal();
    }

    private void updateStepUI() {
        TextView tv1 = findViewById(R.id.circleText1);
        TextView tv2 = findViewById(R.id.circleText2);
        TextView tv3 = findViewById(R.id.circleText3);
        TextView tv4 = findViewById(R.id.circleText4);

        CardView c1 = findViewById(R.id.circleNumber1);
        CardView c2 = findViewById(R.id.circleNumber2);
        CardView c3 = findViewById(R.id.circleNumber3);
        CardView c4 = findViewById(R.id.circleNumber4);

        TextView lb1 = findViewById(R.id.label1);
        TextView lb2 = findViewById(R.id.label2);
        TextView lb3 = findViewById(R.id.label3);
        TextView lb4 = findViewById(R.id.label4);

        View l1 = findViewById(R.id.line1);
        View l2 = findViewById(R.id.line2);
        View l3 = findViewById(R.id.line3);

        ServiceRequestStepUiManager.updateStepUI(currentStep, tv1, c1, lb1, tv2, c2, lb2, tv3, c3, lb3, tv4, c4, lb4, l1, l2, l3);

        View container1 = findViewById(R.id.step1MainContainer);
        View container2 = findViewById(R.id.step2MainContainer);
        View container3 = findViewById(R.id.step3MainContainer);
        View container4 = findViewById(R.id.step4MainContainer);

        ServiceRequestStepController.showStep(currentStep, container1, container2, container3, container4, null);

        View stepBtn1 = findViewById(R.id.buttonNext);
        View stepBtn2 = findViewById(R.id.buttonNext2);
        View stepBtn3 = findViewById(R.id.buttonNext3);
        View stepBtnSubmit = findViewById(R.id.buttonSubmit);

        ServiceRequestStepController.showStep(currentStep, stepBtn1, stepBtn2, stepBtn3, stepBtnSubmit, null);

        if (currentStep == 4) {
            refreshTotal();
        }

        ServiceRequestNavigationManager.updateBackButtonVisibility(vh.btnBackNav, currentStep);
    }
}
