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

package com.huawei.arengine.demos.java.arpose;

import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.WindowManager;

import com.huawei.arengine.demos.R;
import com.huawei.arengine.demos.common.BaseActivity;
import com.huawei.arengine.demos.java.arpose.rendering.ARPoseRendererManager;
import com.huawei.hiar.ARConfigBase;
import com.huawei.hiar.ARSession;
import com.huawei.hiar.ARWorldTrackingConfig;

/**
 * Demonstrates reading and printing the camera ARPose.
 *
 * @author hw
 * @since 2026-12-13
 */
public class ARPose extends BaseActivity {
    private static final int OPENGLES_VERSION = 2;

    private ARPoseRendererManager mArPoseRendererManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.arpose_activity_main);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        mSurfaceView = findViewById(R.id.arpose_surfaceview);
        mSurfaceView.setPreserveEGLContextOnPause(true);
        mSurfaceView.setEGLContextClientVersion(OPENGLES_VERSION);
        mSurfaceView.setEGLConfigChooser(8, 8, 8, 8, 16, 0);

        mArPoseRendererManager = new ARPoseRendererManager(this);
        mArPoseRendererManager.setDisplayRotationManager(mDisplayRotationManager);
        mArPoseRendererManager.setTextView(findViewById(R.id.arpose_values));

        mSurfaceView.setRenderer(mArPoseRendererManager);
        mSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mArSession == null) {
            try {
                mArSession = new ARSession(getApplicationContext());
                mArConfigBase = new ARWorldTrackingConfig(mArSession);
                ((ARWorldTrackingConfig) mArConfigBase).setFocusMode(ARConfigBase.FocusMode.AUTO_FOCUS);
                mArSession.configure(mArConfigBase);
            } catch (Exception capturedException) {
                setMessageWhenError(capturedException);
            }
            if (errorMessage != null) {
                stopArSession();
                return;
            }
        }
        sessionResume(mArPoseRendererManager);
    }
}
