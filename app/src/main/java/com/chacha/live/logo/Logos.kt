package com.chacha.live.logo

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.Log
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import java.io.IOException

/**
 * 台标从 APK 内置资源读取：按频道名查本地索引，库里没有的频道回退源 tvg-logo。
 */
object Logos {

    private const val TAG = "Logos"
    private const val DIR = "logos"
    private const val EXT = ".webp"
    private const val ASSET_PREFIX = "file:///android_asset/"

    private var index = LogoIndex()

    private val failed = HashSet<String>()

    fun init(context: Context) {
        index = LogoIndex(assetNames(context))
    }

    fun load(view: ImageView, title: String, sourceLogo: String, width: Int = 0, height: Int = 0) {
        view.setImageDrawable(null)
        val file = if (title.isBlank()) null else index.find(LogoName.candidates(title))
        if (file == null) {
            showFallback(view, sourceLogo, width, height)
            return
        }
        request(view, ASSET_PREFIX + DIR + "/" + file + EXT, width, height)
    }

    private fun assetNames(context: Context): List<String> = try {
        context.assets.list(DIR).orEmpty()
            .filter { it.endsWith(EXT, ignoreCase = true) }
            .map { it.dropLast(EXT.length) }
    } catch (e: IOException) {
        Log.i(TAG, "list logos failed ${e.message}")
        emptyList()
    }

    private fun showFallback(view: ImageView, sourceLogo: String, width: Int, height: Int) {
        if (sourceLogo.isEmpty() || sourceLogo in failed) {
            return
        }
        request(view, sourceLogo, width, height, object : RequestListener<Drawable> {
            override fun onLoadFailed(
                e: GlideException?,
                model: Any?,
                target: Target<Drawable>,
                isFirstResource: Boolean,
            ): Boolean {
                failed.add(sourceLogo)
                return false
            }

            override fun onResourceReady(
                resource: Drawable,
                model: Any,
                target: Target<Drawable>,
                dataSource: DataSource,
                isFirstResource: Boolean,
            ): Boolean = false
        })
    }

    private fun request(
        view: ImageView,
        url: String,
        width: Int,
        height: Int,
        listener: RequestListener<Drawable>? = null,
    ) {
        val builder = Glide.with(view).load(url)
        if (width > 0 && height > 0) {
            builder.override(width, height)
        }
        listener?.let(builder::listener)
        builder.centerInside().into(view)
    }
}
