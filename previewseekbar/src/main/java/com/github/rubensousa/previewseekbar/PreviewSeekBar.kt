package com.github.rubensousa.previewseekbar

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.appcompat.widget.AppCompatSeekBar
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.github.rubensousa.previewseekbar.PreviewBar.OnPreviewVisibilityListener
import com.github.rubensousa.previewseekbar.animator.PreviewAnimator

/**
 * A [PreviewBar] that extends from [AppCompatSeekBar].
 */
class PreviewSeekBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = androidx.appcompat.R.attr.seekBarStyle
) : AppCompatSeekBar(context, attrs, defStyleAttr), PreviewBar {
    private var delegate: PreviewDelegate? = null
    private var previewId = NO_ID
    private var scrubberColor = 0

    init {
        init(context, attrs)
    }

    private fun init(context: Context, attrs: AttributeSet?) {
        delegate = PreviewDelegate(this)

        val typedArray = context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.PreviewSeekBar, 0, 0
        )

        val themeTypedArray = context.theme.obtainStyledAttributes(
            intArrayOf(androidx.appcompat.R.attr.colorAccent)
        )

        val defaultThumbColor = themeTypedArray.getColor(0, 0)

        themeTypedArray.recycle()

        previewId = typedArray.getResourceId(
            R.styleable.PreviewSeekBar_previewFrameLayout,
            NO_ID
        )

        scrubberColor = typedArray.getColor(
            R.styleable.PreviewSeekBar_previewThumbTint,
            defaultThumbColor
        )

        setPreviewThumbTint(scrubberColor)

        delegate!!.setAnimationEnabled(
            typedArray.getBoolean(
                R.styleable.PreviewSeekBar_previewAnimationEnabled, true
            )
        )
        delegate!!.setPreviewEnabled(
            typedArray.getBoolean(
                R.styleable.PreviewSeekBar_previewEnabled, true
            )
        )
        delegate!!.setAutoHidePreview(
            typedArray.getBoolean(
                R.styleable.PreviewSeekBar_previewAutoHide, true
            )
        )
        typedArray.recycle()

        // Register a custom listener to handle the previews
        super.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                delegate!!.onScrubMove(progress, fromUser)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                delegate!!.onScrubStart()
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                delegate!!.onScrubStop()
            }
        })
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (!delegate!!.isPreviewViewAttached() && !isInEditMode) {
            val previewView: FrameLayout? = PreviewDelegate.Companion.findPreviewView(
                parent as ViewGroup, previewId
            )
            if (previewView != null) {
                delegate!!.attachPreviewView(previewView)
            }
        }
    }

    @Synchronized
    override fun setProgress(progress: Int) {
        super.setProgress(progress)
        // This can be called by the constructor of the PreviewSeekBar
        if (delegate != null) {
            delegate!!.updateProgress(progress, getMax())
        }
    }

    @Synchronized
    override fun setMax(max: Int) {
        super.setMax(max)
        // This can be called by the constructor of the PreviewSeekBar
        if (delegate != null) {
            delegate!!.updateProgress(getProgress(), getMax())
        }
    }

    /**
     * Use a [OnScrubListener]
     * instead with [PreviewSeekBar.addOnScrubListener]
     */
    override fun setOnSeekBarChangeListener(l: OnSeekBarChangeListener?) {
    }

    override fun attachPreviewView(previewView: FrameLayout) {
        delegate!!.attachPreviewView(previewView)
    }

    override fun setPreviewThumbTint(color: Int) {
        val drawable = DrawableCompat.wrap(thumb)
        DrawableCompat.setTint(drawable, color)
        thumb = drawable
        scrubberColor = color
    }

    override fun setPreviewThumbTintResource(colorResource: Int) {
        setPreviewThumbTint(ContextCompat.getColor(context, colorResource))
    }

    override fun getScrubberColor(): Int {
        return scrubberColor
    }

    override fun isShowingPreview(): Boolean {
        return delegate!!.isShowingPreview()
    }

    override fun isPreviewEnabled(): Boolean {
        return delegate!!.isPreviewEnabled()
    }

    override fun setPreviewEnabled(enabled: Boolean) {
        delegate!!.setPreviewEnabled(enabled)
    }

    override fun showPreview() {
        delegate!!.show()
    }

    override fun hidePreview() {
        delegate!!.hide()
    }

    override fun setAutoHidePreview(autoHide: Boolean) {
        delegate!!.setAutoHidePreview(autoHide)
    }

    override fun setPreviewLoader(previewLoader: PreviewLoader?) {
        delegate!!.setPreviewLoader(previewLoader)
    }

    override fun addOnScrubListener(listener: PreviewBar.OnScrubListener?) {
        delegate!!.addOnScrubListener(listener)
    }

    override fun removeOnScrubListener(listener: PreviewBar.OnScrubListener?) {
        delegate!!.removeOnScrubListener(listener)
    }

    override fun addOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?) {
        delegate!!.addOnPreviewVisibilityListener(listener)
    }

    override fun removeOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?) {
        delegate!!.removeOnPreviewVisibilityListener(listener)
    }

    override fun setPreviewAnimator(animator: PreviewAnimator) {
        delegate!!.setAnimator(animator)
    }

    override fun setPreviewAnimationEnabled(enable: Boolean) {
        delegate!!.setAnimationEnabled(enable)
    }

    fun setProgressTint(@ColorInt color: Int) {
        val drawable = DrawableCompat.wrap(progressDrawable)
        DrawableCompat.setTint(drawable, color)
        progressDrawable = drawable
    }

    fun setProgressTintResource(@ColorRes colorResource: Int) {
        setProgressTint(ContextCompat.getColor(context, colorResource))
    }
}
