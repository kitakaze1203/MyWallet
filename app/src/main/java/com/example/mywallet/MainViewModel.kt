package com.example.mywallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mywallet.data.Subscribe
import com.example.mywallet.data.Transaction
import com.example.mywallet.data.TransactionDao
import com.example.mywallet.module.setPaymentDay
import kotlinx.coroutines.launch
import java.time.Instant

class MainViewModel(
    private val dao: TransactionDao
) : ViewModel() {



    fun checkSubscribe(){
        viewModelScope.launch {
            val subscribeLabelId = dao.getSubscribeLabelId()
            val subscribes = dao.getCheckSubscribes()
            subscribes.forEach {
                while(it.nextPaymentDay <= Instant.now().toEpochMilli()){
                    dao.insertTransaction(
                        Transaction(
                            amount = -it.amount,
                            timestamp = System.currentTimeMillis(),
                            labelId = subscribeLabelId
                        )
                    )

                    it.nextPaymentDay = setPaymentDay(
                        millis = it.nextPaymentDay,
                        baseMillis = it.basePaymentDay,
                        cycle = it.cycle,
                        value = it.value)

                    setNextPaymentDay(it)
                }
            }
        }
    }

    fun setNextPaymentDay(subscribe: Subscribe){
        viewModelScope.launch {
            dao.setNextPaymentDay(
                id = subscribe.id,
                nextDay = setPaymentDay(
                    millis = subscribe.nextPaymentDay,
                    baseMillis = subscribe.basePaymentDay,
                    cycle = subscribe.cycle,
                    value = subscribe.value))
        }
    }
}