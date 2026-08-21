package com.arimacomm.dashcam;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.hardware.Camera;
import android.media.CamcorderProfile;
import android.media.MediaRecorder;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;
import android.widget.RemoteViews;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class RecordingService extends Service {
    private static Camera mServiceCamera;
    private static MediaRecorder mMediaRecorder;
    private static boolean mRecordingStatus = false;
    private static final int LEFT_STORAGE_BUFFER = 35;
    private RemoteViews mNotificationView = null;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("><>", "Service onCreate");
        mServiceCamera = MainActivity.cameraObject;

        if (mRecordingStatus == false) {
            startRecording();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        Log.d("><>", "Service onDestroy");
        stopRecording();
        super.onDestroy();
    }

    public void startRecording(){
        Log.d("><>", "startRecording");
        mMediaRecorder = new MediaRecorder();
        mMediaRecorder.setCamera(mServiceCamera);
        mMediaRecorder.setAudioSource(MediaRecorder.AudioSource.CAMCORDER);
        mMediaRecorder.setVideoSource(MediaRecorder.VideoSource.CAMERA);
        mMediaRecorder.setProfile(CamcorderProfile.get(CamcorderProfile.QUALITY_480P));

        File internalDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File vrDir = new File(internalDir, "dashcam");
        if (!vrDir.exists()) {
            vrDir.mkdir();
        }

        DirManager mDirManager = new DirManager(internalDir.getPath());
        if (mDirManager.getLeftStorage() < LEFT_STORAGE_BUFFER) {
            File mDir = new File(vrDir.toString());
            File[] fileList = mDir.listFiles();
            Arrays.sort(fileList);
            /*
            for (int j=0 ; j<fileList.length ; j++) {
                Log.v("><>", "file[" + j + "]= " + fileList[j].getName());
            }
            */
            int i = 0;
            while (mDirManager.getLeftStorage() < LEFT_STORAGE_BUFFER) {
                Log.v("><>", "delete file[" + i + "]");
                fileList[i].delete();
                i++;
            }
        }

        File file = new File(vrDir, System.currentTimeMillis() + ".3gp");
        mMediaRecorder.setOutputFile(file.getAbsolutePath());
        mMediaRecorder.setVideoFrameRate(30);

        mMediaRecorder.setMaxDuration(1000 * 30);
        mMediaRecorder.setOnInfoListener(new MediaRecorder.OnInfoListener() {
            @Override
            public void onInfo(MediaRecorder mr, int what, int extra) {
            if(what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                stopRecording();
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {}
                startRecording();
            }
            }
        });

        try {
            mServiceCamera.unlock();

            mMediaRecorder.prepare();
            mMediaRecorder.start();

            mRecordingStatus = true;
        } catch (IOException e) {
            e.printStackTrace();
        }

        showNotification();
    }

    public void stopRecording() {
        Log.d("><>", "stopRecording");
        try {
            mServiceCamera.reconnect();
        } catch (IOException e) {
            e.printStackTrace();
        }
        mMediaRecorder.stop();
        mMediaRecorder.reset();
        mMediaRecorder.release();
        mRecordingStatus = false;

        hideNotification();
    }

    private void showNotification() {
        mNotificationView = new RemoteViews(getPackageName(), R.layout.notification);
        mNotificationView.setTextViewText(R.id.app_name, getResources().getString(R.string.app_name) + " Recording");
        Intent intent = new Intent("com.arimacomm.dashcam.MainActivity");
        PendingIntent pIntent = PendingIntent.getActivity(RecordingService.this, 0, intent, 0);
        mNotificationView.setOnClickPendingIntent(R.id.app_icon, pIntent);

        Notification notification = new Notification();
        notification.contentView = mNotificationView;
        notification.flags |= Notification.FLAG_ONGOING_EVENT;
        notification.icon = R.mipmap.ic_launcher_round;
        notification.contentIntent = pIntent;
        startForeground(1, notification);
    }

    private void hideNotification() {
        stopForeground(true);
    }
}