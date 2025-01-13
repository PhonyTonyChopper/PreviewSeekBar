/*
 * Copyright 2017 Rúben Sousa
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
package com.github.rubensousa.previewseekbar

import android.widget.FrameLayout
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import com.github.rubensousa.previewseekbar.PreviewBar.OnPreviewVisibilityListener
import com.github.rubensousa.previewseekbar.animator.PreviewAnimator


/**
 * A progress bar that displays a preview when it's scrubbed.
 *
 *
 * Default implementation: [PreviewSeekBar]
 */
interface PreviewBar {
    /**
     * @return the current progress
     */
    fun getProgress(): Int

    /**
     * @return the maximum value that the progress can have
     */
    fun getMax(): Int

    /**
     * @return the radius of the draggable thumb of this Bar
     */
    fun getThumbOffset(): Int

    /**
     * @return the color of the scrubber
     */
    fun getScrubberColor(): Int

    /**
     * @return true if the preview is currently shown, false otherwise
     */
    fun isShowingPreview(): Boolean

    /**
     * @return true if the preview mode is enabled, false otherwise
     */
    fun isPreviewEnabled(): Boolean

    /**
     * @param enabled true if the preview view should be shown when this PreviewBar is scrubbed
     */
    fun setPreviewEnabled(enabled: Boolean)

    /**
     * Starts displaying the preview above this bar
     */
    fun showPreview()

    /**
     * Hides the preview displaying above this bar
     */
    fun hidePreview()

    /**
     * @param autoHide true if the preview should be hidden when the user stops touching this bar
     */
    fun setAutoHidePreview(autoHide: Boolean)

    /**
     * @param animator a custom animator that'll animate the preview layout above this bar
     */
    fun setPreviewAnimator(animator: PreviewAnimator)

    /**
     * @param enabled true if the preview view should be animated
     */
    fun setPreviewAnimationEnabled(enabled: Boolean)

    /**
     * Sets a [PreviewLoader] that'll display preview during calls to
     * [OnScrubListener.onScrubMove]}
     *
     * @param previewLoader a PreviewLoader that'll display previews
     * or null to clear the current one
     */
    fun setPreviewLoader(previewLoader: PreviewLoader?)

    /**
     * @param color the color for the thumb that displays the current progress
     */
    fun setPreviewThumbTint(@ColorInt color: Int)

    /**
     * @param colorResource the color resource to apply to the thumb that displays
     * the current progress
     */
    fun setPreviewThumbTintResource(@ColorRes colorResource: Int)

    /**
     * The view passed here must share the same parent as the PreviewBar
     *
     * @param previewView the preview that's displayed when this PreviewBar is scrubbed.
     */
    fun attachPreviewView(previewView: FrameLayout)

    fun addOnScrubListener(listener: OnScrubListener?)

    fun removeOnScrubListener(listener: OnScrubListener?)

    fun addOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?)

    fun removeOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?)

    /**
     * Listener for Preview scrub events
     */
    interface OnScrubListener {
        /**
         * Is called when the user started scrubbing this PreviewBar
         *
         * @param previewBar the PreviewBar that started being scrubbed
         */
        fun onScrubStart(previewBar: PreviewBar?)

        /**
         * Is called when this PreviewBar is being scrubbed by the user or manually.
         *
         * @param previewBar the PreviewBar that was scrubbed
         * @param progress   the current progress
         * @param fromUser   true if this event was triggered by the user or false otherwise
         */
        fun onScrubMove(previewBar: PreviewBar?, progress: Int, fromUser: Boolean)

        /**
         * Is called when the user stopped scrubbing this PreviewBar
         *
         * @param previewBar the PreviewBar that was scrubbed
         */
        fun onScrubStop(previewBar: PreviewBar?)
    }

    /**
     * Listener for visibility change events
     */
    interface OnPreviewVisibilityListener {
        /**
         * @param previewBar       the PreviewBar that contains the preview
         * @param isPreviewShowing true if the preview is now showing, false otherwise
         */
        fun onVisibilityChanged(previewBar: PreviewBar?, isPreviewShowing: Boolean)
    }
}
