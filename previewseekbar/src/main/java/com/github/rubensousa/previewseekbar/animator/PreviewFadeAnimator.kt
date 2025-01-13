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
package com.github.rubensousa.previewseekbar.animator

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.view.View
import android.widget.FrameLayout
import com.github.rubensousa.previewseekbar.PreviewBar


/**
 * A [PreviewAnimator] that just fades the preview frame
 */
class PreviewFadeAnimator @JvmOverloads constructor(
    showDuration: Long = FADE_DURATION.toLong(),
    hideDuration: Long = FADE_DURATION.toLong()
) : PreviewAnimator {
    private val showDuration: Long
    private val hideDuration: Long

    init {
        this.showDuration = showDuration
        this.hideDuration = hideDuration
    }

    override fun move(previewView: FrameLayout?, previewBar: PreviewBar?) {}

    override fun show(previewView: FrameLayout?, previewBar: PreviewBar?) {
        if (previewView == null) return
        previewView.animate().setListener(null)
        previewView.animate().cancel()
        previewView.alpha = 0f
        previewView.visibility = View.VISIBLE
        previewView.animate()
            .setDuration(showDuration)
            .alpha(1f)
    }

    override fun hide(previewView: FrameLayout?, previewBar: PreviewBar?) {
        if (previewView == null) return
        previewView.animate().setListener(null)
        previewView.animate().cancel()
        previewView.visibility = View.VISIBLE
        previewView.alpha = 1f
        previewView.animate()
            .setDuration(hideDuration)
            .alpha(0f)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    previewView.alpha = 1.0f
                    previewView.visibility = View.INVISIBLE
                }

                override fun onAnimationCancel(animation: Animator) {
                    super.onAnimationCancel(animation)
                    previewView.alpha = 1.0f
                    previewView.visibility = View.INVISIBLE
                }
            })
    }

    override fun cancel(previewView: FrameLayout?, previewBar: PreviewBar?) {
        if (previewView == null) return
        previewView.animate().setListener(null)
        previewView.animate().cancel()
    }

    companion object {
        private const val FADE_DURATION = 350
    }
}
