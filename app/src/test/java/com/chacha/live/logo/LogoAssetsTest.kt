package com.chacha.live.logo

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.bumptech.glide.Priority
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.data.DataFetcher
import com.bumptech.glide.load.model.AssetUriLoader
import java.io.InputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 台标本地化守护：932 个台标必须在 assets 里，名字按上游原样入包，Glide 的 asset 加载器能取到流。
 *
 * 台标名含中文，但 aapt2 打包时不写 zip 的 UTF-8 标志位，Robolectric 在宿主侧按本地编码解 zip 名，
 * 中文名 open() 会 FileNotFound；设备端 AssetManager 按原始字节匹配，不受影响。
 * 因此取流用 ASCII 名台标验证，中文名的字节是否原样入包由 list() 断言。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LogoAssetsTest {

    private val assets = ApplicationProvider.getApplicationContext<Context>().assets

    @Test
    fun bundlesAllLogos() {
        val names = assets.list("logos").orEmpty()

        assertEquals("台标数量必须与上游 tv/ 目录一致；新增频道靠 tvg-logo 兜底", 932, names.size)
        assertTrue("台标必须是 .webp", names.all { it.endsWith(".webp") })
        assertTrue("中文台标名没有原样入包", names.contains("湖南卫视.webp"))
    }

    @Test
    fun commonChannelsResolveToBundledLogo() {
        val index = LogoIndex(assets.list("logos").orEmpty().map { it.removeSuffix(".webp") })
        val titles = listOf(
            "CCTV-1 综合",
            "CCTV5+体育赛事",
            "CCTV-4K 超高清",
            "湖南卫视高清",
            "上海东方卫视",
            "江苏卫视4K",
            "CHC动作电影",
        )

        titles.forEach { title ->
            val logo = index.find(LogoName.candidates(title))
            assertTrue("$title 在本地台标库里取不到台标", logo != null)
        }
    }

    @Test
    fun glideLoadsLogoFromAssetUri() {
        val uri = Uri.parse("file:///android_asset/logos/CCTV1.webp")
        val loader = AssetUriLoader<InputStream>(assets, AssetUriLoader.StreamFactory(assets))

        assertTrue("Glide 不认这个 asset URI", loader.handles(uri))

        var loaded: InputStream? = null
        var failure: Exception? = null
        val loadData = loader.buildLoadData(uri, 0, 0, Options())!!
        loadData.fetcher.loadData(
            Priority.NORMAL,
            object : DataFetcher.DataCallback<InputStream> {
                override fun onDataReady(data: InputStream?) {
                    loaded = data
                }

                override fun onLoadFailed(e: Exception) {
                    failure = e
                }
            }
        )

        assertNull("Glide 加载 asset 失败：${failure?.message}", failure)
        loaded!!.use { assertTrue("Glide 取到的流是空的", it.readBytes().isNotEmpty()) }
    }
}
