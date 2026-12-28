
package com.spoilershield.app.detection

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class TextRecognitionManager {

    private val recognizer = TextRecognition.getClient(
        TextRecognizerOptions.DEFAULT_OPTIONS
    )

    fun recognizeText(
        bitmap: Bitmap,
        onSuccess: (List<String>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->

                val detectedBlocks = visionText.textBlocks.map { block ->
                    block.text
                }

                onSuccess(detectedBlocks)
            }
            .addOnFailureListener { exception ->
                onError(exception)
            }
    }

    fun close() {
        recognizer.close()
    }
}
