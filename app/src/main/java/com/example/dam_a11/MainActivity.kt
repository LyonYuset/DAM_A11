package com.example.dam_a11

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.textfield.TextInputEditText
import java.util.Locale

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Referencias de los componentes
        val mainView = findViewById<android.view.View>(R.id.main)
        val etTotalCompra = findViewById<TextInputEditText>(R.id.etTotalCompra)
        val actvColor = findViewById<AutoCompleteTextView>(R.id.actvColor)
        val btnCalcular = findViewById<Button>(R.id.btnCalcular)
        val tvDescuentoLabel = findViewById<TextView>(R.id.tvDescuentoLabel)
        val tvColorLabel = findViewById<TextView>(R.id.tvColorLabel)
        val tvTotalPagarLabel = findViewById<TextView>(R.id.tvTotalPagarLabel)

        // Guardamos el padding original definido en el XML para no perderlo
        val paddingLeft = mainView.paddingLeft
        val paddingTop = mainView.paddingTop
        val paddingRight = mainView.paddingRight
        val paddingBottom = mainView.paddingBottom

        // Ajuste de insets respetando el padding del diseño
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                paddingLeft + systemBars.left,
                paddingTop + systemBars.top,
                paddingRight + systemBars.right,
                paddingBottom + systemBars.bottom
            )
            insets
        }

        // Configuración del menú desplegable
        val opcionesColor = arrayOf("Blanco", "Verde", "Amarillo", "Azul", "Rojo")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, opcionesColor)
        actvColor.setAdapter(adapter)

        btnCalcular.setOnClickListener {
            val totalCompraStr = etTotalCompra.text.toString()
            val colorSeleccionado = actvColor.text.toString().trim()

            if (totalCompraStr.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_monto), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (colorSeleccionado.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_color), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val monto = totalCompraStr.toDoubleOrNull() ?: 0.0
            var porcentajeDescuento = 0.0
            var colorPalabra = ""
            var colorValido = true

            val c = if (colorSeleccionado.isNotEmpty()) colorSeleccionado[0] else ' '

            when {
                colorSeleccionado.equals("Blanco", true) || c == 'B' || c == 'b' -> {
                    porcentajeDescuento = 0.0
                    colorPalabra = "Blanco"
                }
                colorSeleccionado.equals("Verde", true) || c == 'V' || c == 'v' -> {
                    porcentajeDescuento = 0.10
                    colorPalabra = "Verde"
                }
                colorSeleccionado.equals("Azul", true) || c == 'Z' || c == 'z' -> {
                    porcentajeDescuento = 0.50
                    colorPalabra = "Azul"
                }
                colorSeleccionado.equals("Amarillo", true) || c == 'A' || c == 'a' -> {
                    porcentajeDescuento = 0.25
                    colorPalabra = "Amarillo"
                }
                colorSeleccionado.equals("Rojo", true) || c == 'R' || c == 'r' -> {
                    porcentajeDescuento = 1.00
                    colorPalabra = "Rojo"
                }
                else -> {
                    colorValido = false
                }
            }

            if (!colorValido) {
                tvColorLabel.text = getString(R.string.label_color, "No reconocido")
                tvDescuentoLabel.text = getString(R.string.label_descuento, "0.00")
                tvTotalPagarLabel.text = getString(R.string.label_total_pagar, String.format(Locale.getDefault(), "%.2f", monto))
                Toast.makeText(this, getString(R.string.msg_color_no_reconocido), Toast.LENGTH_LONG).show()
            } else {
                val descuentoPesos = monto * porcentajeDescuento
                val totalPagar = monto - descuentoPesos

                tvDescuentoLabel.text = getString(R.string.label_descuento, String.format(Locale.getDefault(), "%.2f", descuentoPesos))
                tvColorLabel.text = getString(R.string.label_color, colorPalabra)
                tvTotalPagarLabel.text = getString(R.string.label_total_pagar, String.format(Locale.getDefault(), "%.2f", totalPagar))
            }
        }
    }
}
