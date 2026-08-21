package com.arimacomm.dashcam;

import android.os.StatFs;
import android.util.Log;

public class DirManager {
    private static String patch;

    public DirManager(String patch) {
        this.patch = patch;
    }

    public long getLeftStorage() {
        StatFs sf = new StatFs(this.patch);
        long bs = sf.getBlockSizeLong();
        long ab = sf.getAvailableBlocksLong();
        Log.v("><>", "left storage: " + (bs*ab)/1048576 + "_MB");
        return (bs*ab)/1048576;
    }
}
