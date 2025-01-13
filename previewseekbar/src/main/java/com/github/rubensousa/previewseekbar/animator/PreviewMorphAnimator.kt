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
package com.github.rubensousa.previewseekbar.animator

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.animation.ValueAnimator.AnimatorUpdateListener
import android.view.View
import android.view.ViewAnimationUtils
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.widget.FrameLayout
import androidx.core.graphics.drawable.DrawableCompat
import com.github.rubensousa.previewseekbar.PreviewBar
import com.github.rubensousa.previewseekbar.R
import kotlin.math.hypot


/**
 * A [PreviewAnimator] that morphs the [PreviewBar] thumb
 * into the preview view.
 */
class PreviewMorphAnimator @JvmOverloads constructor(
    showTranslationDuration: Long = TRANSLATION_SHOW_DURATION.toLong(),
    morphShowDuration: Long = MORPH_SHOW_DURATION.toLong(),
    morphHideDuration: Long = MORPH_HIDE_DURATION.toLong(),
    hideTranslationDuration: Long = TRANSLATION_HIDE_DURATION.toLong()
) : PreviewAnimator {
    private val showTranslationDuration: Long
    private val morphShowDuration: Long
    private val hideTranslationDuration: Long
    private val morphHideDuration: Long
    private var isShowing = false
    private var isHiding = false
    private var isMovingToShow = false
    private var isMovingToHide = false
    private var isMorphingToShow = false
    private var isMorphingToHide = false
    private var morphAnimator: Animator? = null
    private var translationAnimator: ValueAnimator? = null

    init {
        this.showTranslationDuration = showTranslationDuration
        this.morphShowDuration = morphShowDuration
        this.morphHideDuration = morphHideDuration
        this.hideTranslationDuration = hideTranslationDuration
    }

    override fun cancel(
        previewView: FrameLayout?,
        previewBar: PreviewBar?
    ) {
        if (previewView == null || previewBar == null) return
        val overlayView = getOrCreateOverlayView(previewView)
        val morphView = getOrCreateMorphView(previewView, previewBar)
        overlayView.visibility = View.INVISIBLE
        morphView.visibility = View.INVISIBLE
        cancelPendingAnimations(previewView, overlayView, morphView)
    }

    override fun move(
        previewView: FrameLayout?,
        previewBar: PreviewBar?
    ) {
        if (previewView == null || previewBar == null) return
        // We only need to handle moves when we're animating the appearance/disappearance
        if (!isMovingToHide && !isMovingToShow) {
            return
        }
        val morphView = getOrCreateMorphView(previewView, previewBar)
        var nextX: Float
        nextX = if (isMovingToShow) {
            getMorphEndX(previewView, previewBar)
        } else {
            getMorphStartX(previewBar, getOffset(previewBar))
        }

        // Cancel the current animator since we're going to update manually
        if (translationAnimator != null) {
            translationAnimator!!.removeAllUpdateListeners()
            translationAnimator!!.cancel()
        }
        morphView.x = nextX
    }

    override fun show(
        previewView: FrameLayout?,
        previewBar: PreviewBar?
    ) {
        if (previewView == null || previewBar == null) return
        if (previewBar.getMax() == 0 || isShowing) {
            return
        }

        isHiding = false
        isShowing = true

        val overlayView = getOrCreateOverlayView(previewView)
        val morphView = getOrCreateMorphView(previewView, previewBar)
        cancelPendingAnimations(previewView, overlayView, morphView)

        // If we were still moving to hide the preview,
        // we can resume from there instead
        if (isMovingToHide || isMorphingToHide) {
            isMovingToHide = false
            isMorphingToHide = false
            startCircularReveal(previewView, overlayView, morphView)
            return
        }

        tintViews(previewBar, morphView, overlayView)

        morphView.y = getMorphStartY(previewBar)
        morphView.x = getMorphStartX(previewBar, getOffset(previewBar))
        morphView.scaleX = 0f
        morphView.scaleY = 0f
        morphView.alpha = 1.0f
        startShowTranslation(previewView, previewBar, overlayView, morphView)
    }

    override fun hide(
        previewView: FrameLayout?,
        previewBar: PreviewBar?
    ) {
        if (previewView == null || previewBar == null) return
        if (isHiding) {
            return
        }
        isShowing = false
        isHiding = true

        val morphView = getOrCreateMorphView(previewView, previewBar)
        val overlayView = getOrCreateOverlayView(previewView)

        cancelPendingAnimations(previewView, overlayView, morphView)

        // If we were still moving to show the preview,
        // we can resume from there instead
        if (isMovingToShow) {
            isMovingToShow = false
            startHideTranslation(previewView, previewBar, overlayView, morphView)
            return
        }

        // If we're still morphing to show, just start the translation process
        if (isMorphingToShow) {
            isMorphingToShow = false
            startHideTranslation(previewView, previewBar, overlayView, morphView)
            return
        }

        tintViews(previewBar, morphView, overlayView)

        overlayView.visibility = View.VISIBLE
        previewView.visibility = View.VISIBLE

        val targetScale = getMorphScale(previewView, morphView)
        morphView.x = getMorphEndX(previewView, previewBar)
        morphView.y = getMorphEndY(previewView, morphView)
        morphView.scaleX = targetScale
        morphView.scaleY = targetScale
        morphView.visibility = View.INVISIBLE
        if (previewView.isAttachedToWindow) {
            startReverseCircularReveal(previewView, previewBar, overlayView, morphView)
        }
    }

    /**
     * Starts the translation to the center of the preview frame
     */
    private fun startShowTranslation(
        previewView: FrameLayout,
        previewBar: PreviewBar,
        overlayView: View,
        morphView: View
    ) {
        isMovingToShow = true
        val targetScale = getMorphScale(previewView, morphView)
        overlayView.visibility = View.INVISIBLE
        previewView.visibility = View.INVISIBLE
        morphView.visibility = View.VISIBLE

        animateMorphViewX(
            morphView, getMorphEndX(previewView, previewBar),
            showTranslationDuration
        )

        morphView.animate()
            .y(getMorphEndY(previewView, morphView))
            .scaleY(targetScale)
            .scaleX(targetScale)
            .setDuration(showTranslationDuration)
            .setInterpolator(AccelerateInterpolator())
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    isMovingToShow = false
                    overlayView.alpha = 1.0f
                    if (previewView.isAttachedToWindow) {
                        startCircularReveal(previewView, overlayView, morphView)
                    }
                }
            }).start()
    }

    /**
     * Starts the circular reveal of the preview with an overlay above that fades out
     */
    private fun startCircularReveal(
        previewView: FrameLayout,
        overlayView: View,
        morphView: View
    ) {
        isMorphingToShow = true

        val startRadius = previewView.height / 2f
        val endRadius = getRadius(previewView)
        val duration = morphShowDuration

        morphAnimator = ViewAnimationUtils.createCircularReveal(
            previewView,
            getCenterX(previewView),
            getCenterY(previewView),
            startRadius,
            endRadius
        )
        morphAnimator!!.setTarget(previewView)
        morphAnimator!!.interpolator = AccelerateInterpolator()
        morphAnimator!!.duration = duration
        morphAnimator!!.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                isMorphingToShow = false
                isShowing = false
                overlayView.alpha = 0.0f
                overlayView.visibility = View.INVISIBLE
            }
        })
        morphAnimator!!.start()
        previewView.visibility = View.VISIBLE
        overlayView.visibility = View.VISIBLE
        morphView.visibility = View.INVISIBLE
        overlayView.animate()
            .alpha(0f).duration = morphShowDuration / 2
    }

    private fun startReverseCircularReveal(
        previewView: FrameLayout,
        previewBar: PreviewBar,
        overlayView: View,
        morphView: View
    ) {
        isMorphingToHide = true

        val startRadius = getRadius(previewView)
        val endRadius = previewView.height / 2f
        val duration = morphHideDuration

        morphAnimator = ViewAnimationUtils.createCircularReveal(
            previewView,
            getCenterX(previewView),
            getCenterY(previewView),
            startRadius,
            endRadius
        )
        morphAnimator!!.duration = duration
        morphAnimator!!.interpolator = AccelerateInterpolator()
        morphAnimator!!.setTarget(previewView)
        morphAnimator!!.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                isMorphingToHide = false
                startHideTranslation(previewView, previewBar, overlayView, morphView)
            }
        })
        overlayView.visibility = View.VISIBLE
        overlayView.animate().alpha(1f).setDuration(morphHideDuration / 2)
            .setInterpolator(AccelerateInterpolator()).start()
        morphAnimator!!.start()
    }

    /**
     * Starts the translation to the center of the scrubber
     */
    private fun startHideTranslation(
        previewView: FrameLayout,
        previewBar: PreviewBar,
        overlayView: View,
        morphView: View
    ) {
        isMovingToHide = true
        overlayView.visibility = View.INVISIBLE
        previewView.visibility = View.INVISIBLE
        morphView.visibility = View.VISIBLE

        animateMorphViewX(
            morphView, getMorphStartX(previewBar, getOffset(previewBar)),
            hideTranslationDuration
        )

        morphView.animate()
            .y(getMorphStartY(previewBar))
            .scaleY(0f)
            .scaleX(0f)
            .setDuration(hideTranslationDuration)
            .setInterpolator(AccelerateInterpolator())
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    isMovingToHide = false
                    isHiding = false
                    morphView.visibility = View.INVISIBLE
                }
            }).start()
    }

    /**
     * Animate the morph view X position using a different animator
     * since we can't cancel an animation running on a single property
     * without canceling all current animations.
     */
    private fun animateMorphViewX(morphView: View, toX: Float, duration: Long) {
        if (translationAnimator != null) {
            translationAnimator!!.removeAllUpdateListeners()
            translationAnimator!!.cancel()
        }
        translationAnimator = ValueAnimator.ofFloat(morphView.x, toX)
        translationAnimator!!.addUpdateListener(object : AnimatorUpdateListener {
            override fun onAnimationUpdate(animation: ValueAnimator) {
                morphView.x = animation.animatedValue as Float
            }
        })
        translationAnimator!!.duration = duration
        translationAnimator!!.interpolator = AccelerateInterpolator()
        translationAnimator!!.start()
    }

    private fun cancelPendingAnimations(
        previewView: FrameLayout,
        overlayView: View,
        morphView: View
    ) {
        if (morphAnimator != null) {
            morphAnimator!!.removeAllListeners()
            morphAnimator!!.cancel()
            morphAnimator = null
        }
        if (translationAnimator != null) {
            translationAnimator!!.removeAllUpdateListeners()
            translationAnimator!!.cancel()
            translationAnimator = null
        }
        previewView.animate().setListener(null)
        previewView.animate().cancel()
        overlayView.animate().setListener(null)
        overlayView.animate().cancel()
        morphView.animate().setListener(null)
        morphView.animate().cancel()
    }

    /**
     * Creates the overlay view that displays above the preview view.
     *
     *
     * This overlay is used for the circular reveal
     */
    private fun getOrCreateOverlayView(previewView: FrameLayout): View {
        var overlay = previewView.findViewById<View?>(R.id.previewSeekBarOverlayViewId)

        if (overlay != null) {
            return overlay
        }

        // Create frame view for the circular reveal
        overlay = View(previewView.context)
        overlay.visibility = View.INVISIBLE
        overlay.id = R.id.previewSeekBarOverlayViewId

        // The overlay needs to cover the whole frame
        val layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        previewView.addView(overlay, layoutParams)
        return overlay
    }

    /**
     * Creates the morph view that'll move from the thumb of the PreviewBar
     * to the center of the preview view
     */
    private fun getOrCreateMorphView(
        previewView: FrameLayout,
        previewBar: PreviewBar
    ): View {
        val parent = previewView.getParent() as ViewGroup
        var morphView = parent.findViewById<View?>(R.id.previewSeekBarMorphViewId)

        if (morphView != null) {
            return morphView
        }

        // Create morph view
        morphView = View(previewView.context)
        morphView.visibility = View.INVISIBLE
        morphView.setBackgroundResource(R.drawable.previewseekbar_morph)
        morphView.id = R.id.previewSeekBarMorphViewId

        // Setup morph view
        val layoutParams = ViewGroup.LayoutParams(
            previewBar.getThumbOffset(), previewBar.getThumbOffset()
        )

        // Add the morph view to the parent so we can move it from the SeekBar
        // to the preview frame without worrying about the view bounds
        parent.addView(morphView, layoutParams)
        return morphView
    }

    private fun tintViews(
        previewBar: PreviewBar,
        morphView: View,
        frameView: View
    ) {
        val color = previewBar.getScrubberColor()
        if (morphView.backgroundTintList == null
            || morphView.backgroundTintList!!.defaultColor != color
        ) {
            val drawable = DrawableCompat.wrap(morphView.background)
            DrawableCompat.setTint(drawable, color)
            morphView.background = drawable
            frameView.setBackgroundColor(color)
        }
    }

    private fun getOffset(previewBar: PreviewBar): Float {
        if (previewBar.getMax() == 0) {
            return 0.0f
        }
        return previewBar.getProgress().toFloat() / previewBar.getMax()
    }

    private fun getMorphScale(previewView: FrameLayout, morphView: View): Float {
        return (previewView.height / morphView.layoutParams.height).toFloat()
    }

    private fun getRadius(view: View): Float {
        return hypot((view.width / 2f).toDouble(), (view.height / 2f).toDouble()).toFloat()
    }

    private fun getCenterX(view: View): Int {
        return view.width / 2
    }

    private fun getCenterY(view: View): Int {
        return view.height / 2
    }

    /**
     * The starting X position of the view that'll morph into the preview.
     */
    private fun getMorphStartX(previewBar: PreviewBar, offset: Float): Float {
        val previewPadding = previewBar.getThumbOffset().toFloat()
        val previewLeftX = (previewBar as View).left.toFloat()
        val previewRightX = (previewBar as View).right.toFloat()
        val previewSeekBarStartX = previewLeftX + previewPadding
        val previewSeekBarEndX = previewRightX - previewPadding
        val currentX = (previewSeekBarStartX
                + (previewSeekBarEndX - previewSeekBarStartX) * offset)
        return currentX - previewPadding / 2f
    }

    /**
     * The starting Y position of the view that'll morph into the preview
     */
    private fun getMorphStartY(previewBar: PreviewBar): Float {
        return (previewBar as View).y + previewBar.getThumbOffset()
    }

    /**
     * The destination X of the view that'll morph into the preview
     */
    private fun getMorphEndX(
        previewView: FrameLayout,
        previewBar: PreviewBar
    ): Float {
        return (previewView.x
                + (previewView.width / 2f)
                - previewBar.getThumbOffset() / 2f)
    }

    /**
     * The destination Y of the view that'll morph into the preview
     */
    private fun getMorphEndY(previewView: FrameLayout, morphView: View): Float {
        return (previewView.y
                + previewView.height / 2f).toInt() - morphView.height / 2f
    }

    companion object {
        private const val MORPH_SHOW_DURATION = 125
        private const val MORPH_HIDE_DURATION = 125
        private const val TRANSLATION_SHOW_DURATION = 100
        private const val TRANSLATION_HIDE_DURATION = 100
    }
}
