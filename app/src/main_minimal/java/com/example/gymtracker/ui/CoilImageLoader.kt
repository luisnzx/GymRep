package com.example.gymtracker.ui

import android.content.Context
import coil.Coil
import coil.ImageLoader
import coil.decode.GifDecoder

/**
 * Installs an app-wide Coil [ImageLoader] that decodes animated GIFs.
 *
 * coil-gif 2.5.0 ships [GifDecoder]; without it Coil shows only the first
 * frame. Registered globally (Coil.setImageLoader) so every Coil request —
 * exercise videos and avatars — animates, not just the video overlay.
 *
 * Note: ImageDecoderDecoder.Factory does not exist in Coil 2.5.0 (it arrived in
 * a later release), so no API-gated factory is referenced here; GifDecoder
 * handles animation on every API level.
 */
object CoilImageLoader {
    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        val app = context.applicationContext
        val loader = ImageLoader.Builder(app)
            .components {
                add(GifDecoder.Factory())
            }
            .build()
        Coil.setImageLoader(loader)
        installed = true
    }
}
