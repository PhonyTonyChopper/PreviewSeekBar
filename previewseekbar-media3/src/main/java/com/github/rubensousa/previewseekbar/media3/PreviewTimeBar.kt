/*
 * Copyright 2017 Rúben Sousa
 * Copyright 2025 AbandonedCart
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.github.rubensousa.previewseekbar.media3

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.DefaultTimeBar
import androidx.media3.ui.TimeBar
import com.github.rubensousa.previewseekbar.PreviewBar
import com.github.rubensousa.previewseekbar.PreviewBar.OnPreviewVisibilityListener
import com.github.rubensousa.previewseekbar.PreviewDelegate
import com.github.rubensousa.previewseekbar.PreviewLoader
import com.github.rubensousa.previewseekbar.animator.PreviewAnimator
import kotlin.math.max

/**
 * A [DefaultTimeBar] that mimics the behavior of a [PreviewSeekBar].
 *
 *
 * When the user scrubs this TimeBar, a preview will appear above the scrubber.
 */
@OptIn(markerClass = [UnstableApi::class])
open class PreviewTimeBar(context: Context, attrs: AttributeSet?) : DefaultTimeBar(context, attrs),
    PreviewBar {
    private val delegate: PreviewDelegate
    private var scrubProgress = 0
    private var duration = 0
    private var scrubberColor: Int
    private val previewId: Int
    private var scrubberPadding = 0

    val Number.toPx get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, this.toFloat(), resources.displayMetrics
    ).toInt()

    init {
        var typedArray = context.getTheme().obtainStyledAttributes(
            attrs,
            androidx.media3.ui.R.styleable.DefaultTimeBar, 0, 0
        )
        scrubberColor = typedArray.getInt(
            androidx.media3.ui.R.styleable.DefaultTimeBar_scrubber_color,
            DEFAULT_SCRUBBER_COLOR
        )

        val scrubberDrawable = typedArray.getDrawable(
            androidx.media3.ui.R.styleable.DefaultTimeBar_scrubber_drawable
        )

        val scrubberEnabledSize = typedArray.getDimensionPixelSize(
            androidx.media3.ui.R.styleable.DefaultTimeBar_scrubber_enabled_size,
            DEFAULT_SCRUBBER_ENABLED_SIZE_DP.toPx
        )

        val scrubberDisabledSize = typedArray.getDimensionPixelSize(
            androidx.media3.ui.R.styleable.DefaultTimeBar_scrubber_disabled_size,
            DEFAULT_SCRUBBER_DISABLED_SIZE_DP.toPx
        )

        val scrubberDraggedSize = typedArray.getDimensionPixelSize(
            androidx.media3.ui.R.styleable.DefaultTimeBar_scrubber_dragged_size,
            DEFAULT_SCRUBBER_DRAGGED_SIZE_DP.toPx
        )

        // Calculate the scrubber padding based on the maximum size the scrubber can have
        scrubberPadding = if (scrubberDrawable != null) {
            (scrubberDrawable.minimumWidth + 1) / 2
        } else {
            (max(
                scrubberDisabledSize.toDouble(),
                max(scrubberEnabledSize.toDouble(), scrubberDraggedSize.toDouble())
            ).toInt() + 1) / 2
        }

        typedArray.recycle()

        typedArray = context.getTheme().obtainStyledAttributes(
            attrs, R.styleable.PreviewTimeBar, 0, 0
        )

        previewId = typedArray.getResourceId(
            R.styleable.PreviewTimeBar_previewFrameLayout, NO_ID
        )

        delegate = PreviewDelegate(this)
        delegate.setPreviewEnabled(isEnabled)
        delegate.setAnimationEnabled(
            typedArray.getBoolean(
                R.styleable.PreviewTimeBar_previewAnimationEnabled, true
            )
        )
        delegate.setPreviewEnabled(typedArray.getBoolean(
            R.styleable.PreviewTimeBar_previewEnabled, true
        ))
        delegate.setAutoHidePreview(
            typedArray.getBoolean(
                R.styleable.PreviewTimeBar_previewAutoHide, true
            )
        )

        typedArray.recycle()

        addListener(TimeBarDefaultOnScrubListener())
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (!delegate.isPreviewViewAttached() && !isInEditMode) {
            val previewView = PreviewDelegate.findPreviewView(
                (getParent() as ViewGroup?)!!, previewId
            )
            if (previewView != null) {
                delegate.attachPreviewView(previewView)
            }
        }
    }

    override fun setPreviewThumbTint(color: Int) {
        setScrubberColor(color)
        scrubberColor = color
    }

    override fun setPreviewThumbTintResource(colorResource: Int) {
        setPreviewThumbTint(ContextCompat.getColor(getContext(), colorResource))
    }

    override fun setPreviewLoader(previewLoader: PreviewLoader?) {
        delegate.setPreviewLoader(previewLoader)
    }

    override fun attachPreviewView(previewView: FrameLayout) {
        delegate.attachPreviewView(previewView)
    }

    override fun setDuration(duration: Long) {
        super.setDuration(duration)
        val newDuration = duration.toInt()
        if (newDuration != this.duration) {
            this.duration = newDuration
            delegate.updateProgress(getProgress(), newDuration)
        }
    }

    override fun setPosition(position: Long) {
        super.setPosition(position)
        val newPosition = position.toInt()
        if (newPosition != scrubProgress) {
            this.scrubProgress = newPosition
            delegate.updateProgress(newPosition, duration)
        }
    }

    override fun isShowingPreview(): Boolean {
        return delegate.isShowingPreview()
    }

    override fun isPreviewEnabled(): Boolean {
        return delegate.isPreviewEnabled()
    }

    override fun setPreviewEnabled(enabled: Boolean) {
        delegate.setPreviewEnabled(enabled)
    }

    override fun showPreview() {
        delegate.show()
    }

    override fun hidePreview() {
        delegate.hide()
    }

    override fun setAutoHidePreview(autoHide: Boolean) {
        delegate.setAutoHidePreview(autoHide)
    }

    override fun getProgress(): Int {
        return scrubProgress
    }

    override fun getMax(): Int {
        return duration
    }

    override fun getThumbOffset(): Int {
        return scrubberPadding
    }

    override fun getScrubberColor(): Int {
        return scrubberColor
    }

    override fun setScrubberColor(scrubberColor: Int) {
        super.setScrubberColor(scrubberColor)
        this.scrubberColor = scrubberColor
    }

    override fun addOnScrubListener(listener: PreviewBar.OnScrubListener?) {
        delegate.addOnScrubListener(listener)
    }

    override fun removeOnScrubListener(listener: PreviewBar.OnScrubListener?) {
        delegate.removeOnScrubListener(listener)
    }

    override fun addOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?) {
        delegate.addOnPreviewVisibilityListener(listener)
    }

    override fun removeOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?) {
        delegate.removeOnPreviewVisibilityListener(listener)
    }

    override fun setPreviewAnimator(animator: PreviewAnimator) {
        delegate.setAnimator(animator)
    }

    override fun setPreviewAnimationEnabled(enable: Boolean) {
        delegate.setAnimationEnabled(enable)
    }

    /**
     * Listens for scrub events to show, hide or move the preview frame
     */
    private inner class TimeBarDefaultOnScrubListener : TimeBar.OnScrubListener {
        override fun onScrubStart(timeBar: TimeBar, position: Long) {
            scrubProgress = position.toInt()
            delegate.onScrubStart()
        }

        override fun onScrubMove(timeBar: TimeBar, position: Long) {
            scrubProgress = position.toInt()
            delegate.onScrubMove(position.toInt(), true)
        }

        override fun onScrubStop(timeBar: TimeBar, position: Long, canceled: Boolean) {
            scrubProgress = position.toInt()
            delegate.onScrubStop()
        }
    }
}
