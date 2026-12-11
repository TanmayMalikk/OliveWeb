// Copyright (c) 2026 PaddlePaddle Authors. All Rights Reserved.
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.paddle.ocr

import android.content.Context
import android.graphics.Bitmap
import com.paddle.ocr.engine.OCREngine
import com.paddle.ocr.engine.OCREngineResult
import com.paddle.ocr.model.OCRError
import com.paddle.ocr.model.OCRRunResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Groups the data and actions for paddle ocr.
class PaddleOCR private constructor(
    private val engine: OCREngine,
) {
    /** Time spent loading ONNX models (milliseconds). */
    val coldLoadTimeMs: Long get() = engine.coldLoadTimeMs

    companion object {

        /**
         * Creates an OCR instance with the default models and settings.
         *
         * @param context Context whose application instance supplies the model assets.
         * @return OCR instance backed by a new engine.
         */
        suspend fun create(context: Context): PaddleOCR {
            val appContext = context.applicationContext
            return withContext(Dispatchers.IO) {
                val engine = OCREngine(appContext, PaddleOCRConfig(), EngineConfig())
                PaddleOCR(engine)
            }
        }

        /**
         * Creates an OCR instance with the given configuration.
         *
         * @param context Context whose application instance supplies the model assets.
         * @param config Configuration options governing behavior and thresholds.
         * @param engineConfig ONNX Runtime execution configuration options.
         * @return OCR instance built from the given configuration.
         */
        suspend fun create(
            context: Context,
            config: PaddleOCRConfig,
            engineConfig: EngineConfig = EngineConfig(),
        ): PaddleOCR {
            val appContext = context.applicationContext
            return withContext(Dispatchers.IO) {
                val engine = OCREngine(appContext, config, engineConfig)
                PaddleOCR(engine)
            }
        }

        /**
         * Creates an OCR instance from explicit model asset paths.
         *
         * @param context Context whose application instance supplies the model assets.
         * @param config Configuration options governing behavior and thresholds.
         * @param engineConfig ONNX Runtime execution configuration options.
         * @param detModelAssetPath Text detection model asset path supplied to [create].
         * @param recModelAssetPath Text recognition model asset path supplied to [create].
         * @param recConfigAssetPath Text recognition config asset path supplied to [create].
         * @return OCR instance that uses the supplied model paths.
         */
        suspend fun create(
            context: Context,
            config: PaddleOCRConfig,
            engineConfig: EngineConfig,
            detModelAssetPath: String,
            recModelAssetPath: String,
            recConfigAssetPath: String,
        ): PaddleOCR {
            val appContext = context.applicationContext
            return withContext(Dispatchers.IO) {
                val engine = OCREngine(
                    appContext, config, engineConfig,
                    detModelAsset = detModelAssetPath,
                    recModelAsset = recModelAssetPath,
                    recConfigAsset = recConfigAssetPath,
                )
                PaddleOCR(engine)
            }
        }
    }

    /**
     * Finds and reads the text in a bitmap.
     *
     * Example:
     * ```kotlin
     * val ocr = PaddleOCR.create(context)
     * val run = ocr.recognize(bitmap)
     * if (run.results.isEmpty()) {
     *     // No text was detected, so ask the user to retake the photo.
     * } else {
     *     val text = run.results.joinToString("\n") { it.text }
     * }
     * ```
     *
     * @param bitmap Bitmap to recognize; it must have non-zero size.
     * @return The detected lines in [OCRRunResult.results], each with its text, confidence and box, plus stage timings. The list is empty when no text is found.
     * @throws OCRError.InvalidImage if the bitmap has no pixels.
     */
    suspend fun recognize(bitmap: Bitmap): OCRRunResult {
        if (bitmap.width == 0 || bitmap.height == 0) {
            throw OCRError.InvalidImage()
        }
        return recognizeResult { engine.run(bitmap) }
    }

    /**
     * Decodes an encoded image file and reads the text in it. See the bitmap overload for an example.
     *
     * @param imageBytes Encoded image file bytes to decode and recognize.
     * @return The detected lines in [OCRRunResult.results], each with its text, confidence and box, plus stage timings. The list is empty when no text is found.
     * @throws OCRError.InvalidImage if the byte array is empty.
     */
    suspend fun recognize(imageBytes: ByteArray): OCRRunResult {
        if (imageBytes.isEmpty()) {
            throw OCRError.InvalidImage()
        }
        return recognizeResult { engine.run(imageBytes) }
    }

    /**
     * Runs OCR text recognition on result.
     *
     * @param runEngine Function used to transform or provide run engine.
     * @return The resulting [OCRRunResult] for recognize result.
     */
    private suspend fun recognizeResult(runEngine: () -> OCREngineResult): OCRRunResult {
        return withContext(Dispatchers.IO) {
            val result = runEngine()
            OCRRunResult(
                results = result.results,
                detectionTimeMs = result.detectionTimeMs,
                recognitionTimeMs = result.recognitionTimeMs,
                totalTimeMs = result.totalTimeMs,
                lineCount = result.lineCount,
                detPreprocessMs = result.detPreprocessMs,
                detInferenceMs = result.detInferenceMs,
                detPostprocessMs = result.detPostprocessMs,
                recPreprocessMs = result.recPreprocessMs,
                recInferenceMs = result.recInferenceMs,
                recPostprocessMs = result.recPostprocessMs,
                pipelineOverheadMs = result.pipelineOverheadMs,
                coldLoadTimeMs = result.coldLoadTimeMs,
                detInputShape = result.detInputShape,
                recInputShapes = result.recInputShapes,
                perLineRecMs = result.perLineRecMs,
            )
        }
    }

    /**
     * Releases the native OCR engine resources on the IO dispatcher.
     */
    suspend fun release() {
        withContext(Dispatchers.IO) {
            engine.release()
        }
    }
}
