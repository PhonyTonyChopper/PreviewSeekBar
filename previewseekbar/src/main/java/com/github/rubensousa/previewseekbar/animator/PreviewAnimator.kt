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

import android.widget.FrameLayout
import com.github.rubensousa.previewseekbar.PreviewBar

/**
 * Animates the FrameLayout container that has the View responsible for showing a preview.
 *
 *
 * Default implementations: [PreviewFadeAnimator] and [PreviewMorphAnimator]
 */
interface PreviewAnimator {
    /**
     * Use [PreviewBar.getProgress] and [PreviewBar.getMax]
     * to determine how much the preview should move
     *
     * @param previewView The view that displays the preview
     * @param previewBar  The PreviewBar that's responsible for this preview
     */
    fun move(previewView: FrameLayout?, previewBar: PreviewBar?)

    /**
     * Animates the preview appearance.
     *
     *
     * Please note that any animations started by
     * [PreviewAnimator.move]
     * or [PreviewAnimator.hide] might still be running
     *
     *
     *
     * @param previewView The view that displays the preview
     * @param previewBar  The PreviewBar that's responsible for this preview
     */
    fun show(previewView: FrameLayout?, previewBar: PreviewBar?)

    /**
     * Animates the preview disappearance.
     *
     *
     * Please note that any animations started by
     * [PreviewAnimator.move]
     * or [PreviewAnimator.show] might still be running
     *
     *
     *
     * @param previewView The view that displays the preview
     * @param previewBar  The PreviewBar that's responsible for this preview
     */
    fun hide(previewView: FrameLayout?, previewBar: PreviewBar?)

    /**
     * Cancels any animation started by [PreviewAnimator.move],
     * [PreviewAnimator.show]
     * or [PreviewAnimator.hide]
     *
     * @param previewView The view that displays the preview
     * @param previewBar  The PreviewBar that's responsible for this preview
     */
    fun cancel(previewView: FrameLayout?, previewBar: PreviewBar?)
}
