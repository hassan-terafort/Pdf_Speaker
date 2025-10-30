package com.example.pdfspeaker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdfspeaker.presentation.home.BottomSheetType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(

) : ViewModel() {


    private val _bottomSheetType = MutableStateFlow<BottomSheetType>(BottomSheetType.None)
    val bottomSheetType = _bottomSheetType.asStateFlow()

    fun onChangeBottomSheetType(bottomSheetType: BottomSheetType) {
        viewModelScope.launch {
            _bottomSheetType.emit(bottomSheetType)
        }
    }


}