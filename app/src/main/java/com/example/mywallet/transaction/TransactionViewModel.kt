package com.example.mywallet.transaction

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mywallet.data.Transaction
import com.example.mywallet.data.TransactionDao
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val dao: TransactionDao
) : ViewModel() {

    var expenseLabelId by mutableStateOf<Long?>(null)
        private set

    var grossLabelId by mutableStateOf<Long?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun clearError() {
        errorMessage = null
    }
    fun loadDefaultLabel(){
        viewModelScope.launch{
            expenseLabelId = dao.getExpenseDefault()
            grossLabelId = dao.getGrossDefault()
        }
    }
    fun addTransaction(amount: Long, labelId: Long?) {
        viewModelScope.launch {
            try {
                dao.insertTransaction(
                    Transaction(
                        amount = amount,
                        timestamp = System.currentTimeMillis(),
                        labelId = labelId
                    )
                )
            } catch (e: Exception) {
                Log.e(
                    "TransactionViewModel",
                    "Failed to insert transaction",
                    e
                )
                errorMessage = "取引の登録に失敗しました"
            }
        }
    }
}