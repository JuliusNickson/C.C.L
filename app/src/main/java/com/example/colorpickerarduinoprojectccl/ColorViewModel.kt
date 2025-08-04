package com.example.colorpickerarduinoprojectccl

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ColorViewModel : ViewModel() {
    // Color value storege
    val color = MutableLiveData<Int>()

    // Function to update the color
    fun updateColor(newColor: Int) {
        color.value = newColor
    }
}
