/*
 * Copyright 2026. Huawei Technologies Co., Ltd. All rights reserved.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package com.huawei.arengine.demos.java.arpose.rendering;

import android.app.Activity;

import com.huawei.arengine.demos.common.BaseRendererManager;
import com.huawei.arengine.demos.common.LogUtil;
import com.huawei.hiar.ARTrackable;

import java.util.Locale;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Prints the current camera pose each time the tracking state is valid.
 *
 * @author hw
 * @since 2026-12-13
 */
public class ARPoseRendererManager extends BaseRendererManager implements BaseRendererManager.BaseRenderer {
    private static final String TAG = ARPoseRendererManager.class.getSimpleName();

    private static final long PRINT_INTERVAL_MS = 500L;

    private long mLastPrintTime;

    /**
     * Creates the ARPose renderer.
     *
     * @param activity Activity that owns this renderer.
     */
    public ARPoseRendererManager(Activity activity) {
        mActivity = activity;
        setRenderer(this);
    }

    @Override
    public void surfaceCreated(GL10 gl, EGLConfig config) {
    }

    @Override
    public void surfaceChanged(GL10 gl, int width, int height) {
    }

    @Override
    public void drawFrame(GL10 gl) {
        long now = System.currentTimeMillis();
        if (now - mLastPrintTime < PRINT_INTERVAL_MS || mArCamera == null) {
            return;
        }
        if (mArCamera.getTrackingState() != ARTrackable.TrackingState.TRACKING) {
            return;
        }

        com.huawei.hiar.ARPose pose = mArCamera.getPose();
        if (pose == null) {
            LogUtil.warn(TAG, "ARPose is null.");
            return;
        }

        String values = String.format(Locale.US,
            "tx=%.6f\nty=%.6f\ntz=%.6f\nqx=%.6f\nqy=%.6f\nqz=%.6f\nqw=%.6f",
            pose.tx(), pose.ty(), pose.tz(), pose.qx(), pose.qy(), pose.qz(), pose.qw());
        LogUtil.debug(TAG, values);

        if (mActivity != null && mTextView != null) {
            mActivity.runOnUiThread(() -> mTextView.setText(values));
        }
        mLastPrintTime = now;
    }
}
