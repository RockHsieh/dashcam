package com.arimacomm.dashcam;

import android.Manifest;
import android.content.pm.PackageManager;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class PermissionManager {
    private static final int CAM_REQUEST_CODE_ASK_LAUNCH_PERMISSION = 100;
    private final MainActivity mActivity;
    private List<String> mLaunchPermissionList = new ArrayList<String>();

    public PermissionManager(MainActivity activity) {
        mActivity = activity;
        initCameraLaunchPermissionList();
    }

    private void initCameraLaunchPermissionList() {
        mLaunchPermissionList.add(Manifest.permission.CAMERA);
        mLaunchPermissionList.add(Manifest.permission.RECORD_AUDIO);
        mLaunchPermissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
    }

    private List<String> getNeedCheckPermissionList(List<String> permissionList) {
        if (permissionList.size() <= 0) {
            return permissionList;
        }
        List<String> needCheckPermissionList = new ArrayList<String>();
        for (String permission : permissionList) {
            if (ContextCompat.checkSelfPermission(mActivity, permission) != PackageManager.PERMISSION_GRANTED) {
                needCheckPermissionList.add(permission);
            }
        }
        return needCheckPermissionList;
    }

    public boolean requestCameraLaunchPermission() {
        List<String> needCheckPermissionList = getNeedCheckPermissionList(mLaunchPermissionList);
        if (needCheckPermissionList.size() > 0) {
            ActivityCompat.requestPermissions(mActivity, needCheckPermissionList.toArray(
                    new String[needCheckPermissionList.size()]), CAM_REQUEST_CODE_ASK_LAUNCH_PERMISSION);
            MainActivity.permissionIsShow = true;
            Log.d("><>", "requestCameraLaunchPermission done r 0");
            return false;
        }
        MainActivity.permissionIsShow = false;
        Log.d("><>", "requestCameraLaunchPermission done r 1");
        return true;
    }
}
