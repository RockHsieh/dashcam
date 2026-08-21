package com.arimacomm.dashcam;

import android.app.Activity;
import android.content.Intent;
import android.hardware.Camera;
import android.os.Bundle;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;

import java.io.IOException;
import java.util.List;

public class MainActivity extends Activity implements SurfaceHolder.Callback {
    public static SurfaceView mSurfaceView;
    public static SurfaceHolder mSurfaceHolder = null;
    public static boolean permissionIsShow = false;
    public static boolean isRecording = false;
    public static Camera cameraObject = null;
    private Button recBtn;
    private PermissionManager mPermissionManager;
    private String CAF_VIDEO = Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isRecording) {
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        recBtn = (Button) findViewById(R.id.button_capture);
        mSurfaceView = (SurfaceView) findViewById(R.id.camera_preview);
        Log.d("><>", "onCreate");
        mSurfaceHolder = mSurfaceView.getHolder();
        mSurfaceHolder.addCallback(this);
        mPermissionManager = new PermissionManager(this);
    }

    private void setStartPreview() {
        Log.d("><>", "setStartPreview");
        Camera.Parameters params = cameraObject.getParameters();
        List<String> focusModes = params.getSupportedFocusModes();
        String supportedMode = focusModes.contains(CAF_VIDEO) ? CAF_VIDEO : "";
        if (!supportedMode.equals("")) {
            params.setFocusMode(supportedMode);
            cameraObject.setParameters(params);
            Log.d("><>", "setFocusMode");
        }

        try {
            cameraObject.setPreviewDisplay(mSurfaceHolder);
            cameraObject.startPreview();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("><>", "onResume "+ permissionIsShow);
        if (permissionIsShow) {
            permissionIsShow = false;
        } else {
            if (!mPermissionManager.requestCameraLaunchPermission()) {return;}
        }
        if (cameraObject == null) {
            cameraObject = Camera.open(0);
        }
        if ((mSurfaceHolder != null)&&(isRecording == false)) {
            setStartPreview();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isRecording) {
            return;
        }
        Log.d("><>", "onDestroy");
        cameraObject.stopPreview();
        cameraObject.release();
        cameraObject = null;
        mSurfaceHolder = null;
        permissionIsShow = false;
        isRecording = false;
    }

    @Override
    public void onBackPressed() {
        Log.d("><>", "onBackPressed");
        if (isRecording) {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_HOME);
            startActivity(intent);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        Log.d("><>", "surfaceCreated");
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        Log.d("><>", "surfaceChanged");
        Log.d("><>", "isRecording= " + isRecording);
        if (isRecording) {
            stopService(new Intent(MainActivity.this, RecordingService.class));
        }

        if (cameraObject != null) {
            cameraObject.stopPreview();
            setStartPreview();
        }

        if (isRecording) {
            Intent intent = new Intent(MainActivity.this, RecordingService.class);
            startService(intent);
        }
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        Log.d("><>", "surfaceDestroyed");
    }

    public void onRec (View view) {
        if (isRecording) {
            isRecording = false;
            recBtn.setText("Record");

            stopService(new Intent(MainActivity.this, RecordingService.class));
        } else {
            isRecording = true;
            recBtn.setText("Stop");

            Intent intent = new Intent(MainActivity.this, RecordingService.class);
            startService(intent);
        }
    }
}