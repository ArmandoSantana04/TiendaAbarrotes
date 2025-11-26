package mx.tecnm.cdhidalgo.tiendaabarrotes

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.journeyapps.barcodescanner.BarcodeEncoder
import mx.tecnm.cdhidalgo.tiendaabarrotes.databinding.ActivityPurchaseConfirmationBinding

class PurchaseConfirmationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPurchaseConfirmationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPurchaseConfirmationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val purchaseId = intent.getStringExtra("PURCHASE_ID")

        if (purchaseId != null) {
            generateQrCode(purchaseId)
        }
    }

    private fun generateQrCode(text: String) {
        try {
            val barcodeEncoder = BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(text, com.google.zxing.BarcodeFormat.QR_CODE, 400, 400)
            binding.qrCodeImageView.setImageBitmap(bitmap)
        } catch (e: Exception) {
            Log.e("PurchaseConfirmation", "Error al generar el código QR. Mostrando ID como respaldo.", e)
            // Si la generación del QR falla, muestra el ID como texto.
            binding.qrCodeImageView.visibility = View.GONE
            binding.purchaseIdText.visibility = View.VISIBLE
            binding.purchaseIdText.text = "ID de Compra:\n$text"
        }
    }
}
