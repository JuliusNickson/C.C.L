package com.example.colorpickerarduinoprojectccl;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.example.ColorPickerArduinoProjectCcl.databinding.ActivityMainBinding;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;

class MainActivity : AppCompatActivity() {


    private lateinit var binding: ActivityMainBinding;
    private lateinit var colorViewModel: ColorViewModel;
    private var lastSelectedColor: Int? = null;
    private var btSocket: BluetoothSocket? = null;
    private var outStream: OutputStream? = null;
    private val MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private val hc06MacAddress = "20:16:11:21:57:27";

    companion object {
        const val REQUEST_CODE_BLUETOOTH_PERMISSIONS =   1;
        const val REQUEST_CODE_BLUETOOTH_CONNECT_PERMISSIONS =   2;
    }

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(layoutInflater);
        setContentView(binding.root);

        colorViewModel = ViewModelProvider(this).get(ColorViewModel::class.java);

        val imgView: ImageView = binding.colorPicker;
        val mColorValues: TextView = binding.displayValue;
        val mColorViews: View = binding.displayColor;

        imgView.setOnTouchListener { view, event ->
            if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
                val bitmap = Bitmap.createBitmap(imgView.width, imgView.height, Bitmap.Config.ARGB_8888);
                val canvas = Canvas(bitmap);
                imgView.draw(canvas);

                val pixels = bitmap.getPixel(event.x.toInt(), event.y.toInt());

                val r = Color.red(pixels);
                val g = Color.green(pixels);
                val b = Color.blue(pixels);

                val hex = String.format("#%06X",   0xFFFFFF and pixels);
                mColorViews.setBackgroundColor(Color.rgb(r, g, b));
                mColorValues.text = "RGB: $r, $g, $b\nHEX: $hex";

                lastSelectedColor = pixels;
                colorViewModel.updateColor(pixels);

                sendDataToArduino(pixels);

                view.performClick();
            }
            true
        }

        val connectButton: Button = binding.buttonConnect;
        val buttonOn: Button = binding.buttonOn;
        val buttonOff: Button = binding.buttonOff;

        connectButton.setOnClickListener {
            connectToArduino();
        }

        buttonOn.setOnClickListener {
            sendOnCommand();
        }

        buttonOff.setOnClickListener {
            sendOffCommand();
        }
    }

    private fun sendDataToArduino(color: Int) {
        val r = Color.red(color);
        val g = Color.green(color);
        val b = Color.blue(color);
        val command = "$r,$g,$b\n";
        try {
            outStream?.write(command.toByteArray());
        } catch (e: IOException) {
            e.printStackTrace();
            // Error message
        }
    }

    private fun sendOnCommand() {
        try {
            outStream?.write("on\n".toByteArray());
        } catch (e: IOException) {
            e.printStackTrace();
            // Error message  2
        }
    }

    private fun sendOffCommand() {
        try {
            outStream?.write("off\n".toByteArray());
        } catch (e: IOException) {
            e.printStackTrace();
            // Error message 3
        }
    }

private fun connectToArduino() {
        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager;
        val bluetoothAdapter = bluetoothManager.adapter;

        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH
            ) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_ADMIN
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN),
                REQUEST_CODE_BLUETOOTH_PERMISSIONS
            );
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                    REQUEST_CODE_BLUETOOTH_CONNECT_PERMISSIONS
                );
                return;
            }
        }

        val hc06Device = bluetoothAdapter.getRemoteDevice(hc06MacAddress);
        try {
            btSocket = hc06Device.createRfcommSocketToServiceRecord(MY_UUID);
            btSocket?.connect();
            outStream = btSocket?.outputStream;
        } catch (e: IOException) {
            e.printStackTrace();
        } finally {
            if (btSocket == null || outStream == null) {
                try {
                    btSocket?.close();
                } catch (e: IOException) {
                    e.printStackTrace();
                }
            }
        }
    }
}
