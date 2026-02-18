package com.example.smd_6b_s26_5;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

public class MainActivity extends AppCompatActivity implements NamesFragment.OnPersonClicked {
    private final int CAMERA_REQUEST_CODE = 1;
    private final int SMS_REQUEST_CODE = 2;
    Person person;
    ImageView ivProfilePic, ivCall, ivEdit;
    TextView tvName;
    Button btnSetProfilePic, btnSendMessage, btnDelete, btnAddNewPerson;
    FragmentManager manager;
    boolean isFirst = false;
    DetailFragment detailFragment;
    NamesFragment namesFragment;
    AddPersonFragment addPersonFragment;
    View addPersonFragmentView, detailFragmentView;

    ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        init();

        btnSetProfilePic.setOnClickListener((v)->{
            checkCameraPersmissions();
        });

        btnSendMessage.setOnClickListener((v)->{
            checkMessagePermissions();
        });


    }

    private void checkMessagePermissions() {
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED)
        {
            sendMessage();
        }
        else
        {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_REQUEST_CODE);
        }
    }

    private void checkCameraPersmissions() {
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED)
        {
            openCamera();
        }
        else
        {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_REQUEST_CODE);
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == CAMERA_REQUEST_CODE)
        {
            if(grantResults.length>0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            {
                openCamera();
            }
            else
            {
                Toast.makeText(this, "You have to give permission of camera", Toast.LENGTH_SHORT).show();
            }
        }
        if(requestCode == SMS_REQUEST_CODE)
        {
            if(grantResults.length>0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            {
                sendMessage();
            }
            else
            {
                Toast.makeText(this, "You have to give permission to send message", Toast.LENGTH_SHORT).show();
            }
        }

    }

    private void sendMessage() {

        View v = LayoutInflater.from(this).inflate(R.layout.send_message_dialog_design, null);
        EditText etPhoneNumber = v.findViewById(R.id.etPhoneDialog);
        EditText etMessage = v.findViewById(R.id.etMessageDialog);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Send Message")
                .setView(v)
                .setPositiveButton("Send", (a, b)->{
                    SmsManager.getDefault()
                            .sendTextMessage(
                                    etPhoneNumber.getText().toString().trim(),
                                    null,
                                    etMessage.getText().toString().trim(),
                                    null,
                                    null);
                })
                .setNegativeButton("Cancel", (a, b)->{});

        builder.create().show();
    }

    private void openCamera() {
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(i);
    }

    private void init()
    {
        manager = getSupportFragmentManager();

        // fragments
        detailFragment = (DetailFragment) manager.findFragmentById(R.id.detailFragmentId);
        namesFragment = (NamesFragment) manager.findFragmentById(R.id.namesFragmentId);
        addPersonFragment = (AddPersonFragment) manager.findFragmentById(R.id.addPersonFragmentId);

        // views
        addPersonFragmentView = addPersonFragment.requireView();
        detailFragmentView = detailFragment.requireView();

        // hooks
        ivProfilePic = detailFragmentView.findViewById(R.id.ivProfilePic);
        ivEdit = detailFragmentView.findViewById(R.id.ivEdit);
        tvName = detailFragmentView.findViewById(R.id.tvName);
        ivCall = detailFragmentView.findViewById(R.id.ivCall);
        btnSendMessage = detailFragmentView.findViewById(R.id.btnSendMessage);
        btnDelete = detailFragmentView.findViewById(R.id.btnDeletePerson);
        btnSetProfilePic = detailFragmentView.findViewById(R.id.btnSetProfilePic);
        btnAddNewPerson = addPersonFragmentView.findViewById(R.id.btnAddNewPerson);

        toggleViews(0);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                (result)->{
                   Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                   ivProfilePic.setImageBitmap(bitmap);
                   person.setBitmap(bitmap);
                }
        );

    }

    private void toggleViews(int i) {
        if(i == 0)
        {
            ivProfilePic.setVisibility(GONE);
            ivCall.setVisibility(GONE);
            ivEdit.setVisibility(GONE);
            btnSendMessage.setVisibility(GONE);
            btnDelete.setVisibility(GONE);
            tvName.setVisibility(GONE);
            btnSetProfilePic.setVisibility(GONE);
        }
        else
        {
            ivProfilePic.setVisibility(VISIBLE);
            ivCall.setVisibility(VISIBLE);
            ivEdit.setVisibility(VISIBLE);
            btnSendMessage.setVisibility(VISIBLE);
            btnDelete.setVisibility(VISIBLE);
            tvName.setVisibility(VISIBLE);
            btnSetProfilePic.setVisibility(VISIBLE);
            tvName.setText(person.getName());
            if(person.getBitmap()!=null)
            {
                ivProfilePic.setImageBitmap(person.getBitmap());
            }
        }
    }


    public void onPersonClick(Person p)
    {
        person = p;

        if(isFirst == false)
        {
            isFirst=true;
            toggleViews(1);
        }
    }
}