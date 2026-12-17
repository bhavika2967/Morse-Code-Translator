package com.morsecode.translator

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager

class MorseFlashlightController(context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val torchCameraId: String? by lazy {
        runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val characteristics = cameraManager.getCameraCharacteristics(id)
                characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    val isAvailable: Boolean
        get() = torchCameraId != null

    fun setTorch(enabled: Boolean) {
        val id = torchCameraId ?: return
        runCatching {
            cameraManager?.setTorchMode(id, enabled)
        }
    }
}
