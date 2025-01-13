/*
 * Copyright 2018 Rúben Sousa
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

import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import android.widget.FrameLayout
import com.github.rubensousa.previewseekbar.PreviewBar.OnPreviewVisibilityListener
import com.github.rubensousa.previewseekbar.animator.PreviewAnimator
import com.github.rubensousa.previewseekbar.animator.PreviewMorphAnimator
import java.util.ArrayList

/**
 * Handles the logic to display and animate a preview view when a [PreviewBar] is scrubbed
 */
class PreviewDelegate(previewBar: PreviewBar) {
    private var previewView: FrameLayout? = null
    private var previewLoader: PreviewLoader? = null
    private var animator: PreviewAnimator
    private val previewBar: PreviewBar
    private val scrubListeners: MutableList<PreviewBar.OnScrubListener>
    private val visibilityListeners: MutableList<OnPreviewVisibilityListener>

    private var showingPreview = false
    private var previewViewAttached = false
    private var previewEnabled = false
    private var animationEnabled: Boolean
    private var previewAutoHide: Boolean

    /**
     * True if the user is currently scrubbing
     * Will only be true after a first pass
     * on [PreviewDelegate.onScrubMove]
     * to avoid detecting clicks as scrub movements
     */
    private var isUserScrubbing = false

    init {
        this.scrubListeners = ArrayList<PreviewBar.OnScrubListener>()
        this.visibilityListeners = ArrayList<OnPreviewVisibilityListener>()
        this.previewBar = previewBar
        this.animationEnabled = true
        this.previewAutoHide = true
        animator = PreviewMorphAnimator()
    }

    fun onScrubStart() {
        for (listener in scrubListeners) {
            listener.onScrubStart(previewBar)
        }
    }

    fun onScrubMove(progress: Int, fromUser: Boolean) {
        if (!previewViewAttached) {
            return
        }

        val targetX = updatePreviewX(progress, previewBar.getMax())
        previewView!!.setX(targetX.toFloat())

        if (animationEnabled) {
            animator.move(previewView, previewBar)
        }

        if (!isUserScrubbing && fromUser && previewEnabled) {
            isUserScrubbing = true
            show()
        }

        for (listener in scrubListeners) {
            listener.onScrubMove(previewBar, progress, fromUser)
        }

        if (previewLoader != null && showingPreview) {
            previewLoader!!.loadPreview(progress.toLong(), previewBar.getMax().toLong())
        }
    }

    fun show() {
        if (!showingPreview && previewViewAttached && previewEnabled) {
            if (animationEnabled) {
                animator.show(previewView, previewBar)
            } else {
                animator.cancel(previewView, previewBar)
                previewView!!.setVisibility(View.VISIBLE)
            }
            showingPreview = true
            for (listener in visibilityListeners) {
                listener.onVisibilityChanged(previewBar, true)
            }
        }
    }

    fun onScrubStop() {
        isUserScrubbing = false
        if (previewAutoHide) {
            hide()
        }
        for (listener in scrubListeners) {
            listener.onScrubStop(previewBar)
        }
    }

    fun setPreviewLoader(previewLoader: PreviewLoader?) {
        this.previewLoader = previewLoader
    }

    fun setAnimator(animator: PreviewAnimator) {
        this.animator = animator
    }

    fun isPreviewEnabled(): Boolean {
        return previewEnabled
    }

    fun isShowingPreview(): Boolean {
        return showingPreview
    }

    /**
     * Hides the preview view
     */
    fun hide() {
        if (showingPreview && previewViewAttached) {
            if (animationEnabled) {
                animator.hide(previewView, previewBar)
            } else {
                animator.cancel(previewView, previewBar)
                previewView!!.setVisibility(View.INVISIBLE)
            }
            showingPreview = false
            for (listener in visibilityListeners) {
                listener.onVisibilityChanged(previewBar, false)
            }
        }
    }

    fun setPreviewEnabled(previewEnabled: Boolean) {
        this.previewEnabled = previewEnabled
    }

    fun setAnimationEnabled(enabled: Boolean) {
        this.animationEnabled = enabled
    }

    fun setAutoHidePreview(autoHide: Boolean) {
        this.previewAutoHide = autoHide
    }

    fun attachPreviewView(previewView: FrameLayout) {
        this.previewView = previewView
        this.previewView!!.setVisibility(View.INVISIBLE)
        previewViewAttached = true
    }

    fun isPreviewViewAttached(): Boolean {
        return previewViewAttached
    }

    fun isUserScrubbing(): Boolean {
        return isUserScrubbing
    }

    fun updateProgress(progress: Int, max: Int) {
        // This is a manual update, so check if the user isn't currently scrubbing
        // to avoid inconsistencies between the current scrubbed position
        // and the real position of the preview
        if (isShowingPreview() && !isUserScrubbing()) {
            onScrubMove(progress, false)
        }
    }

    fun addOnScrubListener(listener: PreviewBar.OnScrubListener?) {
        if (!scrubListeners.contains(listener)) {
            scrubListeners.add(listener!!)
        }
    }

    fun removeOnScrubListener(listener: PreviewBar.OnScrubListener?) {
        scrubListeners.remove(listener)
    }

    fun addOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?) {
        if (!visibilityListeners.contains(listener)) {
            visibilityListeners.add(listener!!)
        }
    }

    /**
     * Get the x position for the preview view. This method takes into account padding
     * that'll make the frame not move until the scrub position exceeds
     * at least half of the frame's width.
     */
    private fun updatePreviewX(progress: Int, max: Int): Int {
        if (max == 0) {
            return 0
        }

        val parent = previewView!!.getParent() as ViewGroup
        val layoutParams = previewView!!.getLayoutParams() as MarginLayoutParams

        val offset = progress.toFloat() / max

        val minimumX = previewView!!.getLeft()
        val maximumX = (parent.getWidth()
                - parent.getPaddingRight()
                - layoutParams.rightMargin)

        val previewPadding = previewBar.getThumbOffset().toFloat()
        val previewLeftX = (previewBar as View).getLeft().toFloat()
        val previewRightX = (previewBar as View).getRight().toFloat()
        val previewSeekBarStartX = previewLeftX + previewPadding
        val previewSeekBarEndX = previewRightX - previewPadding

        val currentX = (previewSeekBarStartX
                + (previewSeekBarEndX - previewSeekBarStartX) * offset)

        val startX = currentX - previewView!!.getWidth() / 2f
        val endX = startX + previewView!!.getWidth()

        // Clamp the moves
        if (startX >= minimumX && endX <= maximumX) {
            return startX.toInt()
        } else if (startX < minimumX) {
            return minimumX
        } else {
            return maximumX - previewView!!.getWidth()
        }
    }

    fun removeOnPreviewVisibilityListener(listener: OnPreviewVisibilityListener?) {
        visibilityListeners.remove(listener)
    }

    companion object {
        fun findPreviewView(parent: ViewGroup, previewViewId: Int): FrameLayout? {
            if (previewViewId == View.NO_ID) {
                return null
            }
            for (i in 0 until parent.getChildCount()) {
                val child = parent.getChildAt(i)
                if (child.getId() == previewViewId && child is FrameLayout) {
                    return child
                }
            }
            return null
        }
    }
}
