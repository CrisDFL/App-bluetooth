package com.example.app_bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    lateinit var btnImagen: Button //Declaracion del boton
    lateinit var btnBlue: Button //Declaracion del boton
    lateinit var ivImage: ImageView //Declaracion de la imagen
    var imageUri: Uri? = null //Declaracion de la uri
    private val REQUEST_ENABLE_BT = 1001 // Constante para habilitar Bluetooth
    private val REQUEST_BLUETOOTH_PERMISSION = 2001 // Constante para pedir permiso Bluetooth


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        btnImagen = findViewById(R.id.btnImagen) //Inicializacion del boton
        ivImage = findViewById(R.id.ivImage) //Inicializacion de la imagen
        btnBlue = findViewById(R.id.btnBlue)


        btnImagen.setOnClickListener {
            //LLamar al launcher y seleccionar solo imagenes
            pickMedia.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }

        btnBlue.setOnClickListener {
            habilitarBluetooth()
        }

    }

    //uri es la direccion donde esta la imagen, nos va a devolver la uri
    //LAUNCHER
    val pickMedia = registerForActivityResult(PickVisualMedia()) { uri ->
        if (uri!=null){
            imageUri = uri
            //la imagen fue seleccionada
            ivImage.setImageURI(uri)
            Log.d("pruebaFoto", "Selected URI: $imageUri")
        }else{
            //la imagen no fue seleccionada
            Log.d("pruebaFoto", "Imagen no seleccionada")
        }
    }


    //Verificar si el dispositivo tiene permiso para usar Bluetooth
    private fun tienePermisoBluetooth(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED
    }


    //Pedir permiso Bluetooth
    private fun pedirPermisoBluetooth() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
            REQUEST_BLUETOOTH_PERMISSION
        )
    }



    private fun habilitarBluetooth() {
        // Verificar si el dispositivo tiene permiso para usar Bluetooth
        if (!tienePermisoBluetooth()) {
            pedirPermisoBluetooth()
            return
        }
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter() //Obtener el adaptador Bluetooth por defecto

        @SuppressLint("MissingPermission")
        // Verificar si Bluetooth esta encendido
        if (!bluetoothAdapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE) // Crear un intent para habilitar Bluetooth
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT) // Iniciar la actividad para habilitar Bluetooth
        } else {
            compartirImagenBluetooth()
        }
    }


    private fun compartirImagenBluetooth() {
        // Crear un intent para compartir la imagen por Bluetooth
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, imageUri) // Agregar la URI de la imagen
            setPackage("com.android.bluetooth") // Establecer el paquete del dispositivo Bluetooth
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Agregar banderas para otorgar permisos de lectura
        }

        try {
            // Iniciar la actividad de compartir
            startActivity(Intent.createChooser(shareIntent, "Enviar imagen por Bluetooth"))
        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo compartir por Bluetooth", Toast.LENGTH_SHORT).show()
        }
    }





}